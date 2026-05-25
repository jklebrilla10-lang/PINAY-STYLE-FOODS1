package windowww;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class LoginSystem {

    private JFrame frame;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox showPassword;

    private static final Color BG_DARK      = new Color(18, 14, 10);
    private static final Color BG_CARD      = new Color(30, 24, 18);
    private static final Color ACCENT       = new Color(212, 130, 60);
    private static final Color ACCENT_DARK  = new Color(160, 90, 30);
    private static final Color TEXT_PRIMARY = new Color(245, 235, 220);
    private static final Color TEXT_MUTED   = new Color(140, 120, 100);
    private static final Color FIELD_BG     = new Color(40, 32, 24);
    private static final Color FIELD_BORDER = new Color(70, 55, 40);
    private static final Color SUCCESS      = new Color(80, 180, 110);
    private static final Color DANGER       = new Color(210, 80, 70);

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}

        EventQueue.invokeLater(() -> {
            try {
                LoginSystem window = new LoginSystem();
                window.frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public LoginSystem() {
        initialize();
    }

    private void initialize() {
        frame = new JFrame("PINAY STYLE FOODS Login");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setUndecorated(false);
        frame.setSize(480, 560);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, BG_DARK,
                        getWidth(), getHeight(), new Color(28, 18, 10));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(212, 130, 60, 30));
                g2.fillOval(-80, -80, 300, 300);

                g2.setColor(new Color(212, 130, 60, 15));
                g2.fillOval(getWidth() - 150, getHeight() - 100, 250, 250);
            }
        };
        mainPanel.setLayout(null);
        frame.setContentPane(mainPanel);

        JLabel lblEmoji = new JLabel("🍽", SwingConstants.CENTER);
        lblEmoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        lblEmoji.setBounds(0, 40, 480, 60);
        mainPanel.add(lblEmoji);

        JLabel lblBrand = new JLabel("PINAY STYLE FOODS", SwingConstants.CENTER);
        lblBrand.setFont(new Font("Georgia", Font.BOLD, 34));
        lblBrand.setForeground(ACCENT);
        lblBrand.setBounds(0, 100, 480, 40);
        mainPanel.add(lblBrand);

        JLabel lblSub = new JLabel("Ordering & Management System", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);
        lblSub.setBounds(0, 142, 480, 20);
        mainPanel.add(lblSub);

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                g2.setColor(ACCENT);
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine(40, 0, getWidth() - 40, 0);
            }
        };
        card.setLayout(null);
        card.setOpaque(false);
        card.setBounds(50, 185, 380, 310);
        mainPanel.add(card);

        JLabel lblUsername = makeLabel("USERNAME");
        lblUsername.setBounds(30, 25, 200, 20);
        card.add(lblUsername);

        txtUsername = makeTextField();
        txtUsername.setBounds(30, 48, 320, 38);
        card.add(txtUsername);

        JLabel lblPassword = makeLabel("PASSWORD");
        lblPassword.setBounds(30, 100, 200, 20);
        card.add(lblPassword);

        txtPassword = new JPasswordField();
        styleTextField(txtPassword);
        txtPassword.setBounds(30, 123, 320, 38);
        card.add(txtPassword);

        showPassword = new JCheckBox("Show password");
        showPassword.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        showPassword.setForeground(TEXT_MUTED);
        showPassword.setOpaque(false);
        showPassword.setBounds(30, 167, 150, 22);
        showPassword.addActionListener(e -> {
            if (showPassword.isSelected())
                txtPassword.setEchoChar((char) 0);
            else
                txtPassword.setEchoChar('●');
        });
        card.add(showPassword);

        JButton btnLogin = makePrimaryButton("LOGIN");
        btnLogin.setBounds(30, 205, 145, 42);
        card.add(btnLogin);

        JButton btnRegister = makeSecondaryButton("REGISTER");
        btnRegister.setBounds(185, 205, 165, 42);
        card.add(btnRegister);

        JButton btnClear = makeLinkButton("Clear fields");
        btnClear.setBounds(140, 258, 100, 22);
        card.add(btnClear);

        JLabel lblStatus = new JLabel("", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setBounds(50, 500, 380, 25);
        mainPanel.add(lblStatus);

        JLabel lblVersion = new JLabel("v2.0  •  © 2025 Pinay Style Foods", SwingConstants.CENTER);
        lblVersion.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblVersion.setForeground(new Color(70, 55, 40));
        lblVersion.setBounds(0, 530, 480, 18);
        mainPanel.add(lblVersion);

        btnLogin.addActionListener(e -> login(lblStatus));
        btnRegister.addActionListener(e -> register(lblStatus));
        btnClear.addActionListener(e -> {
            txtUsername.setText("");
            txtPassword.setText("");
            lblStatus.setText("");
        });

        KeyAdapter enterKey = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) login(lblStatus);
            }
        };
        txtUsername.addKeyListener(enterKey);
        txtPassword.addKeyListener(enterKey);
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(TEXT_MUTED);
        return lbl;
    }

    private JTextField makeTextField() {
        JTextField tf = new JTextField();
        styleTextField(tf);
        return tf;
    }

    private void styleTextField(JTextField tf) {
        tf.setBackground(FIELD_BG);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(ACCENT);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8, FIELD_BORDER),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)));

        tf.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, ACCENT),
                        BorderFactory.createEmptyBorder(4, 12, 4, 12)));
            }
            @Override public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, FIELD_BORDER),
                        BorderFactory.createEmptyBorder(4, 12, 4, 12)));
            }
        });
    }

    private JButton makePrimaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed())
                    g2.setColor(ACCENT_DARK);
                else if (getModel().isRollover())
                    g2.setColor(ACCENT.brighter())  ;
                else
                    g2.setColor(ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton makeSecondaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed())
                    g2.setColor(new Color(50, 40, 30));
                else if (getModel().isRollover())
                    g2.setColor(new Color(60, 48, 36));
                else
                    g2.setColor(new Color(45, 36, 27));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(ACCENT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(ACCENT);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton makeLinkButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btn.setForeground(TEXT_MUTED);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setForeground(ACCENT); }
            @Override public void mouseExited(MouseEvent e)  { btn.setForeground(TEXT_MUTED); }
        });
        return btn;
    }

    private void login(JLabel lblStatus) {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            setStatus(lblStatus, "Please enter both username and password.", DANGER);
            return;
        }

        // Hardcoded developer/backup login
        if (user.equals("Jaime") && pass.equals("Butoy")) {
            proceedToSystem(user, lblStatus);
            return;
        }

        // Database-driven Login Verification
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, user);
            pstmt.setString(2, pass);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    proceedToSystem(user, lblStatus);
                } else {
                    setStatus(lblStatus, "✖  Invalid username or password.", DANGER);
                    shakeFrame(frame);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            setStatus(lblStatus, "Database connection error.", DANGER);
        }
    }

    private void proceedToSystem(String user, JLabel lblStatus) {
        setStatus(lblStatus, "✔  Login successful! Opening system...", SUCCESS);
        Timer t = new Timer(800, ev -> {
            frame.dispose();
            new OrderingSystem(user);
        });
        t.setRepeats(false);
        t.start();
    }

    private void register(JLabel lblStatus) {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            setStatus(lblStatus, "Username and password cannot be empty.", DANGER);
            return;
        }
        if (pass.length() < 4) {
            setStatus(lblStatus, "Password must be at least 4 characters.", DANGER);
            return;
        }
        if (user.equals("Jaime")) {
            setStatus(lblStatus, "That username is reserved.", DANGER);
            return;
        }

        String checkQuery = "SELECT username FROM users WHERE username = ?";
        String insertQuery = "INSERT INTO users (username, password) VALUES (?, ?)";

        try (Connection conn = DatabaseConnector.getConnection()) {
            // Check availability
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setString(1, user);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        setStatus(lblStatus, "Username is already taken.", DANGER);
                        return;
                    }
                }
            }

            // Save new user
            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                insertStmt.setString(1, user);
                insertStmt.setString(2, pass);
                
                int rowsInserted = insertStmt.executeUpdate();
                if (rowsInserted > 0) {
                    setStatus(lblStatus, "✔  Account registered! You may now log in.", SUCCESS);
                    txtUsername.setText("");
                    txtPassword.setText("");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            setStatus(lblStatus, "Registration failed due to DB error.", DANGER);
        }
    }

    private void setStatus(JLabel lbl, String msg, Color color) {
        lbl.setText(msg);
        lbl.setForeground(color);
    }

    private void shakeFrame(JFrame f) {
        Point origin = f.getLocation();
        int[] offsets = {-10, 10, -8, 8, -5, 5, -2, 2, 0};
        Timer t = new Timer(30, null);
        int[] idx = {0};
        t.addActionListener(e -> {
            if (idx[0] < offsets.length) {
                f.setLocation(origin.x + offsets[idx[0]++], origin.y);
            } else {
                f.setLocation(origin);
                t.stop();
            }
        });
        t.start();
    }

    static class RoundedBorder extends AbstractBorder {
        private static final long serialVersionUID = 1L;
        private final int radius;
        private final Color color;
        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color  = color;
        }
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
        }
        @Override
        public Insets getBorderInsets(Component c) { return new Insets(4, 8, 4, 8); }
    }
}