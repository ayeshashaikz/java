package com.canteen.gui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import com.canteen.models.User;
import com.canteen.models.Order;
import com.canteen.services.OrderService;
import com.canteen.exceptions.DatabaseException;

/**
 * My Orders Dialog - Display user's order history
 */
public class MyOrdersDialog extends JDialog {
    private User user;
    private OrderService orderService;
    private JTable ordersTable;
    private DefaultTableModel tableModel;
    
    public MyOrdersDialog(Frame parent, User user) {
        super(parent, "My Orders", true);
        this.user = user;
        this.orderService = OrderService.getInstance();
        
        initializeGUI();
        loadOrders();
    }
    
    private void initializeGUI() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(getParent());
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 240));
        
        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(70, 130, 180));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        JLabel titleLabel = new JLabel("Your Order History");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Table panel
        JPanel tablePanel = new JPanel();
        tablePanel.setLayout(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tablePanel.setBackground(Color.WHITE);
        
        tableModel = new DefaultTableModel(new String[]{
            "Order ID", "Date", "Items", "Total", "Status", "Payment"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        ordersTable = new JTable(tableModel);
        ordersTable.setFont(new Font("Arial", Font.PLAIN, 11));
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordersTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    handleViewOrderDetails();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(ordersTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(new Color(240, 240, 240));
        
        JButton viewButton = new JButton("View Details");
        viewButton.setFont(new Font("Arial", Font.BOLD, 11));
        viewButton.setBackground(new Color(70, 130, 180));
        viewButton.setForeground(Color.WHITE);
        viewButton.addActionListener(e -> handleViewOrderDetails());
        
        JButton cancelButton = new JButton("Cancel Order");
        cancelButton.setFont(new Font("Arial", Font.BOLD, 11));
        cancelButton.setBackground(new Color(200, 0, 0));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.addActionListener(e -> handleCancelOrder());
        
        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("Arial", Font.BOLD, 11));
        closeButton.setBackground(new Color(100, 100, 100));
        closeButton.setForeground(Color.WHITE);
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(viewButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(closeButton);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
    }
    
    /**
     * Loads user's orders from database.
     */
    private void loadOrders() {
        new Thread(() -> {
            try {
                List<Order> orders = orderService.getOrdersByUserId(user.getUserId());
                SwingUtilities.invokeLater(() -> {
                    tableModel.setRowCount(0);
                    for (Order order : orders) {
                        tableModel.addRow(new Object[]{
                            order.getOrderId(),
                            order.getOrderDate(),
                            order.getItemCount(),
                            "Rs. " + String.format("%.2f", order.getTotalAmount()),
                            order.getStatus(),
                            order.getPaymentStatus()
                        });
                    }
                });
            } catch (DatabaseException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(MyOrdersDialog.this, 
                    "Error loading orders: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
            }
        }).start();
    }
    
    /**
     * Handles viewing order details.
     */
    private void handleViewOrderDetails() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int orderId = (int) tableModel.getValueAt(selectedRow, 0);
        new OrderDetailsDialog(this, orderId);
    }
    
    /**
     * Handles canceling order.
     */
    private void handleCancelOrder() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int orderId = (int) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 4);
        
        if (status.equals("DELIVERED") || status.equals("CANCELLED")) {
            JOptionPane.showMessageDialog(this, "Cannot cancel order with status: " + status, 
                "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel this order?", 
            "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                try {
                    orderService.cancelOrder(orderId);
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(MyOrdersDialog.this, "Order cancelled successfully", 
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadOrders();
                    });
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(MyOrdersDialog.this, 
                        "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                }
            }).start();
        }
    }
}
