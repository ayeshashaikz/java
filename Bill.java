package com.canteen.models;

import java.io.Serializable;
import java.util.Date;

/**
 * Bill model class representing a billing record.
 */
public class Bill implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int billId;
    private int orderId;
    private int userId;
    private double subtotal;
    private double taxAmount;
    private double discountAmount;
    private double totalAmount;
    private String paymentMethod; // CASH, WALLET, CARD
    private String paymentStatus; // PAID, PENDING, FAILED
    private Date billDate;
    private String billNotes;
    
    // Constructors
    public Bill() {
        this.billDate = new Date();
    }
    
    public Bill(int orderId, int userId, double subtotal, double taxAmount, 
               double discountAmount, String paymentMethod) {
        this.orderId = orderId;
        this.userId = userId;
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.discountAmount = discountAmount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = "PENDING";
        this.billDate = new Date();
        calculateTotal();
    }
    
    public Bill(int billId, int orderId, int userId, double subtotal, double taxAmount,
               double discountAmount, double totalAmount, String paymentMethod,
               String paymentStatus, Date billDate, String billNotes) {
        this.billId = billId;
        this.orderId = orderId;
        this.userId = userId;
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.discountAmount = discountAmount;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.billDate = billDate;
        this.billNotes = billNotes;
    }
    
    // Getters and Setters
    public int getBillId() {
        return billId;
    }
    
    public void setBillId(int billId) {
        this.billId = billId;
    }
    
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
    
    public double getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
        calculateTotal();
    }
    
    public double getTaxAmount() {
        return taxAmount;
    }
    
    public void setTaxAmount(double taxAmount) {
        this.taxAmount = taxAmount;
        calculateTotal();
    }
    
    public double getDiscountAmount() {
        return discountAmount;
    }
    
    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
        calculateTotal();
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public String getPaymentStatus() {
        return paymentStatus;
    }
    
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    
    public Date getBillDate() {
        return billDate;
    }
    
    public void setBillDate(Date billDate) {
        this.billDate = billDate;
    }
    
    public String getBillNotes() {
        return billNotes;
    }
    
    public void setBillNotes(String billNotes) {
        this.billNotes = billNotes;
    }
    
    /**
     * Calculates the total amount: subtotal + tax - discount
     */
    public void calculateTotal() {
        this.totalAmount = subtotal + taxAmount - discountAmount;
        if (this.totalAmount < 0) {
            this.totalAmount = 0;
        }
    }
    
    /**
     * Applies a tax percentage to the subtotal.
     * @param taxPercentage The tax percentage (e.g., 5 for 5%)
     */
    public void applyTax(double taxPercentage) {
        this.taxAmount = (subtotal * taxPercentage) / 100;
        calculateTotal();
    }
    
    /**
     * Applies a discount percentage.
     * @param discountPercentage The discount percentage (e.g., 10 for 10%)
     */
    public void applyDiscount(double discountPercentage) {
        this.discountAmount = (subtotal * discountPercentage) / 100;
        calculateTotal();
    }
    
    @Override
    public String toString() {
        return "Bill{" +
                "billId=" + billId +
                ", orderId=" + orderId +
                ", userId=" + userId +
                ", subtotal=" + subtotal +
                ", taxAmount=" + taxAmount +
                ", discountAmount=" + discountAmount +
                ", totalAmount=" + totalAmount +
                ", paymentStatus='" + paymentStatus + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Bill bill = (Bill) obj;
        return billId == bill.billId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(billId);
    }
}
