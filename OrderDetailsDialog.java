package com.canteen.gui;

import javax.swing.*;
import java.awt.*;
import com.canteen.models.Order;
import com.canteen.services.OrderService;
import com.canteen.exceptions.DatabaseException;

/**
 * Order Details Dialog - Display order details
 */
public class OrderDetailsDialog extends JDialog {
    private int orderId;
    private OrderService orderService;
    
    public OrderDetailsDialog(Window parent, int orderId) {
        super(parent, "Order Details", JDialog.DEFAULT_MODALITY_TYPE);
        this.orderId = orderId;
        this.orderService = OrderService.getInstance();
        
        initializeGUI();
        loadOrderDetails();
    }
    
    private void initializeGUI() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(getParent());
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 240, 240));
        
        JTextArea detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        detailsArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        
        JScrollPane scrollPane = new JScrollPane(detailsArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("Arial", Font.BOLD, 12));
        closeButton.setBackground(new Color(100, 100, 100));
        closeButton.setForeground(Color.WHITE);
        closeButton.addActionListener(e -> dispose());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(240, 240, 240));
        buttonPanel.add(closeButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);
        setVisible(true);
    }
    
    private void loadOrderDetails() {
        new Thread(() -> {
            try {
                Order order = orderService.getOrderById(orderId);
                if (order != null) {
                    StringBuilder details = new StringBuilder();
                    details.append("Order ID: ").append(order.getOrderId()).append("\n");
                    details.append("User ID: ").append(order.getUserId()).append("\n");
                    details.append("Order Date: ").append(order.getOrderDate()).append("\n");
                    details.append("Status: ").append(order.getStatus()).append("\n");
                    details.append("Payment Status: ").append(order.getPaymentStatus()).append("\n");
                    details.append("Payment Method: ").append(order.getPaymentMethod()).append("\n");
                    details.append("\n---------- Items ----------\n");
                    
                    for (var item : order.getOrderItems()) {
                        details.append(item.getItemName()).append(" x ").append(item.getQuantity())
                            .append(" = Rs. ").append(String.format("%.2f", item.getTotalPrice())).append("\n");
                    }
                    
                    details.append("\n---------- Total ----------\n");
                    details.append("Total Amount: Rs. ").append(String.format("%.2f", order.getTotalAmount()));
                    
                    String finalDetails = details.toString();
                    SwingUtilities.invokeLater(() -> {
                        JTextArea detailsArea = null;
                        for (Component comp : getContentPane().getComponents()) {
                            if (comp instanceof JScrollPane) {
                                detailsArea = (JTextArea) ((JScrollPane) comp).getViewport().getView();
                            }
                        }
                        if (detailsArea != null) {
                            detailsArea.setText(finalDetails);
                        }
                    });
                }
            } catch (DatabaseException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, 
                    "Error loading details: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
            }
        }).start();
    }
}
