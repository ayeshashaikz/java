package com.canteen.gui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import com.canteen.models.User;
import com.canteen.models.Order;
import com.canteen.models.FoodItem;
import com.canteen.services.OrderService;
import com.canteen.services.FoodService;
import com.canteen.services.BillingService;
import com.canteen.exceptions.DatabaseException;

/**
 * Admin Dashboard - Administrative interface for system management
 */
public class AdminDashboard extends JFrame {
    private User adminUser;
    private OrderService orderService;
    private FoodService foodService;
    private BillingService billingService;
    
    private JTabbedPane tabbedPane;
    
    public AdminDashboard(User admin) {
        this.adminUser = admin;
        this.orderService = OrderService.getInstance();
        this.foodService = FoodService.getInstance();
        this.billingService = BillingService.getInstance();
        
        initializeGUI();
    }
    
    private void initializeGUI() {
        setTitle("Canteen System - Admin Dashboard (" + adminUser.getUsername() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 240));
        
        // Top panel
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(70, 130, 180));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        JLabel welcomeLabel = new JLabel("Admin Dashboard - " + adminUser.getUsername());
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        welcomeLabel.setForeground(Color.WHITE);
        topPanel.add(welcomeLabel);
        
        // Tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 11));
        
        // Orders tab
        tabbedPane.addTab("Orders", createOrdersPanel());
        
        // Inventory tab
        tabbedPane.addTab("Inventory", createInventoryPanel());
        
        // Bills tab
        tabbedPane.addTab("Billing", createBillingPanel());
        
        // Reports tab
        tabbedPane.addTab("Reports", createReportsPanel());
        
        // Bottom panel
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bottomPanel.setBackground(new Color(240, 240, 240));
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.setBackground(new Color(70, 130, 180));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> refreshAllData());
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 12));
        logoutButton.setBackground(new Color(128, 0, 0));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.addActionListener(e -> handleLogout());
        
        bottomPanel.add(refreshButton);
        bottomPanel.add(logoutButton);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
    }
    
    /**
     * Creates orders management panel.
     */
    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Table
        DefaultTableModel model = new DefaultTableModel(new String[]{
            "Order ID", "User ID", "Total", "Status", "Payment", "Order Date"
        }, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 11));
        
        JScrollPane scrollPane = new JScrollPane(table);
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JButton updateStatusButton = new JButton("Update Status");
        updateStatusButton.setFont(new Font("Arial", Font.BOLD, 11));
        updateStatusButton.setBackground(new Color(70, 130, 180));
        updateStatusButton.setForeground(Color.WHITE);
        updateStatusButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int orderId = (int) model.getValueAt(row, 0);
                showStatusUpdateDialog(orderId);
            }
        });
        
        buttonPanel.add(updateStatusButton);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Load data
        new Thread(() -> {
            try {
                List<Order> orders = orderService.getAllOrders();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Order order : orders) {
                        model.addRow(new Object[]{
                            order.getOrderId(),
                            order.getUserId(),
                            String.format("%.2f", order.getTotalAmount()),
                            order.getStatus(),
                            order.getPaymentStatus(),
                            order.getOrderDate()
                        });
                    }
                });
            } catch (DatabaseException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }).start();
        
        return panel;
    }
    
    /**
     * Creates inventory management panel.
     */
    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        DefaultTableModel model = new DefaultTableModel(new String[]{
            "Item ID", "Name", "Category", "Price", "Stock", "Status"
        }, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 11));
        
        JScrollPane scrollPane = new JScrollPane(table);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Load data
        new Thread(() -> {
            try {
                List<FoodItem> items = foodService.getAllFoodItems();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (FoodItem item : items) {
                        String status = item.getStockQuantity() <= item.getReorderLevel() ? "LOW STOCK" : "OK";
                        model.addRow(new Object[]{
                            item.getItemId(),
                            item.getItemName(),
                            item.getCategory(),
                            String.format("%.2f", item.getPrice()),
                            item.getStockQuantity(),
                            status
                        });
                    }
                });
            } catch (DatabaseException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }).start();
        
        return panel;
    }
    
    /**
     * Creates billing panel.
     */
    private JPanel createBillingPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        DefaultTableModel model = new DefaultTableModel(new String[]{
            "Bill ID", "Order ID", "User ID", "Total", "Method", "Status"
        }, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 11));
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Load data
        new Thread(() -> {
            try {
                var bills = billingService.getAllBills();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (var bill : bills) {
                        model.addRow(new Object[]{
                            bill.getBillId(),
                            bill.getOrderId(),
                            bill.getUserId(),
                            String.format("%.2f", bill.getTotalAmount()),
                            bill.getPaymentMethod(),
                            bill.getPaymentStatus()
                        });
                    }
                });
            } catch (DatabaseException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }).start();
        
        return panel;
    }
    
    /**
     * Creates reports panel.
     */
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(2, 2, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Daily sales
        JPanel dailyPanel = createReportCardPanel("Daily Sales", "Calculating...");
        panel.add(dailyPanel);
        
        // Monthly sales
        JPanel monthlyPanel = createReportCardPanel("Monthly Sales", "Calculating...");
        panel.add(monthlyPanel);
        
        // Low stock items
        JPanel lowStockPanel = createReportCardPanel("Low Stock Items", "Calculating...");
        panel.add(lowStockPanel);
        
        // Total orders
        JPanel ordersPanel = createReportCardPanel("Total Orders", "Calculating...");
        panel.add(ordersPanel);
        
        // Load report data
        new Thread(() -> {
            try {
                double dailySales = billingService.getDailySalesTotal();
                double monthlySales = billingService.getMonthlySalesTotal();
                List<FoodItem> lowStockItems = foodService.getLowStockItems();
                List<Order> allOrders = orderService.getAllOrders();
                
                SwingUtilities.invokeLater(() -> {
                    updateReportPanel(dailyPanel, "Rs. " + String.format("%.2f", dailySales));
                    updateReportPanel(monthlyPanel, "Rs. " + String.format("%.2f", monthlySales));
                    updateReportPanel(lowStockPanel, String.valueOf(lowStockItems.size()) + " items");
                    updateReportPanel(ordersPanel, String.valueOf(allOrders.size()) + " orders");
                });
            } catch (DatabaseException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }).start();
        
        return panel;
    }
    
    /**
     * Creates a report card panel.
     */
    private JPanel createReportCardPanel(String title, String value) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(new Color(200, 220, 240));
        panel.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180), 2));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 22));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        valueLabel.setName("valueLabel");
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Updates report panel value.
     */
    private void updateReportPanel(JPanel panel, String value) {
        for (Component comp : panel.getComponents()) {
            if (comp.getName() != null && comp.getName().equals("valueLabel")) {
                ((JLabel) comp).setText(value);
            }
        }
    }
    
    /**
     * Shows order status update dialog.
     */
    private void showStatusUpdateDialog(int orderId) {
        String[] statuses = {"PENDING", "CONFIRMED", "PREPARING", "READY", "DELIVERED", "CANCELLED"};
        String selected = (String) JOptionPane.showInputDialog(this, "Select new status:", 
            "Update Order Status", JOptionPane.QUESTION_MESSAGE, null, statuses, statuses[0]);
        
        if (selected != null) {
            try {
                orderService.updateOrderStatus(orderId, selected);
                JOptionPane.showMessageDialog(this, "Order status updated", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } catch (DatabaseException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Refreshes all data in tabs.
     */
    private void refreshAllData() {
        // Reload all tab data
        tabbedPane.removeAll();
        tabbedPane.addTab("Orders", createOrdersPanel());
        tabbedPane.addTab("Inventory", createInventoryPanel());
        tabbedPane.addTab("Billing", createBillingPanel());
        tabbedPane.addTab("Reports", createReportsPanel());
    }
    
    /**
     * Handles logout.
     */
    private void handleLogout() {
        int result = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", 
            "Logout", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginFrame();
        }
    }
}
