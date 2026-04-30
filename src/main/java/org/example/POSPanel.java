package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.TableModelEvent;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class POSPanel extends JPanel {

    private JTable billTable;
    private DefaultTableModel billModel;
    private JTextField searchField;
    private JLabel totalLabel;
    private double totalAmount = 0.0;

    public POSPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(13, 14, 18));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- الجزء العلوي ---
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        searchField.addActionListener(e -> addToBill());

        JButton btnAdd = new JButton("Add Item");
        btnAdd.setBackground(new Color(0, 180, 230));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> addToBill());

        topPanel.add(new JLabel("🔍 Search:"), BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);
        topPanel.add(btnAdd, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // --- الجدول ---
        billModel = new DefaultTableModel(new String[]{"ID", "Name", "Price", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3;
            }
        };

        billTable = new JTable(billModel);
        billTable.setRowHeight(35);

        billModel.addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE && e.getColumn() == 3) {
                int row = e.getFirstRow();
                handleQuantityEdit(row);
            }
        });

        add(new JScrollPane(billTable), BorderLayout.CENTER);

        // --- الجزء السفلي ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        totalLabel = new JLabel("Total: 0.00 EGP");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        totalLabel.setForeground(new Color(46, 204, 113));

        JButton btnCheckout = new JButton("Confirm Sale 💳");
        btnCheckout.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        btnCheckout.setBackground(new Color(46, 204, 113));
        btnCheckout.setForeground(Color.WHITE);
        btnCheckout.setPreferredSize(new Dimension(250, 60));
        btnCheckout.addActionListener(e -> checkout());

        bottomPanel.add(totalLabel, BorderLayout.WEST);
        bottomPanel.add(btnCheckout, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void handleQuantityEdit(int row) {
        try {
            double price = Double.parseDouble(billModel.getValueAt(row, 2).toString());
            int newQty = Integer.parseInt(billModel.getValueAt(row, 3).toString());

            if (newQty <= 0) {
                billModel.removeRow(row);
            } else {
                billModel.setValueAt(newQty * price, row, 4);
            }
            recalculateTotal();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number!");
            billModel.setValueAt(1, row, 3);
        }
    }

    private void addToBill() {
        String input = searchField.getText().trim();
        if (input.isEmpty()) return;

        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            String sql = "SELECT MedicineID, Name, SellPrice, StockQuantity FROM Medicines WHERE Name LIKE ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, input + "%");
            ResultSet rs = ps.executeQuery();

            ArrayList<Object[]> results = new ArrayList<>();
            while (rs.next()) {
                results.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getInt(4)});
            }

            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Not found!");
            } else if (results.size() == 1) {
                processSelection(results.get(0));
            } else {
                String[] options = new String[results.size()];
                for (int i = 0; i < results.size(); i++) options[i] = results.get(i)[1].toString();
                String selected = (String) JOptionPane.showInputDialog(this, "Pick one:", "Suggestions",
                        JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
                if (selected != null) {
                    for (Object[] r : results) if (r[1].equals(selected)) { processSelection(r); break; }
                }
            }
            searchField.setText("");
            searchField.requestFocus();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void processSelection(Object[] res) {
        int id = (int) res[0];
        String name = (String) res[1];
        double price = (double) res[2];

        for (int i = 0; i < billModel.getRowCount(); i++) {
            if (Integer.parseInt(billModel.getValueAt(i, 0).toString()) == id) {
                int currentQty = Integer.parseInt(billModel.getValueAt(i, 3).toString());
                billModel.setValueAt(currentQty + 1, i, 3);
                return;
            }
        }
        billModel.addRow(new Object[]{id, name, price, 1, price});
        recalculateTotal();
    }

    private void recalculateTotal() {
        totalAmount = 0;
        for (int i = 0; i < billModel.getRowCount(); i++) {
            totalAmount += Double.parseDouble(billModel.getValueAt(i, 4).toString());
        }
        totalLabel.setText(String.format("Total: %.2f EGP", totalAmount));
    }

    // --- ميثود الدفع المتطورة (تعديل بطل!) ---
    private void checkout() {
        if (billModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "The cart is empty!");
            return;
        }

        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false); // نظام الأمان "يا الكل يا ولا حاجة"

            // 1. تسجيل الفاتورة الرئيسية
            String sqlSale = "INSERT INTO Sales (TotalAmount, CashierName) VALUES (?, ?)";
            PreparedStatement psSale = conn.prepareStatement(sqlSale, Statement.RETURN_GENERATED_KEYS);
            psSale.setDouble(1, totalAmount);
            psSale.setString(2, "Mahmoud Ehab");
            psSale.executeUpdate();

            // جلب رقم الفاتورة
            ResultSet rs = psSale.getGeneratedKeys();
            int saleId = 0;
            if (rs.next()) saleId = rs.getInt(1);

            // 2. تسجيل التفاصيل وتحديث المخزن (Batch Processing)
            String sqlDetail = "INSERT INTO SalesDetails (SaleID, MedicineID, Quantity, UnitPrice, Subtotal) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement psDetail = conn.prepareStatement(sqlDetail);

            String sqlUpdateStock = "UPDATE Medicines SET StockQuantity = StockQuantity - ? WHERE MedicineID = ?";
            PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateStock);

            for (int i = 0; i < billModel.getRowCount(); i++) {
                int id = Integer.parseInt(billModel.getValueAt(i, 0).toString());
                double price = Double.parseDouble(billModel.getValueAt(i, 2).toString());
                int qty = Integer.parseInt(billModel.getValueAt(i, 3).toString());
                double sub = Double.parseDouble(billModel.getValueAt(i, 4).toString());

                // تفاصيل الفاتورة
                psDetail.setInt(1, saleId);
                psDetail.setInt(2, id);
                psDetail.setInt(3, qty);
                psDetail.setDouble(4, price);
                psDetail.setDouble(5, sub);
                psDetail.addBatch();

                // تحديث المخزن
                psUpdate.setInt(1, qty);
                psUpdate.setInt(2, id);
                psUpdate.addBatch();
            }

            psDetail.executeBatch();
            psUpdate.executeBatch();

            conn.commit(); // تنفيذ الكل في الداتا بيز

            // إظهار فاتورة محترمة
            String receipt = "--- PHARMACY M.E RECEIPT ---\n" +
                    "Invoice ID: #" + saleId + "\n" +
                    "Cashier: Mahmoud Ehab\n" +
                    "Total: " + String.format("%.2f", totalAmount) + " EGP\n" +
                    "----------------------------\n" +
                    "Sale Recorded Successfully!";

            JOptionPane.showMessageDialog(this, receipt, "Success", JOptionPane.INFORMATION_MESSAGE);

            billModel.setRowCount(0);
            recalculateTotal();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Critical Error: Transaction Failed!");
        }
    }
}