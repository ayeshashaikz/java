package com.canteen.services;

import com.canteen.models.Bill;
import com.canteen.models.Order;
import com.canteen.dao.BillDAO;
import com.canteen.exceptions.*;
import java.util.*;

/**
 * Service class for billing operations.
 * Handles bill generation, payment processing, and billing management.
 */
public class BillingService {
    private BillDAO billDAO;
    private OrderService orderService;
    private UserService userService;
    private static volatile BillingService instance;
    
    private static final double TAX_PERCENTAGE = 5.0; // 5% tax
    
    private BillingService() {
        this.billDAO = new BillDAO();
        this.orderService = OrderService.getInstance();
        this.userService = UserService.getInstance();
    }
    
    /**
     * Gets singleton instance of BillingService.
     */
    public static BillingService getInstance() {
        if (instance == null) {
            synchronized (BillingService.class) {
                if (instance == null) {
                    instance = new BillingService();
                }
            }
        }
        return instance;
    }
    
    /**
     * Generates a bill for an order.
     * @param orderId The order ID
     * @param discountPercentage The discount percentage (0 if no discount)
     * @param paymentMethod The payment method
     * @return Bill ID if successful
     * @throws InvalidOrderException if order is invalid
     * @throws DatabaseException if operation fails
     */
    public synchronized int generateBill(int orderId, double discountPercentage, String paymentMethod) 
            throws InvalidOrderException, DatabaseException {
        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            throw new InvalidOrderException("Order not found");
        }
        
        // Check if bill already exists for this order
        Bill existingBill = billDAO.getBillByOrderId(orderId);
        if (existingBill != null) {
            throw new InvalidOrderException("Bill already exists for this order");
        }
        
        // Create bill
        Bill bill = new Bill(orderId, order.getUserId(), order.getTotalAmount(), 
                            0.0, 0.0, paymentMethod);
        bill.applyTax(TAX_PERCENTAGE);
        bill.applyDiscount(discountPercentage);
        
        return billDAO.createBill(bill);
    }
    
    /**
     * Gets a bill by bill ID.
     * @param billId The bill ID
     * @return Bill object if found
     * @throws DatabaseException if query fails
     */
    public Bill getBillById(int billId) throws DatabaseException {
        return billDAO.getBillById(billId);
    }
    
    /**
     * Gets a bill by order ID.
     * @param orderId The order ID
     * @return Bill object if found
     * @throws DatabaseException if query fails
     */
    public Bill getBillByOrderId(int orderId) throws DatabaseException {
        return billDAO.getBillByOrderId(orderId);
    }
    
    /**
     * Gets all bills for a user.
     * @param userId The user ID
     * @return List of Bill objects
     * @throws DatabaseException if query fails
     */
    public List<Bill> getBillsByUserId(int userId) throws DatabaseException {
        return billDAO.getBillsByUserId(userId);
    }
    
    /**
     * Gets all bills (admin function).
     * @return List of all Bill objects
     * @throws DatabaseException if query fails
     */
    public List<Bill> getAllBills() throws DatabaseException {
        return billDAO.getAllBills();
    }
    
    /**
     * Gets all paid bills.
     * @return List of paid Bill objects
     * @throws DatabaseException if query fails
     */
    public List<Bill> getPaidBills() throws DatabaseException {
        return billDAO.getPaidBills();
    }
    
    /**
     * Gets all pending bills.
     * @return List of pending Bill objects
     * @throws DatabaseException if query fails
     */
    public List<Bill> getPendingBills() throws DatabaseException {
        return billDAO.getPendingBills();
    }
    
    /**
     * Processes payment for a bill.
     * Handles WALLET, CASH, and CARD payments.
     * @param billId The bill ID
     * @param paymentMethod The payment method
     * @throws PaymentException if payment fails
     * @throws DatabaseException if operation fails
     * @throws InvalidOrderException if order is invalid
     */
    public synchronized void processPayment(int billId, String paymentMethod) 
            throws PaymentException, DatabaseException, InvalidOrderException {
        Bill bill = getBillById(billId);
        if (bill == null) {
            throw new PaymentException("Bill not found");
        }
        
        if (bill.getPaymentStatus().equals("PAID")) {
            throw new PaymentException("Bill already paid");
        }
        
        // Process payment based on method
        if (paymentMethod.equals("WALLET")) {
            processWalletPayment(bill);
        } else if (paymentMethod.equals("CASH")) {
            processCashPayment(bill);
        } else if (paymentMethod.equals("CARD")) {
            processCardPayment(bill);
        } else {
            throw new PaymentException("Invalid payment method");
        }
        
        // Update bill status
        billDAO.updatePaymentStatus(billId, "PAID");
        orderService.confirmPayment(bill.getOrderId(), paymentMethod);
    }
    
    /**
     * Processes wallet payment.
     * @param bill The bill to pay
     * @throws PaymentException if payment fails
     * @throws DatabaseException if operation fails
     */
    private void processWalletPayment(Bill bill) throws PaymentException, DatabaseException {
        try {
            userService.updateWalletBalance(bill.getUserId(), -bill.getTotalAmount());
        } catch (DatabaseException e) {
            throw new PaymentException("Insufficient wallet balance", bill.getTotalAmount(), 0);
        }
    }
    
    /**
     * Processes cash payment.
     * @param bill The bill to pay
     */
    private void processCashPayment(Bill bill) {
        System.out.println("Cash payment processed for bill: " + bill.getBillId());
    }
    
    /**
     * Processes card payment.
     * In a real system, this would integrate with a payment gateway.
     * @param bill The bill to pay
     * @throws PaymentException if payment fails
     */
    private void processCardPayment(Bill bill) throws PaymentException {
        // Simulate card payment processing
        System.out.println("Card payment processed for bill: " + bill.getBillId());
    }
    
    /**
     * Updates a bill.
     * @param bill The bill to update
     * @throws DatabaseException if update fails
     */
    public void updateBill(Bill bill) throws DatabaseException {
        if (bill.getBillId() <= 0) {
            throw new DatabaseException("Invalid bill ID");
        }
        billDAO.updateBill(bill);
    }
    
    /**
     * Generates a receipt for a bill.
     * @param billId The bill ID
     * @return Receipt string
     * @throws DatabaseException if operation fails
     */
    public String generateReceipt(int billId) throws DatabaseException {
        Bill bill = getBillById(billId);
        if (bill == null) {
            throw new DatabaseException("Bill not found");
        }
        
        Order order = orderService.getOrderById(bill.getOrderId());
        if (order == null) {
            throw new DatabaseException("Order not found");
        }
        
        StringBuilder receipt = new StringBuilder();
        receipt.append("========== RECEIPT ==========\n");
        receipt.append("Bill ID: ").append(bill.getBillId()).append("\n");
        receipt.append("Order ID: ").append(bill.getOrderId()).append("\n");
        receipt.append("Date: ").append(bill.getBillDate()).append("\n");
        receipt.append("User ID: ").append(bill.getUserId()).append("\n");
        receipt.append("------ Items ------\n");
        
        for (var item : order.getOrderItems()) {
            receipt.append(String.format("%-30s %3d x %.2f = %.2f\n", 
                item.getItemName(), item.getQuantity(), item.getUnitPrice(), item.getTotalPrice()));
        }
        
        receipt.append("------ Charges ------\n");
        receipt.append(String.format("Subtotal: %.2f\n", bill.getSubtotal()));
        receipt.append(String.format("Tax (5%%): %.2f\n", bill.getTaxAmount()));
        receipt.append(String.format("Discount: -%.2f\n", bill.getDiscountAmount()));
        receipt.append(String.format("Total: %.2f\n", bill.getTotalAmount()));
        receipt.append("------ Payment ------\n");
        receipt.append("Method: ").append(bill.getPaymentMethod()).append("\n");
        receipt.append("Status: ").append(bill.getPaymentStatus()).append("\n");
        receipt.append("=============================\n");
        
        return receipt.toString();
    }
    
    /**
     * Gets daily sales report.
     * @return Total revenue for the day
     * @throws DatabaseException if operation fails
     */
    public double getDailySalesTotal() throws DatabaseException {
        List<Bill> paidBills = getPaidBills();
        double total = 0;
        
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date today = cal.getTime();
        
        for (Bill bill : paidBills) {
            if (bill.getBillDate().after(today)) {
                total += bill.getTotalAmount();
            }
        }
        
        return total;
    }
    
    /**
     * Gets monthly sales report.
     * @return Total revenue for the month
     * @throws DatabaseException if operation fails
     */
    public double getMonthlySalesTotal() throws DatabaseException {
        List<Bill> paidBills = getPaidBills();
        double total = 0;
        
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date monthStart = cal.getTime();
        
        for (Bill bill : paidBills) {
            if (bill.getBillDate().after(monthStart)) {
                total += bill.getTotalAmount();
            }
        }
        
        return total;
    }
}
