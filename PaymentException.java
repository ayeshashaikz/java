package com.canteen.exceptions;

/**
 * Custom exception for payment-related errors.
 */
public class PaymentException extends Exception {
    private double requiredAmount;
    private double availableAmount;
    
    public PaymentException(String message) {
        super(message);
    }
    
    public PaymentException(String message, double requiredAmount, double availableAmount) {
        super(message);
        this.requiredAmount = requiredAmount;
        this.availableAmount = availableAmount;
    }
    
    public PaymentException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public double getRequiredAmount() {
        return requiredAmount;
    }
    
    public double getAvailableAmount() {
        return availableAmount;
    }
}
