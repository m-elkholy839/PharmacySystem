package org.example;

import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginFrame extends JFrame {

    // ألوان الواجهة اللي حبيتها
    private static final Color RIGHT_BG       = new Color(30, 30, 36);
    private static final Color FIELD_BG       = new Color(45, 45, 53);
    private static final Color TEXT_PRIMARY   = new Color(240, 240, 245);
    private static final Color TEXT_SECONDARY = new Color(150, 150, 160);
    private static final Color ACCENT_COLOR   = new Color(0, 210, 255);
    private static final Color ACCENT_HOVER   = new Color(58, 123, 213);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private ModernButton loginButton;
    private JLabel errorLabel;

    public LoginFrame() {
        // تم تغيير الاسم هنا
        super("Pharmacy M.E - Premium Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(850, 500);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        setShape(new RoundRectangle2D.Double(0, 0, 850, 500, 30, 30));

        buildUI();
        addDragSupport(this);
    }

    private void buildUI() {
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(RIGHT_BG);
        mainContainer.add(buildLeftPanel(), BorderLayout.WEST);
        mainContainer.add(buildRightPanel(), BorderLayout.CENTER);
        setContentPane(mainContainer);
    }

    private JPanel buildLeftPanel() {
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(58, 123, 213), 0, getHeight(), new Color(0, 210, 255));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        leftPanel.setPreferredSize(new Dimension(350, 500));
        leftPanel.setLayout(new GridBagLayout());

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel iconLabel = new JLabel("⚕", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        iconLabel.setForeground(Color.WHITE);
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // تم تغيير الاسم هنا للبراند بتاعك
        JLabel titleLabel = new JLabel("Pharmacy M.E");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subTitleLabel = new JLabel("Premium Management System");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subTitleLabel.setForeground(new Color(255, 255, 255, 200));
        subTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(iconLabel);
        content.add(Box.createVerticalStrut(20));
        content.add(titleLabel);
        content.add(Box.createVerticalStrut(10));
        content.add(subTitleLabel);

        leftPanel.add(content);
        return leftPanel;
    }

    private JPanel buildRightPanel() {
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(null);
        rightPanel.setBackground(RIGHT_BG);

        JLabel closeBtn = new JLabel("×");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 24));
        closeBtn.setForeground(TEXT_SECONDARY);
        closeBtn.setBounds(460, 10, 30, 30);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { System.exit(0); }
            public void mouseEntered(MouseEvent e) { closeBtn.setForeground(Color.RED); }
            public void mouseExited(MouseEvent e) { closeBtn.setForeground(TEXT_SECONDARY); }
        });
        rightPanel.add(closeBtn);

        JLabel welcomeLabel = new JLabel("Welcome Back!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeLabel.setForeground(TEXT_PRIMARY);
        welcomeLabel.setBounds(60, 80, 300, 40);
        rightPanel.add(welcomeLabel);

        JLabel descLabel = new JLabel("Please login to your account.");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setForeground(TEXT_SECONDARY);
        descLabel.setBounds(60, 120, 300, 20);
        rightPanel.add(descLabel);

        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        userLabel.setForeground(TEXT_SECONDARY);
        userLabel.setBounds(60, 180, 100, 20);
        rightPanel.add(userLabel);

        usernameField = new CustomTextField();
        usernameField.setBounds(60, 205, 360, 45);
        rightPanel.add(usernameField);

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passLabel.setForeground(TEXT_SECONDARY);
        passLabel.setBounds(60, 270, 100, 20);
        rightPanel.add(passLabel);

        passwordField = new CustomPasswordField();
        passwordField.setBounds(60, 295, 360, 45);
        rightPanel.add(passwordField);

        errorLabel = new JLabel("");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(new Color(255, 85, 85));
        errorLabel.setBounds(60, 350, 360, 20);
        rightPanel.add(errorLabel);

        loginButton = new ModernButton("Sign In");
        loginButton.setBounds(60, 380, 360, 45);
        loginButton.addActionListener(e -> attemptLogin());
        rightPanel.add(loginButton);

        return rightPanel;
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("⚠ Please fill in both fields.");
            return;
        }

        errorLabel.setText("");
        loginButton.setText("Authenticating...");

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override protected String doInBackground() {
                try (Connection conn = DatabaseConnection.getInstance().getConnection();
                     PreparedStatement ps = conn.prepareStatement("SELECT Role FROM Users WHERE Username = ? AND Password = ?")) {
                    ps.setString(1, username);
                    ps.setString(2, password);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) return rs.getString("Role");
                } catch (Exception e) { e.printStackTrace(); }
                return null;
            }
            @Override protected void done() {
                try {
                    String role = get();
                    if (role != null) {
                        loginButton.setBackground(new Color(46, 204, 113));
                        loginButton.setText("Access Granted ✓");

                        // التايمر اللي بيفتح الـ Dashboard مرة واحدة بس
                        Timer t = new Timer(1000, e -> {
                            dispose();
                            new DashboardFrame(username, role).setVisible(true);
                        });
                        t.setRepeats(false);
                        t.start();

                    } else {
                        loginButton.setText("Sign In");
                        errorLabel.setText("⚠ Invalid username or password.");
                    }
                } catch (Exception ex) {
                    loginButton.setText("Sign In");
                    errorLabel.setText("⚠ Database connection error.");
                }
            }
        };
        worker.execute();
    }

    private void addDragSupport(JFrame frame) {
        final Point[] dragStart = {null};
        frame.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { dragStart[0] = e.getPoint(); }
        });
        frame.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (dragStart[0] != null) {
                    Point currCoords = e.getLocationOnScreen();
                    frame.setLocation(currCoords.x - dragStart[0].x, currCoords.y - dragStart[0].y);
                }
            }
        });
    }

    class CustomTextField extends JTextField {
        public CustomTextField() {
            setOpaque(false);
            setForeground(TEXT_PRIMARY);
            setCaretColor(TEXT_PRIMARY);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setBorder(new EmptyBorder(5, 15, 5, 15));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(FIELD_BG);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    class CustomPasswordField extends JPasswordField {
        public CustomPasswordField() {
            setOpaque(false);
            setForeground(TEXT_PRIMARY);
            setCaretColor(TEXT_PRIMARY);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setBorder(new EmptyBorder(5, 15, 5, 15));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(FIELD_BG);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    class ModernButton extends JButton {
        public ModernButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(Color.WHITE);
            setBackground(ACCENT_COLOR);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { setBackground(ACCENT_HOVER); }
                public void mouseExited(MouseEvent e) { setBackground(ACCENT_COLOR); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        try { FlatDarkLaf.setup(); } catch (Exception e) { e.printStackTrace(); }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}