package com.canteen.gui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import com.canteen.models.User;
import com.canteen.models.FoodItem;
import com.canteen.models.Order;
import com.canteen.models.OrderItem;
import com.canteen.services.FoodService;
import com.canteen.services.OrderService;
import com.canteen.services.BillingService;
import com.canteen.exceptions.*;

/**
 * Customer Dashboard - Main interface for customers to browse menu and place orders
 */
public class CustomerDashboard extends JFrame {
    private User currentUser;
    private FoodService foodService;
    private OrderService orderService;
    private BillingService billingService;
    
    private JTable menuTable;
    private JTable cartTable;
    private JLabel totalLabel;
    private JSpinner quantitySpinner;
    private DefaultTableModel menuTableModel;
    private DefaultTableModel cartTableModel;
    private Order currentOrder;
    
    public CustomerDashboard(User user) {
        this.currentUser = user;
        this.foodService = FoodService.getInstance();
        this.orderService = OrderService.getInstance();
        this.billingService = BillingService.getInstance();
        this.currentOrder = new Order(user.getUserId());
        
        initializeGUI();
        loadMenuItems();
    }
    
    private void initializeGUI() {
        setTitle("Canteen System - Customer Dashboard (" + currentUser.getUsername() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 240));
        
        // Top panel with user info
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(70, 130, 180));
        topPanel.setLayout(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel welcomeLabel = new JLabel("Welcome, " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        welcomeLabel.setForeground(Color.WHITE);
        
        JLabel walletLabel = new JLabel("Wallet Balance: Rs. " + String.format("%.2f", currentUser.getWalletBalance()));
        walletLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        walletLabel.setForeground(Color.WHITE);
        
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        topPanel.add(walletLabel, BorderLayout.EAST);
        
        // Center panel with menu and cart
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridLayout(1, 2, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        centerPanel.setBackground(new Color(240, 240, 240));
        
        // Menu panel
        JPanel menuPanel = createMenuPanel();
        centerPanel.add(menuPanel);
        
        // Cart panel
        JPanel cartPanel = createCartPanel();
        centerPanel.add(cartPanel);
        
        // Bottom panel with buttons
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bottomPanel.setBackground(new Color(240, 240, 240));
        
        JButton placeOrderButton = new JButton("Place Order");
        placeOrderButton.setFont(new Font("Arial", Font.BOLD, 12));
        placeOrderButton.setBackground(new Color(0, 128, 0));
        placeOrderButton.setForeground(Color.WHITE);
        placeOrderButton.setPreferredSize(new Dimension(120, 35));
        placeOrderButton.addActionListener(e -> handlePlaceOrder());
        
        JButton clearCartButton = new JButton("Clear Cart");
        clearCartButton.setFont(new Font("Arial", Font.BOLD, 12));
        clearCartButton.setBackground(new Color(200, 100, 0));
        clearCartButton.setForeground(Color.WHITE);
        clearCartButton.setPreferredSize(new Dimension(120, 35));
        clearCartButton.addActionListener(e -> clearCart());
        
        JButton myOrdersButton = new JButton("My Orders");
        myOrdersButton.setFont(new Font("Arial", Font.BOLD, 12));
        myOrdersButton.setBackground(new Color(70, 130, 180));
        myOrdersButton.setForeground(Color.WHITE);
        myOrdersButton.setPreferredSize(new Dimension(120, 35));
        myOrdersButton.addActionListener(e -> openMyOrders());
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 12));
        logoutButton.setBackground(new Color(128, 0, 0));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setPreferredSize(new Dimension(120, 35));
        logoutButton.addActionListener(e -> handleLogout());
        
        bottomPanel.add(placeOrderButton);
        bottomPanel.add(clearCartButton);
        bottomPanel.add(myOrdersButton);
        bottomPanel.add(logoutButton);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
    }
    
    /**
     * Creates the menu panel with food items.
     */
    private JPanel createMenuPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Available Menu"));
        panel.setBackground(Color.WHITE);
        
        // Menu table
        menuTableModel = new DefaultTableModel(new String[]{"ID", "Item Name", "Category", "Price", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        menuTable = new JTable(menuTableModel);
        menuTable.setFont(new Font("Arial", Font.PLAIN, 11));
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menuTable.getColumnModel().getColumn(0).setPreferredWidth(30);
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        menuTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        menuTable.getColumnModel().getColumn(3).setPreferredWidth(60);
        menuTable.getColumnModel().getColumn(4).setPreferredWidth(60);
        
        JScrollPane scrollPane = new JScrollPane(menuTable);
        
        // Add to cart panel
        JPanel addPanel = new JPanel();
        addPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        addPanel.setBackground(new Color(200, 220, 240));
        
        JLabel qtyLabel = new JLabel("Quantity:");
        qtyLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        quantitySpinner.setFont(new Font("Arial", Font.PLAIN, 11));
        quantitySpinner.setPreferredSize(new Dimension(60, 25));
        
        JButton addButton = new JButton("Add to Cart");
        addButton.setFont(new Font("Arial", Font.BOLD, 11));
        addButton.setBackground(new Color(70, 130, 180));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> handleAddToCart());
        
        addPanel.add(qtyLabel);
        addPanel.add(quantitySpinner);
        addPanel.add(addButton);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(addPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Creates the shopping cart panel.
     */
    private JPanel createCartPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Shopping Cart"));
        panel.setBackground(Color.WHITE);
        
        // Cart table
        cartTableModel = new DefaultTableModel(new String[]{"Item Name", "Qty", "Price", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        cartTable = new JTable(cartTableModel);
        cartTable.setFont(new Font("Arial", Font.PLAIN, 11));
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(cartTable);
        
        // Total panel
        JPanel totalPanel = new JPanel();
        totalPanel.setLayout(new BorderLayout());
        totalPanel.setBackground(new Color(220, 220, 220));
        totalPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        totalLabel = new JLabel("Total: Rs. 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 12));
        
        JButton removeButton = new JButton("Remove Selected");
        removeButton.setFont(new Font("Arial", Font.BOLD, 11));
        removeButton.setBackground(new Color(200, 0, 0));
        removeButton.setForeground(Color.WHITE);
        removeButton.addActionListener(e -> handleRemoveFromCart());
        
        totalPanel.add(totalLabel, BorderLayout.WEST);
        totalPanel.add(removeButton, BorderLayout.EAST);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(totalPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Loads menu items from database.
     */
    private void loadMenuItems() {
        new Thread(() -> {
            try {
                List<FoodItem> items = foodService.getAllAvailableFoodItems();
                SwingUtilities.invokeLater(() -> {
                    menuTableModel.setRowCount(0);
                    for (FoodItem item : items) {
                        menuTableModel.addRow(new Object[]{
                            item.getItemId(),
                            item.getItemName(),
                            item.getCategory(),
                            "Rs. " + String.format("%.2f", item.getPrice()),
                            item.getStockQuantity()
                        });
                    }
                });
            } catch (DatabaseException e) {
                JOptionPane.showMessageDialog(this, "Error loading menu: " + e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }).start();
    }
    
    /**
     * Handles adding item to cart.
     */
    private void handleAddToCart() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int itemId = (int) menuTableModel.getValueAt(selectedRow, 0);
        String itemName = (String) menuTableModel.getValueAt(selectedRow, 1);
        String priceStr = (String) menuTableModel.getValueAt(selectedRow, 3);
        double price = Double.parseDouble(priceStr.replace("Rs. ", ""));
        int quantity = (int) quantitySpinner.getValue();
        
        // Check if item already in cart
        for (OrderItem item : currentOrder.getOrderItems()) {
            if (item.getItemId() == itemId) {
                item.setQuantity(item.getQuantity() + quantity);
                updateCartDisplay();
                return;
            }
        }
        
        // Add new item to cart
        OrderItem newItem = new OrderItem(itemId, itemName, quantity, price);
        currentOrder.addItem(newItem);
        updateCartDisplay();
    }
    
    /**
     * Updates cart display.
     */
    private void updateCartDisplay() {
        cartTableModel.setRowCount(0);
        for (OrderItem item : currentOrder.getOrderItems()) {
            cartTableModel.addRow(new Object[]{
                item.getItemName(),
                item.getQuantity(),
                "Rs. " + String.format("%.2f", item.getUnitPrice()),
                "Rs. " + String.format("%.2f", item.getTotalPrice())
            });
        }
        totalLabel.setText("Total: Rs. " + String.format("%.2f", currentOrder.getTotalAmount()));
    }
    
    /**
     * Handles removing item from cart.
     */
    private void handleRemoveFromCart() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item to remove", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String itemName = (String) cartTableModel.getValueAt(selectedRow, 0);
        for (OrderItem item : currentOrder.getOrderItems()) {
            if (item.getItemName().equals(itemName)) {
                currentOrder.removeItem(item.getItemId());
                updateCartDisplay();
                break;
            }
        }
    }
    
    /**
     * Handles placing order.
     */
    private void handlePlaceOrder() {
        if (currentOrder.getOrderItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        new Thread(() -> {
            try {
                int orderId = orderService.placeOrder(currentOrder);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Order placed successfully!\nOrder ID: " + orderId, 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    currentOrder = new Order(currentUser.getUserId());
                    clearCart();
                });
            } catch (InvalidOrderException | InsufficientStockException | DatabaseException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, 
                    "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
            }
        }).start();
    }
    
    /**
     * Clears cart.
     */
    private void clearCart() {
        currentOrder.clearItems();
        updateCartDisplay();
    }
    
    /**
     * Opens my orders view.
     */
    private void openMyOrders() {
        new MyOrdersDialog(this, currentUser);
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
