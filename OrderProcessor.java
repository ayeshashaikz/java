package com.canteen.concurrent;

import com.canteen.models.Order;
import com.canteen.services.OrderService;
import com.canteen.exceptions.*;

/**
 * Thread for processing orders concurrently.
 * Each thread represents a user placing an order, demonstrating multithreading and synchronization.
 */
public class OrderProcessor extends Thread {
    private Order order;
    private OrderService orderService;
    private OrderResult result;
    private static int processorCount = 0;
    
    public OrderProcessor(Order order) {
        this.order = order;
        this.orderService = OrderService.getInstance();
        this.setName("OrderProcessor-" + (++processorCount));
    }
    
    /**
     * Runs the order processing thread.
     */
    @Override
    public void run() {
        result = new OrderResult();
        result.setProcessorName(this.getName());
        result.setStartTime(System.currentTimeMillis());
        
        try {
            System.out.println("[" + this.getName() + "] Processing order for user " + order.getUserId());
            
            // Place the order (synchronized operation)
            int orderId = orderService.placeOrder(order);
            
            result.setSuccess(true);
            result.setOrderId(orderId);
            result.setMessage("Order placed successfully. Order ID: " + orderId);
            
            System.out.println("[" + this.getName() + "] " + result.getMessage());
            
        } catch (InvalidOrderException e) {
            result.setSuccess(false);
            result.setMessage("Invalid order: " + e.getMessage());
            System.err.println("[" + this.getName() + "] Error: " + result.getMessage());
            
        } catch (InsufficientStockException e) {
            result.setSuccess(false);
            result.setMessage("Insufficient stock: " + e.getMessage() + 
                            " (Requested: " + e.getRequestedQuantity() + ", Available: " + e.getAvailableQuantity() + ")");
            System.err.println("[" + this.getName() + "] Error: " + result.getMessage());
            
        } catch (DatabaseException e) {
            result.setSuccess(false);
            result.setMessage("Database error: " + e.getMessage());
            System.err.println("[" + this.getName() + "] Error: " + result.getMessage());
        } finally {
            result.setEndTime(System.currentTimeMillis());
        }
    }
    
    /**
     * Gets the result of order processing.
     * @return OrderResult object
     */
    public OrderResult getResult() {
        return result;
    }
    
    /**
     * Inner class to hold order processing result.
     */
    public static class OrderResult {
        private String processorName;
        private int orderId;
        private boolean success;
        private String message;
        private long startTime;
        private long endTime;
        
        public OrderResult() {
        }
        
        public String getProcessorName() {
            return processorName;
        }
        
        public void setProcessorName(String processorName) {
            this.processorName = processorName;
        }
        
        public int getOrderId() {
            return orderId;
        }
        
        public void setOrderId(int orderId) {
            this.orderId = orderId;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public void setSuccess(boolean success) {
            this.success = success;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
        
        public long getStartTime() {
            return startTime;
        }
        
        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }
        
        public long getEndTime() {
            return endTime;
        }
        
        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }
        
        public long getProcessingTime() {
            return endTime - startTime;
        }
        
        @Override
        public String toString() {
            return String.format("[%s] OrderID: %d | Success: %s | Time: %dms | %s",
                processorName, orderId, success, getProcessingTime(), message);
        }
    }
}
