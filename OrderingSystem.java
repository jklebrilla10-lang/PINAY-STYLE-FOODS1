package windowww;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.sql.*; 

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class OrderingSystem {

    private JFrame frame;
    private JTable table;
    private DefaultTableModel model;

    private JLabel lblTotal;
    private JLabel lblItemCount;
    private JLabel lblGreeting;
    private JLabel lblTime;

    private JTextField txtSearch;
    private JTextField txtDiscount;
    private JTextField txtTableNum;

    private JComboBox<String> cmbCategory;

    private double total = 0;
    private double discountPct = 0;

    private String currentUser = "Guest";

    static final Color BG_MAIN = new Color(15, 12, 9);
    static final Color BG_SIDEBAR = new Color(22, 17, 12);
    static final Color BG_CARD = new Color(30, 24, 16);
    static final Color BG_HEADER = new Color(20, 15, 10);

    static final Color ACCENT = new Color(212, 130, 60);
    static final Color TEXT_PRI = new Color(245, 235, 215);
    static final Color TEXT_MUT = new Color(130, 110, 85);

    static final Color DANGER = new Color(220, 75, 65);
    static final Color SUCCESS = new Color(75, 190, 110);

    private final String[][] menu = {
            {"Adobo", "65", "Main", "🍖"},
            {"Pritong Isda", "35", "Main", "🐟"},
            {"Sinigang", "60", "Main", "🍲"},
            {"Menudo", "50", "Main", "🥘"},
            {"Spaghetti", "25", "Pasta", "🍝"},
            {"Udong", "30", "Pasta", "🍜"},
            {"Softdrinks", "22", "Drinks", "🥤"},
            {"Buko Juice", "28", "Drinks", "🥥"},
            {"Iced Tea", "25", "Drinks", "🍹"},
            {"Rice", "15", "Sides", "🍚"},
            {"Egg", "12", "Sides", "🍳"},
            {"Lumpia", "20", "Sides", "🥟"},
            {"Leche Flan", "35", "Dessert", "🍮"},
            {"Halo-Halo", "55", "Dessert", "🍧"},
            {"Mais con Hielo", "30", "Dessert", "🍦"}
    };

    private final Map<String, Integer> orderQty = new LinkedHashMap<>();

    public OrderingSystem() {
        initialize();
    }

    public OrderingSystem(String user) {
        currentUser = user;
        initialize();
    }

    private void initialize() {
        frame = new JFrame("PINAY FOODS Ordering System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1150, 700);
        frame.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_MAIN);
        frame.setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildLeft(), BorderLayout.WEST);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildRight(), BorderLayout.EAST);

        javax.swing.Timer timer = new javax.swing.Timer(1000, e -> updateClock());
        timer.start();
        updateClock();

        frame.setVisible(true);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(null);
        header.setPreferredSize(new Dimension(1100, 60));
        header.setBackground(BG_HEADER);

        JLabel logo = new JLabel("🍽 PINAY FOODS");
        logo.setFont(new Font("Georgia", Font.BOLD, 24));
        logo.setForeground(ACCENT);
        logo.setBounds(20, 10, 250, 40);
        header.add(logo);

        lblGreeting = new JLabel("Welcome, " + currentUser);
        lblGreeting.setForeground(TEXT_MUT);
        lblGreeting.setBounds(240, 20, 300, 20);
        header.add(lblGreeting);

        lblTime = new JLabel();
        lblTime.setForeground(ACCENT);
        lblTime.setBounds(800, 20, 300, 20);
        header.add(lblTime);

        return header;
    }

    private JScrollPane buildLeft() {
        JPanel left = new JPanel(new BorderLayout(0, 10));
        left.setBackground(BG_SIDEBAR);
        left.setPreferredSize(new Dimension(420, 640));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);

        txtSearch = new JTextField(12);
        styleInput(txtSearch);
        top.add(new JLabel("Search"));
        top.add(txtSearch);

        String[] cats = {"All", "Main", "Pasta", "Drinks", "Sides", "Dessert"};
        cmbCategory = new JComboBox<>(cats);
        top.add(cmbCategory);

        left.add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 10));
        grid.setBackground(BG_SIDEBAR);
        rebuildGrid(grid, "All", "");

        JScrollPane sp = new JScrollPane(grid);
        sp.setBorder(null);
        left.add(sp, BorderLayout.CENTER);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(grid); }
            public void removeUpdate(DocumentEvent e) { filter(grid); }
            public void changedUpdate(DocumentEvent e) { filter(grid); }
        });

        cmbCategory.addActionListener(e -> filter(grid));

        return new JScrollPane(left);
    }

    private void filter(JPanel grid) {
        String cat = (String) cmbCategory.getSelectedItem();
        String search = txtSearch.getText().trim().toLowerCase();
        rebuildGrid(grid, cat, search);
    }

    private void rebuildGrid(JPanel grid, String cat, String search) {
        grid.removeAll();
        for (String[] item : menu) {
            String name = item[0];
            double price = Double.parseDouble(item[1]);
            String itemCat = item[2];
            String emoji = item[3];

            boolean catOk = cat.equals("All") || cat.equals(itemCat);
            boolean searchOk = search.isEmpty() || name.toLowerCase().contains(search);

            if (!catOk || !searchOk) continue;

            grid.add(buildMenuCard(name, price, emoji));
        }
        grid.revalidate();
        grid.repaint();
    }

    private JPanel buildMenuCard(String name, double price, String emoji) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(120, 110));
        card.setBackground(BG_CARD);
        card.setBorder(new LineBorder(ACCENT, 1));

        JLabel lblEmoji = new JLabel(emoji, SwingConstants.CENTER);
        lblEmoji.setBounds(0, 5, 120, 30);
        card.add(lblEmoji);

        JLabel lblName = new JLabel(name, SwingConstants.CENTER);
        lblName.setForeground(TEXT_PRI);
        lblName.setBounds(0, 40, 120, 20);
        card.add(lblName);

        JLabel lblPrice = new JLabel("₱" + price, SwingConstants.CENTER);
        lblPrice.setForeground(ACCENT);
        lblPrice.setBounds(0, 60, 120, 20);
        card.add(lblPrice);

        JButton btnAdd = makePrimaryButton("+");
        btnAdd.setBounds(40, 82, 40, 22);
        btnAdd.addActionListener(e -> changeQty(name, price, 1));
        card.add(btnAdd);

        return card;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(BG_MAIN);
        center.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JLabel title = new JLabel("📋 Current Order");
        title.setForeground(TEXT_PRI);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        center.add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"Item", "Qty", "Unit Price", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(model);
        styleTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBorder(new LineBorder(ACCENT, 1));
        center.add(scroll, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        controls.setBackground(BG_MAIN);

        JButton btnMinus = makeDangerButton("-");
        JButton btnPlus = makePrimaryButton("+");
        JButton btnRemove = makeDangerButton("Remove Selected");

        lblItemCount = new JLabel("0 Items");
        lblItemCount.setForeground(TEXT_PRI);

        btnPlus.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String name = model.getValueAt(row, 0).toString();
                double price = Double.parseDouble(model.getValueAt(row, 2).toString().replaceAll("[^0-9.]", ""));
                changeQty(name, price, 1);
            }
        });

        btnMinus.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String name = model.getValueAt(row, 0).toString();
                double price = Double.parseDouble(model.getValueAt(row, 2).toString().replaceAll("[^0-9.]", ""));
                changeQty(name, price, -1);
            }
        });

        btnRemove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String name = model.getValueAt(row, 0).toString();
                orderQty.remove(name);
                model.removeRow(row);
                recalc();
            }
        });

        controls.add(btnMinus);
        controls.add(btnPlus);
        controls.add(btnRemove);
        controls.add(Box.createHorizontalStrut(20));
        controls.add(lblItemCount);

        center.add(controls, BorderLayout.SOUTH);
        return center;
    }

    private void styleTable() {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRI);
        table.setRowHeight(32);
        table.setGridColor(ACCENT);
        table.setSelectionBackground(ACCENT);
        JTableHeader th = table.getTableHeader();
        th.setBackground(BG_HEADER);
        th.setForeground(ACCENT);
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private JPanel buildRight() {
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setPreferredSize(new Dimension(230, 640));
        right.setBackground(BG_SIDEBAR);
        right.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JLabel lblTable = new JLabel("Table No.");
        lblTable.setForeground(TEXT_PRI);
        right.add(lblTable);

        txtTableNum = new JTextField("1");
        styleInput(txtTableNum);
        right.add(txtTableNum);

        right.add(Box.createVerticalStrut(10));

        JLabel lblDiscount = new JLabel("Discount (%)");
        lblDiscount.setForeground(TEXT_PRI);
        right.add(lblDiscount);

        txtDiscount = new JTextField("0");
        styleInput(txtDiscount);
        right.add(txtDiscount);

        JButton btnApply = makePrimaryButton("Apply");
        btnApply.addActionListener(e -> applyDiscount());
        right.add(Box.createVerticalStrut(5));
        right.add(btnApply);

        right.add(Box.createVerticalStrut(20));

        lblTotal = new JLabel("₱ 0.00");
        lblTotal.setForeground(ACCENT);
        lblTotal.setFont(new Font("Georgia", Font.BOLD, 30));
        lblTotal.setAlignmentX(Component.CENTER_ALIGNMENT);
        right.add(lblTotal);

        right.add(Box.createVerticalStrut(30));

        JButton btnOrder = makePrimaryButton("PLACE ORDER");
        btnOrder.addActionListener(e -> placeOrder("Cash"));
        right.add(btnOrder);

        right.add(Box.createVerticalStrut(10));

        JButton btnClear = makeDangerButton("CLEAR");
        btnClear.addActionListener(e -> clearOrder());
        right.add(btnClear);

        return right;
    }

    private void placeOrder(String payment) {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(frame, "No items in order.", "Empty Order", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String tableNum = txtTableNum.getText().trim();
        if (tableNum.isEmpty()) tableNum = "1";

        double subtotal = 0;
        for (int r = 0; r < model.getRowCount(); r++) {
            subtotal += Double.parseDouble(model.getValueAt(r, 3).toString().replaceAll("[^0-9.]", ""));
        }
        double discountAmount = subtotal * discountPct / 100;
        double netTotal = subtotal - discountAmount;

        String insertOrderSQL = "INSERT INTO orders (username, table_no, subtotal, discount_pct, total) VALUES (?, ?, ?, ?, ?)";
        
        String insertItemSQL = "INSERT INTO order_items (order_id, item_name, qty, price) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnector.getConnection(); 
            conn.setAutoCommit(false); 

            int orderId = -1;

            try (PreparedStatement pstmtOrder = conn.prepareStatement(insertOrderSQL, Statement.RETURN_GENERATED_KEYS)) {
                pstmtOrder.setString(1, currentUser);              
                pstmtOrder.setInt(2, Integer.parseInt(tableNum)); 
                pstmtOrder.setDouble(3, subtotal);                 
                pstmtOrder.setDouble(4, discountPct);              
                pstmtOrder.setDouble(5, netTotal);                 
                
                pstmtOrder.executeUpdate();

                try (ResultSet generatedKeys = pstmtOrder.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        orderId = generatedKeys.getInt(1); 
                    }
                }
            }

            if (orderId == -1) {
                throw new SQLException("Failed to obtain order ID reference.");
            }

            try (PreparedStatement pstmtItem = conn.prepareStatement(insertItemSQL)) {
                for (int r = 0; r < model.getRowCount(); r++) {
                    String itemName = model.getValueAt(r, 0).toString();
                    int qty = Integer.parseInt(model.getValueAt(r, 1).toString());
                    
                    double unitPrice = Double.parseDouble(model.getValueAt(r, 2).toString().replaceAll("[^0-9.]", ""));

                    pstmtItem.setInt(1, orderId);
                    pstmtItem.setString(2, itemName);
                    pstmtItem.setInt(3, qty);          
                    pstmtItem.setDouble(4, unitPrice);   
                    
                    pstmtItem.addBatch();
                }
                pstmtItem.executeBatch();
            }

            conn.commit(); 
            
            showReceipt();
            clearOrder();
            JOptionPane.showMessageDialog(frame, "Order processed successfully and saved to Database!", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback(); 
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Database error: Unable to save order.\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close(); 
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void showReceipt() {
        StringBuilder receipt = new StringBuilder();
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String tableNum = txtTableNum.getText().trim();

        receipt.append("========================================\n");
        receipt.append("              PINAY FOODS RESTAURANT\n");
        receipt.append("========================================\n");
        receipt.append("Date : ").append(date).append("\n");
        receipt.append("Table: ").append(tableNum.isEmpty() ? "1" : tableNum).append("\n");
        receipt.append("Cashier: ").append(currentUser).append("\n\n");

        receipt.append("Item                  Qty    Price     Amount\n");
        receipt.append("------------------------------------------------\n");

        double subtotal = 0;

        for (int r = 0; r < model.getRowCount(); r++) {
            String item = model.getValueAt(r, 0).toString();
            int qty = Integer.parseInt(model.getValueAt(r, 1).toString());
            double price = Double.parseDouble(model.getValueAt(r, 2).toString().replaceAll("[^0-9.]", ""));
            double amount = Double.parseDouble(model.getValueAt(r, 3).toString().replaceAll("[^0-9.]", ""));

            receipt.append(String.format("%-20s %-6d ₱%-8.2f ₱%.2f\n", 
                    item.length() > 20 ? item.substring(0,17)+"..." : item, 
                    qty, price, amount));

            subtotal += amount;
        }

        double discountAmount = subtotal * discountPct / 100;
        double netTotal = subtotal - discountAmount;

        receipt.append("------------------------------------------------\n");
        receipt.append(String.format("Subtotal          : ₱%.2f\n", subtotal));
        if (discountPct > 0) {
            receipt.append(String.format("Discount (%d%%)   : -₱%.2f\n", (int)discountPct, discountAmount));
        }
        receipt.append("========================================\n");
        receipt.append(String.format("TOTAL                 : ₱%.2f\n", netTotal));
        receipt.append("========================================\n");
        receipt.append("  Thank you for dining with us, please come again!\n");
        receipt.append("========================================\n");

        JTextArea textArea = new JTextArea(receipt.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        textArea.setBackground(BG_CARD);
        textArea.setForeground(TEXT_PRI);
        textArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(420, 500));

        JOptionPane.showMessageDialog(frame, scrollPane, 
                "KUSINA - Official Receipt", JOptionPane.PLAIN_MESSAGE);
    }

    private void changeQty(String name, double price, int delta) {
        int current = orderQty.getOrDefault(name, 0);
        int next = Math.max(0, current + delta);
        orderQty.put(name, next);

        if (next == 0) {
            for (int r = 0; r < model.getRowCount(); r++) {
                if (model.getValueAt(r, 0).equals(name)) {
                    model.removeRow(r);
                    break;
                }
            }
        } else if (current == 0) {
            model.addRow(new Object[]{
                    name, next, "₱" + price,
                    String.format("₱%.2f", next * price)
            });
        } else {
            for (int r = 0; r < model.getRowCount(); r++) {
                if (model.getValueAt(r, 0).equals(name)) {
                    model.setValueAt(next, r, 1);
                    model.setValueAt(String.format("₱%.2f", next * price), r, 3);
                    break;
                }
            }
        }
        recalc();
    }

    private void recalc() {
        total = 0;
        int totalItems = 0;
        for (int r = 0; r < model.getRowCount(); r++) {
            String sub = model.getValueAt(r, 3).toString();
            int qty = Integer.parseInt(model.getValueAt(r, 1).toString());
            totalItems += qty;
            total += Double.parseDouble(sub.replaceAll("[^0-9.]", ""));
        }

        double disc = total * discountPct / 100;
        double net = total - disc;

        lblTotal.setText(String.format("₱ %.2f", net));
        lblItemCount.setText(totalItems + " Items");
    }

    private void applyDiscount() {
        try {
            discountPct = Double.parseDouble(txtDiscount.getText());
            recalc();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Invalid discount.");
        }
    }

    private void clearOrder() { 
        model.setRowCount(0);
        orderQty.clear();
        total = 0;
        lblTotal.setText("₱ 0.00");
        lblItemCount.setText("0 Items");
    }

    private void updateClock() {
        lblTime.setText(new SimpleDateFormat("EEE, MMM d yyyy HH:mm:ss").format(new Date()));
    }

    private void styleInput(JTextField tf) {
        tf.setMaximumSize(new Dimension(200, 35));
        tf.setBackground(new Color(40, 32, 22));
        tf.setForeground(TEXT_PRI);
        tf.setCaretColor(ACCENT);
        tf.setBorder(BorderFactory.createLineBorder(ACCENT));
    }

    private JButton makePrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton makeDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(DANGER);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OrderingSystem("Admin"));
    }
}