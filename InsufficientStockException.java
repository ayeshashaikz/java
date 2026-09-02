package com.canteen.exceptions;

/**
 * Custom exception for insufficient stock errors.
 */
public class InsufficientStockException extends Exception {
    private int requestedQuantity;
    private int availableQuantity;
    
    public InsufficientStockException(String message, int requestedQuantity, int availableQuantity) {
        super(message);
        this.requestedQuantity = requestedQuantity;
        this.availableQuantity = availableQuantity;
    }
    
    public InsufficientStockException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public int getRequestedQuantity() {
        return requestedQuantity;
    }
    
    public int getAvailableQuantity() {
        return availableQuantity;
    }
}
