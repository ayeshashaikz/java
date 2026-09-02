package com.canteen.models;

import java.io.Serializable;
import java.util.*;

/**
 * Order model class representing a customer's order.
 */
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int orderId;
    private int userId;
    private List<OrderItem> orderItems;
    private double totalAmount;
    private String status; // PENDING, CONFIRMED, PREPARING, READY, DELIVERED, CANCELLED
    private Date orderDate;
    private Date deliveryDate;
    private String paymentStatus; // UNPAID, PAID
    private String paymentMethod; // CASH, WALLET, CARD
    
    // Constructors
    public Order() {
        this.orderItems = new ArrayList<>();
        this.status = "PENDING";
        this.orderDate = new Date();
        this.paymentStatus = "UNPAID";
    }
    
    public Order(int userId) {
        this();
        this.userId = userId;
    }
    
    public Order(int orderId, int userId, List<OrderItem> orderItems, double totalAmount,
                String status, Date orderDate, Date deliveryDate, String paymentStatus, String paymentMethod) {
        this.orderId = orderId;
        this.userId = userId;
        this.orderItems = new ArrayList<>(orderItems);
        this.totalAmount = totalAmount;
        this.status = status;
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.paymentStatus = paymentStatus;
        this.paymentMethod = paymentMethod;
    }
    
    // Getters and Setters
    public int getOrderId() {
        return orderId;
    }
    
    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public List<OrderItem> getOrderItems() {
        return new ArrayList<>(orderItems);
    }
    
    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = new ArrayList<>(orderItems);
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Date getOrderDate() {
        return orderDate;
    }
    
    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }
    
    public Date getDeliveryDate() {
        return deliveryDate;
    }
    
    public void setDeliveryDate(Date deliveryDate) {
        this.deliveryDate = deliveryDate;
    }
    
    public String getPaymentStatus() {
        return paymentStatus;
    }
    
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    /**
     * Adds an OrderItem to the order and recalculates total.
     * @param item The OrderItem to add
     */
    public void addItem(OrderItem item) {
        this.orderItems.add(item);
        calculateTotal();
    }
    
    /**
     * Removes an OrderItem from the order.
     * @param itemId The item ID to remove
     * @return true if item was removed, false otherwise
     */
    public boolean removeItem(int itemId) {
        boolean removed = orderItems.removeIf(item -> item.getItemId() == itemId);
        if (removed) {
            calculateTotal();
        }
        return removed;
    }
    
    /**
     * Calculates the total amount of the order.
     */
    public synchronized void calculateTotal() {
        this.totalAmount = orderItems.stream()
                .mapToDouble(OrderItem::getTotalPrice)
                .sum();
    }
    
    /**
     * Clears all items from the order.
     */
    public void clearItems() {
        this.orderItems.clear();
        this.totalAmount = 0;
    }
    
    /**
     * Gets the number of items in the order.
     */
    public int getItemCount() {
        return orderItems.size();
    }
    
    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", userId=" + userId +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                ", paymentStatus='" + paymentStatus + '\'' +
                ", itemCount=" + orderItems.size() +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Order order = (Order) obj;
        return orderId == order.orderId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(orderId);
    }
}
