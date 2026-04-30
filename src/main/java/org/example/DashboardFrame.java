package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class DashboardFrame extends JFrame {

    private static final Color SIDEBAR_BG = new Color(22, 23, 27);
    private static final Color TOPBAR_BG  = new Color(33, 35, 41);
    private static final Color MAIN_BG    = new Color(13, 14, 18);
    private static final Color ACCENT     = new Color(0, 180, 230);

    private JPanel workspace;
    private JLabel topTitle;

    public DashboardFrame(String username, String role) {
        super("Pharmacy M.E - System Dashboard");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        buildUI(username, role);
    }

    private void buildUI(String username, String role) {
        JPanel root = new JPanel(new BorderLayout());

        // 1. Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(250, getHeight()));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel brand = new JLabel("Pharmacy M.E");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 24));
        brand.setForeground(ACCENT);
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(50));

        JButton btnDashboard = createMenuButton("🏠 Dashboard");
        JButton btnInventory = createMenuButton("💊 Inventory");
        JButton btnPOS = createMenuButton("🛒 POS (Cashier)");
        JButton btnReports = createMenuButton("📊 Reports");
        JButton btnLogout = createMenuButton("🚪 Logout");

        sidebar.add(btnDashboard); sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(btnInventory); sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(btnPOS);       sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(btnReports);

        sidebar.add(Box.createVerticalGlue());

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel devBy = new JLabel("Developed by:");
        devBy.setForeground(Color.GRAY);
        devBy.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        JLabel devName = new JLabel("Mahmoud Ehab");
        devName.setForeground(ACCENT);
        devName.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel version = new JLabel("Version 1.0.0 (Stable)");
        version.setForeground(new Color(60, 60, 70));
        version.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        infoPanel.add(devBy); infoPanel.add(devName);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(version); infoPanel.add(Box.createVerticalStrut(20));

        sidebar.add(infoPanel);
        sidebar.add(btnLogout);

        // 2. Topbar
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setPreferredSize(new Dimension(getWidth(), 60));
        topbar.setBackground(TOPBAR_BG);
        topbar.setBorder(new EmptyBorder(0, 20, 0, 20));

        topTitle = new JLabel("Overview");
        topTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        topTitle.setForeground(Color.WHITE);

        JLabel userInfo = new JLabel("👤 " + username + " (" + role + ")");
        userInfo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        userInfo.setForeground(Color.LIGHT_GRAY);

        topbar.add(topTitle, BorderLayout.WEST);
        topbar.add(userInfo, BorderLayout.EAST);

        // 3. Workspace
        workspace = new JPanel(new BorderLayout());
        workspace.setBackground(MAIN_BG);

        showWelcomeScreen();

        root.add(sidebar, BorderLayout.WEST);
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(topbar, BorderLayout.NORTH);
        centerPanel.add(workspace, BorderLayout.CENTER);
        root.add(centerPanel, BorderLayout.CENTER);

        setContentPane(root);

        // Actions
        btnDashboard.addActionListener(e -> showWelcomeScreen());
        btnInventory.addActionListener(e -> switchPanel("Inventory Management", new InventoryPanel()));
        btnPOS.addActionListener(e -> switchPanel("Point of Sale (Cashier)", new POSPanel()));
        btnReports.addActionListener(e -> switchPanel("Reports & Analytics", new ReportsPanel()));
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Logout?", "Confirm", JOptionPane.YES_NO_OPTION) == 0) {
                this.dispose(); new LoginFrame().setVisible(true);
            }
        });
    }

    private void switchPanel(String title, JPanel panel) {
        topTitle.setText(title);
        workspace.removeAll();
        workspace.add(panel, BorderLayout.CENTER);
        workspace.revalidate(); workspace.repaint();
    }

    private void showWelcomeScreen() {
        topTitle.setText("Dashboard Overview");
        workspace.removeAll();
        workspace.setLayout(new BorderLayout(30, 30));
        workspace.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        int medCount = 0;
        int lowStock = 0;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement()) {
            ResultSet rs1 = st.executeQuery("SELECT COUNT(*) FROM Medicines");
            if (rs1.next()) medCount = rs1.getInt(1);
            ResultSet rs2 = st.executeQuery("SELECT COUNT(*) FROM Medicines WHERE StockQuantity < 10");
            if (rs2.next()) lowStock = rs2.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }

        JPanel welcomeHeader = new JPanel(new GridLayout(2, 1));
        welcomeHeader.setOpaque(false);
        JLabel mainLabel = new JLabel("Welcome back, Mahmoud ElKhouly");
        mainLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        mainLabel.setForeground(Color.WHITE);
        JLabel subLabel = new JLabel("System Status: Optimal | Everything is ready for duty.");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subLabel.setForeground(Color.GRAY);
        welcomeHeader.add(mainLabel); welcomeHeader.add(subLabel);
        workspace.add(welcomeHeader, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 25, 0));
        cardsPanel.setOpaque(false);

        // كروت تفاعلية
        cardsPanel.add(createInteractiveCard("📦 Total Inventory", medCount + " Items Available", ACCENT,
                () -> switchPanel("Inventory", new InventoryPanel())));

        cardsPanel.add(createInteractiveCard("✅ Database Status", "Server is Online", new Color(46, 204, 113),
                () -> JOptionPane.showMessageDialog(this, "Linked to MS SQL Server.")));

        cardsPanel.add(createInteractiveCard("⚠️ Stock Alert", lowStock + " Items need Restock", new Color(231, 76, 60),
                () -> switchPanel("Reports", new ReportsPanel())));

        workspace.add(cardsPanel, BorderLayout.CENTER);

        JPanel shortcutPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        shortcutPanel.setOpaque(false);
        JLabel qaLabel = new JLabel("Quick Actions: ");
        qaLabel.setForeground(Color.GRAY);
        shortcutPanel.add(qaLabel);

        shortcutPanel.add(createShortcutBtn("🛒 Open Cashier", () -> switchPanel("Point of Sale", new POSPanel())));
        shortcutPanel.add(createShortcutBtn("➕ Add New Medicine", () -> switchPanel("Inventory", new InventoryPanel())));

        workspace.add(shortcutPanel, BorderLayout.SOUTH);
        workspace.revalidate(); workspace.repaint();
    }

    private JPanel createInteractiveCard(String title, String value, Color color, Runnable action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(33, 35, 41));
        card.setBorder(BorderFactory.createMatteBorder(0, 5, 0, 0, color));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        t.setForeground(Color.GRAY);
        t.setBorder(BorderFactory.createEmptyBorder(15, 20, 0, 0));

        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 20));
        v.setForeground(Color.WHITE);
        v.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 0));

        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { action.run(); }
            public void mouseEntered(java.awt.event.MouseEvent e) { card.setBackground(new Color(45, 47, 55)); }
            public void mouseExited(java.awt.event.MouseEvent e) { card.setBackground(new Color(33, 35, 41)); }
        });
        return card;
    }

    private JButton createShortcutBtn(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btn.setBackground(new Color(45, 47, 55));
        btn.setForeground(ACCENT);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(200, 45));
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 15));
        btn.setForeground(Color.LIGHT_GRAY);
        btn.setBackground(SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setForeground(Color.WHITE);
                btn.setBackground(new Color(40, 42, 50));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setForeground(Color.LIGHT_GRAY);
                btn.setBackground(SIDEBAR_BG);
            }
        });
        return btn;
    }
}