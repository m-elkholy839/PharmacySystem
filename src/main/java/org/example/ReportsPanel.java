package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReportsPanel extends JPanel {
    private JLabel totalVal, totalItems, lowStockCount;
    private DefaultTableModel model;

    public ReportsPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(13, 14, 18));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // الجزء العلوي: 3 كروت إحصائيات
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);

        totalVal = createStatCard(statsPanel, "Total Asset Value", "0.00", new Color(0, 180, 230));
        totalItems = createStatCard(statsPanel, "Total Medicines", "0", new Color(46, 204, 113));
        lowStockCount = createStatCard(statsPanel, "Out of Stock", "0", new Color(231, 76, 60));

        add(statsPanel, BorderLayout.NORTH);

        // جدول الأدوية الناقصة
        model = new DefaultTableModel(new String[]{"ID", "Name", "Stock", "Price"}, 0);
        JTable table = new JTable(model);
        table.setRowHeight(30);
        add(new JScrollPane(table), BorderLayout.CENTER);

        fetchData();
    }

    private JLabel createStatCard(JPanel parent, String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(33, 35, 41));
        card.setBorder(BorderFactory.createMatteBorder(0, 5, 0, 0, color));

        JLabel t = new JLabel(title); t.setForeground(Color.GRAY);
        t.setBorder(BorderFactory.createEmptyBorder(10,15,0,0));

        JLabel v = new JLabel(value); v.setForeground(Color.WHITE);
        v.setFont(new Font("Segoe UI", Font.BOLD, 24));
        v.setBorder(BorderFactory.createEmptyBorder(0,15,10,0));

        card.add(t, BorderLayout.NORTH); card.add(v, BorderLayout.CENTER);
        parent.add(card);
        return v;
    }

    private void fetchData() {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement()) {

            // 1. القيمة الكلية
            ResultSet rs1 = st.executeQuery("SELECT SUM(BuyPrice * StockQuantity) FROM Medicines");
            if (rs1.next()) totalVal.setText(String.format("%.2f EGP", rs1.getDouble(1)));

            // 2. عدد الأصناف الكلي
            ResultSet rs2 = st.executeQuery("SELECT COUNT(*) FROM Medicines");
            if (rs2.next()) totalItems.setText(rs2.getString(1));

            // 3. عدد الأصناف اللي قربت تخلص
            ResultSet rs3 = st.executeQuery("SELECT COUNT(*) FROM Medicines WHERE StockQuantity < 10");
            if (rs3.next()) lowStockCount.setText(rs3.getString(1));

            // 4. ملي الجدول
            ResultSet rs4 = st.executeQuery("SELECT MedicineID, Name, StockQuantity, SellPrice FROM Medicines WHERE StockQuantity < 10");
            while (rs4.next()) model.addRow(new Object[]{rs4.getInt(1), rs4.getString(2), rs4.getInt(3), rs4.getDouble(4)});

        } catch (Exception e) { e.printStackTrace(); }
    }
}