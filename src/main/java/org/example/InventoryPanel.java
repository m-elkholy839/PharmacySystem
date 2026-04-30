package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class InventoryPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;

    public InventoryPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(13, 14, 18));

        JLabel titleMsg = new JLabel("💊 Medicines Inventory", SwingConstants.CENTER);
        titleMsg.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        titleMsg.setForeground(new Color(240, 240, 245));
        titleMsg.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(titleMsg, BorderLayout.NORTH);

        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) { return false; } // عشان محدش يعدل جوه الجدول دايركت
        };
        table = new JTable(tableModel);
        table.setBackground(new Color(33, 35, 41));
        table.setForeground(Color.WHITE);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // اختيار صف واحد بس
        table.getTableHeader().setBackground(new Color(0, 180, 230));
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(new Color(13, 14, 18));
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setBackground(new Color(13, 14, 18));

        JButton btnAdd = createModernButton("➕ Add Medicine", new Color(46, 204, 113));
        JButton btnEdit = createModernButton("✏️ Edit", new Color(241, 196, 15));
        JButton btnDelete = createModernButton("🗑️ Delete", new Color(231, 76, 60));

        // تشغيل الزراير
        btnAdd.addActionListener(e -> showMedicineDialog(null)); // null يعني إضافة جديد
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) showMedicineDialog(row); // لو مختار صف، افتح تعديل
            else JOptionPane.showMessageDialog(this, "Please select a medicine first!");
        });
        btnDelete.addActionListener(e -> deleteMedicine());

        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnEdit);
        buttonsPanel.add(btnDelete);
        add(buttonsPanel, BorderLayout.SOUTH);

        loadData();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM Medicines");
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            Vector<String> columnNames = new Vector<>();
            for (int i = 1; i <= columnCount; i++) columnNames.add(metaData.getColumnName(i));
            tableModel.setColumnIdentifiers(columnNames);

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                for (int i = 1; i <= columnCount; i++) row.add(rs.getObject(i));
                tableModel.addRow(row);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // شاشة الإضافة والتعديل (Popup)
    private void showMedicineDialog(Integer selectedRow) {
        String dialogTitle = (selectedRow == null) ? "Add New Medicine" : "Edit Medicine";
        JDialog dialog = new JDialog((Frame) null, dialogTitle, true);
        dialog.setLayout(new GridLayout(8, 2, 10, 10));
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(new Color(33, 35, 41));

        JTextField nameF = new JTextField();
        JTextField arNameF = new JTextField();
        JTextField catF = new JTextField("1");
        JTextField bPriceF = new JTextField();
        JTextField sPriceF = new JTextField();
        JTextField qtyF = new JTextField();
        JTextField expF = new JTextField("2027-01-01");

        // لو تعديل، نملى الخانات بالبيانات القديمة
        if (selectedRow != null) {
            nameF.setText(tableModel.getValueAt(selectedRow, 1).toString());
            arNameF.setText(tableModel.getValueAt(selectedRow, 2).toString());
            catF.setText(tableModel.getValueAt(selectedRow, 3).toString());
            bPriceF.setText(tableModel.getValueAt(selectedRow, 4).toString());
            sPriceF.setText(tableModel.getValueAt(selectedRow, 5).toString());
            qtyF.setText(tableModel.getValueAt(selectedRow, 6).toString());
            expF.setText(tableModel.getValueAt(selectedRow, 7).toString());
        }

        addLabelAndField(dialog, "Name (English):", nameF);
        addLabelAndField(dialog, "Name (Arabic):", arNameF);
        addLabelAndField(dialog, "Category ID:", catF);
        addLabelAndField(dialog, "Buy Price:", bPriceF);
        addLabelAndField(dialog, "Sell Price:", sPriceF);
        addLabelAndField(dialog, "Quantity:", qtyF);
        addLabelAndField(dialog, "Expiry (YYYY-MM-DD):", expF);

        JButton saveBtn = new JButton("Save Changes");
        saveBtn.addActionListener(e -> {
            try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
                String sql;
                if (selectedRow == null) {
                    sql = "INSERT INTO Medicines (Name, ArabicName, CategoryID, BuyPrice, SellPrice, StockQuantity, ExpiryDate, IsActive) VALUES (?, ?, ?, ?, ?, ?, ?, 1)";
                } else {
                    sql = "UPDATE Medicines SET Name=?, ArabicName=?, CategoryID=?, BuyPrice=?, SellPrice=?, StockQuantity=?, ExpiryDate=? WHERE MedicineID=?";
                }

                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, nameF.getText());
                ps.setString(2, arNameF.getText());
                ps.setInt(3, Integer.parseInt(catF.getText()));
                ps.setDouble(4, Double.parseDouble(bPriceF.getText()));
                ps.setDouble(5, Double.parseDouble(sPriceF.getText()));
                ps.setInt(6, Integer.parseInt(qtyF.getText()));
                ps.setString(7, expF.getText());

                if (selectedRow != null) {
                    ps.setInt(8, (int) tableModel.getValueAt(selectedRow, 0)); // الـ ID بتاع الدوا
                }

                ps.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Done Successfully!");
                dialog.dispose();
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });

        dialog.add(new JLabel(""));
        dialog.add(saveBtn);
        dialog.setVisible(true);
    }

    private void deleteMedicine() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a medicine first!");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        String name = tableModel.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete: " + name + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM Medicines WHERE MedicineID = ?");
                ps.setInt(1, id);
                ps.executeUpdate();
                loadData();
                JOptionPane.showMessageDialog(this, "Medicine deleted!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void addLabelAndField(JDialog d, String text, JTextField f) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        d.add(l);
        d.add(f);
    }

    private JButton createModernButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}