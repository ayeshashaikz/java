package com.canteen.services;

import com.canteen.models.Order;
import com.canteen.models.OrderItem;
import com.canteen.dao.OrderDAO;
import com.canteen.exceptions.*;
import java.util.*;

/**
 * Service class for order management.
 * Handles order creation, modification, and cancellation with thread-safe operations.
 */
public class OrderService {
    private OrderDAO orderDAO;
    private FoodService foodService;
    private UserService userService;
    private static volatile OrderService instance;
    
    private OrderService() {
        this.orderDAO = new OrderDAO();
        this.foodService = FoodService.getInstance();
        this.userService = UserService.getInstance();
    }
    
    /**
     * Gets singleton instance of OrderService.
     */
    public static OrderService getInstance() {
        if (instance == null) {
            synchronized (OrderService.class) {
                if (instance == null) {
                    instance = new OrderService();
                }
            }
        }
        return instance;
    }
    
    /**
     * Places a new order (thread-safe).
     * Checks stock availability and updates inventory.
     * @param order Order object with items
     * @return Order ID if successful
     * @throws InvalidOrderException if order is invalid
     * @throws InsufficientStockException if stock is insufficient
     * @throws DatabaseException if database operation fails
     */
    public synchronized int placeOrder(Order order) throws InvalidOrderException, InsufficientStockException, DatabaseException {
        validateOrder(order);
        
        // Check stock availability for all items first
        for (OrderItem item : order.getOrderItems()) {
            if (!foodService.isInStock(item.getItemId(), item.getQuantity())) {
                throw new InsufficientStockException(
                    "Insufficient stock for item: " + item.getItemName(),
                    item.getQuantity(),
                    0
                );
            }
        }
        
        // Reduce stock for all items
        for (OrderItem item : order.getOrderItems()) {
            try {
                foodService.reduceStock(item.getItemId(), item.getQuantity());
            } catch (InsufficientStockException e) {
                // Restore previously reduced stock
                for (OrderItem restoredItem : order.getOrderItems()) {
                    if (restoredItem.getItemId() == item.getItemId()) break;
                    try {
                        foodService.increaseStock(restoredItem.getItemId(), restoredItem.getQuantity());
                    } catch (DatabaseException ex) {
                        System.err.println("Error restoring stock: " + ex.getMessage());
                    }
                }
                throw e;
            }
        }
        
        // Create order in database
        return orderDAO.createOrder(order);
    }
    
    /**
     * Gets an order by order ID.
     * @param orderId The order ID
     * @return Order object if found
     * @throws DatabaseException if query fails
     */
    public Order getOrderById(int orderId) throws DatabaseException {
        return orderDAO.getOrderById(orderId);
    }
    
    /**
     * Gets all orders for a user.
     * @param userId The user ID
     * @return List of Order objects
     * @throws DatabaseException if query fails
     */
    public List<Order> getOrdersByUserId(int userId) throws DatabaseException {
        return orderDAO.getOrdersByUserId(userId);
    }
    
    /**
     * Gets all orders (admin function).
     * @return List of all Order objects
     * @throws DatabaseException if query fails
     */
    public List<Order> getAllOrders() throws DatabaseException {
        return orderDAO.getAllOrders();
    }
    
    /**
     * Updates order status (admin function).
     * @param orderId The order ID
     * @param status The new status
     * @throws DatabaseException if update fails
     */
    public void updateOrderStatus(int orderId, String status) throws DatabaseException {
        if (!isValidStatus(status)) {
            throw new DatabaseException("Invalid order status: " + status);
        }
        orderDAO.updateOrderStatus(orderId, status);
    }
    
    /**
     * Modifies an existing order (changes quantity).
     * Thread-safe operation.
     * @param orderId The order ID
     * @param itemId The item ID
     * @param newQuantity The new quantity
     * @throws InvalidOrderException if order cannot be modified
     * @throws InsufficientStockException if stock is insufficient
     * @throws DatabaseException if operation fails
     */
    public synchronized void modifyOrderItem(int orderId, int itemId, int newQuantity) 
            throws InvalidOrderException, InsufficientStockException, DatabaseException {
        Order order = getOrderById(orderId);
        if (order == null) {
            throw new InvalidOrderException("Order not found");
        }
        
        if (!order.getStatus().equals("PENDING")) {
            throw new InvalidOrderException("Cannot modify order with status: " + order.getStatus());
        }
        
        // Find the order item
        OrderItem orderItem = null;
        for (OrderItem item : order.getOrderItems()) {
            if (item.getItemId() == itemId) {
                orderItem = item;
                break;
            }
        }
        
        if (orderItem == null) {
            throw new InvalidOrderException("Item not found in order");
        }
        
        int quantityDifference = newQuantity - orderItem.getQuantity();
        
        if (quantityDifference > 0) {
            // Need to reduce additional stock
            if (!foodService.isInStock(itemId, quantityDifference)) {
                throw new InsufficientStockException(
                    "Insufficient stock available",
                    quantityDifference,
                    0
                );
            }
            foodService.reduceStock(itemId, quantityDifference);
        } else if (quantityDifference < 0) {
            // Return stock
            foodService.increaseStock(itemId, Math.abs(quantityDifference));
        }
        
        orderItem.setQuantity(newQuantity);
        order.calculateTotal();
    }
    
    /**
     * Removes an item from order.
     * Thread-safe operation.
     * @param orderId The order ID
     * @param itemId The item ID
     * @throws InvalidOrderException if order cannot be modified
     * @throws DatabaseException if operation fails
     */
    public synchronized void removeOrderItem(int orderId, int itemId) 
            throws InvalidOrderException, DatabaseException {
        Order order = getOrderById(orderId);
        if (order == null) {
            throw new InvalidOrderException("Order not found");
        }
        
        if (!order.getStatus().equals("PENDING")) {
            throw new InvalidOrderException("Cannot modify order with status: " + order.getStatus());
        }
        
        // Find and remove item
        OrderItem removedItem = null;
        for (OrderItem item : order.getOrderItems()) {
            if (item.getItemId() == itemId) {
                removedItem = item;
                break;
            }
        }
        
        if (removedItem == null) {
            throw new InvalidOrderException("Item not found in order");
        }
        
        // Return stock
        foodService.increaseStock(itemId, removedItem.getQuantity());
        order.removeItem(itemId);
    }
    
    /**
     * Cancels an order (thread-safe).
     * Restores stock for all items.
     * @param orderId The order ID
     * @throws InvalidOrderException if order cannot be cancelled
     * @throws DatabaseException if operation fails
     */
    public synchronized void cancelOrder(int orderId) throws InvalidOrderException, DatabaseException {
        Order order = getOrderById(orderId);
        if (order == null) {
            throw new InvalidOrderException("Order not found");
        }
        
        if (order.getStatus().equals("DELIVERED") || order.getStatus().equals("CANCELLED")) {
            throw new InvalidOrderException("Cannot cancel order with status: " + order.getStatus());
        }
        
        // Restore stock for all items
        for (OrderItem item : order.getOrderItems()) {
            try {
                foodService.increaseStock(item.getItemId(), item.getQuantity());
            } catch (DatabaseException e) {
                System.err.println("Error restoring stock for item " + item.getItemId() + ": " + e.getMessage());
            }
        }
        
        // Delete order
        orderDAO.cancelOrder(orderId);
    }
    
    /**
     * Confirms payment for an order.
     * @param orderId The order ID
     * @param paymentMethod The payment method
     * @throws InvalidOrderException if order cannot be paid
     * @throws DatabaseException if operation fails
     */
    public void confirmPayment(int orderId, String paymentMethod) throws InvalidOrderException, DatabaseException {
        Order order = getOrderById(orderId);
        if (order == null) {
            throw new InvalidOrderException("Order not found");
        }
        
        orderDAO.updatePaymentStatus(orderId, "PAID", paymentMethod);
    }
    
    /**
     * Validates order data.
     * @param order The order to validate
     * @throws InvalidOrderException if validation fails
     */
    private void validateOrder(Order order) throws InvalidOrderException {
        if (order.getUserId() <= 0) {
            throw new InvalidOrderException("Invalid user ID");
        }
        
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            throw new InvalidOrderException("Order must contain at least one item");
        }
        
        for (OrderItem item : order.getOrderItems()) {
            if (item.getQuantity() <= 0) {
                throw new InvalidOrderException("Item quantity must be greater than zero");
            }
            if (item.getUnitPrice() < 0) {
                throw new InvalidOrderException("Item price cannot be negative");
            }
        }
    }
    
    /**
     * Checks if a status is valid.
     * @param status The status to check
     * @return true if valid, false otherwise
     */
    private boolean isValidStatus(String status) {
        return status != null && 
               (status.equals("PENDING") || 
                status.equals("CONFIRMED") || 
                status.equals("PREPARING") || 
                status.equals("READY") || 
                status.equals("DELIVERED") || 
                status.equals("CANCELLED"));
    }
}
