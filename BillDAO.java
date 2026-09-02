package com.canteen.dao;

import com.canteen.models.Bill;
import com.canteen.exceptions.DatabaseException;
import com.canteen.utils.DatabaseConnection;
import java.sql.*;
import java.util.*;

/**
 * Data Access Object (DAO) class for Bill entity.
 * Handles all database operations related to billing.
 */
public class BillDAO {
    private static final String INSERT_QUERY = 
        "INSERT INTO bills (order_id, user_id, subtotal, tax_amount, discount_amount, total_amount, payment_method, payment_status, bill_notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SELECT_BY_ID = 
        "SELECT * FROM bills WHERE bill_id = ?";
    private static final String SELECT_BY_ORDER_ID = 
        "SELECT * FROM bills WHERE order_id = ?";
    private static final String SELECT_BY_USER = 
        "SELECT * FROM bills WHERE user_id = ? ORDER BY bill_date DESC";
    private static final String SELECT_ALL = 
        "SELECT * FROM bills ORDER BY bill_date DESC";
    private static final String SELECT_PAID_BILLS = 
        "SELECT * FROM bills WHERE payment_status = 'PAID' ORDER BY bill_date DESC";
    private static final String SELECT_PENDING_BILLS = 
        "SELECT * FROM bills WHERE payment_status = 'PENDING' ORDER BY bill_date DESC";
    private static final String UPDATE_QUERY = 
        "UPDATE bills SET subtotal = ?, tax_amount = ?, discount_amount = ?, total_amount = ?, payment_status = ?, bill_notes = ? WHERE bill_id = ?";
    private static final String UPDATE_PAYMENT_STATUS = 
        "UPDATE bills SET payment_status = ? WHERE bill_id = ?";
    private static final String DELETE_QUERY = 
        "DELETE FROM bills WHERE bill_id = ?";
    
    private DatabaseConnection dbConnection;
    
    public BillDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Creates a new bill.
     * @param bill Bill object to create
     * @return auto-generated bill ID
     * @throws DatabaseException if creation fails
     */
    public synchronized int createBill(Bill bill) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = conn.prepareStatement(INSERT_QUERY, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, bill.getOrderId());
            pstmt.setInt(2, bill.getUserId());
            pstmt.setDouble(3, bill.getSubtotal());
            pstmt.setDouble(4, bill.getTaxAmount());
            pstmt.setDouble(5, bill.getDiscountAmount());
            pstmt.setDouble(6, bill.getTotalAmount());
            pstmt.setString(7, bill.getPaymentMethod());
            pstmt.setString(8, bill.getPaymentStatus());
            pstmt.setString(9, bill.getBillNotes());
            
            pstmt.executeUpdate();
            rs = pstmt.getGeneratedKeys();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            throw new DatabaseException("Failed to create bill: Unable to retrieve bill ID");
        } catch (SQLException e) {
            throw new DatabaseException("Error creating bill: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves a bill by bill ID.
     * @param billId The bill ID
     * @return Bill object if found, null otherwise
     * @throws DatabaseException if query fails
     */
    public Bill getBillById(int billId) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = conn.prepareStatement(SELECT_BY_ID);
            pstmt.setInt(1, billId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToBill(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving bill: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves a bill by order ID.
     * @param orderId The order ID
     * @return Bill object if found, null otherwise
     * @throws DatabaseException if query fails
     */
    public Bill getBillByOrderId(int orderId) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = conn.prepareStatement(SELECT_BY_ORDER_ID);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToBill(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving bill: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves all bills for a specific user.
     * @param userId The user ID
     * @return List of Bill objects
     * @throws DatabaseException if query fails
     */
    public List<Bill> getBillsByUserId(int userId) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Bill> bills = new ArrayList<>();
        
        try {
            pstmt = conn.prepareStatement(SELECT_BY_USER);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bills.add(mapResultSetToBill(rs));
            }
            return bills;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving user bills: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves all bills.
     * @return List of Bill objects
     * @throws DatabaseException if query fails
     */
    public List<Bill> getAllBills() throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Bill> bills = new ArrayList<>();
        
        try {
            pstmt = conn.prepareStatement(SELECT_ALL);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bills.add(mapResultSetToBill(rs));
            }
            return bills;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving bills: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves all paid bills.
     * @return List of paid Bill objects
     * @throws DatabaseException if query fails
     */
    public List<Bill> getPaidBills() throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Bill> bills = new ArrayList<>();
        
        try {
            pstmt = conn.prepareStatement(SELECT_PAID_BILLS);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bills.add(mapResultSetToBill(rs));
            }
            return bills;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving paid bills: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves all pending bills.
     * @return List of pending Bill objects
     * @throws DatabaseException if query fails
     */
    public List<Bill> getPendingBills() throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Bill> bills = new ArrayList<>();
        
        try {
            pstmt = conn.prepareStatement(SELECT_PENDING_BILLS);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bills.add(mapResultSetToBill(rs));
            }
            return bills;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving pending bills: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Updates bill information.
     * @param bill Bill object with updated data
     * @throws DatabaseException if update fails
     */
    public synchronized void updateBill(Bill bill) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        
        try {
            pstmt = conn.prepareStatement(UPDATE_QUERY);
            pstmt.setDouble(1, bill.getSubtotal());
            pstmt.setDouble(2, bill.getTaxAmount());
            pstmt.setDouble(3, bill.getDiscountAmount());
            pstmt.setDouble(4, bill.getTotalAmount());
            pstmt.setString(5, bill.getPaymentStatus());
            pstmt.setString(6, bill.getBillNotes());
            pstmt.setInt(7, bill.getBillId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating bill: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeStatement(pstmt);
        }
    }
    
    /**
     * Updates payment status of a bill.
     * @param billId The bill ID
     * @param paymentStatus The payment status
     * @throws DatabaseException if update fails
     */
    public synchronized void updatePaymentStatus(int billId, String paymentStatus) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        
        try {
            pstmt = conn.prepareStatement(UPDATE_PAYMENT_STATUS);
            pstmt.setString(1, paymentStatus);
            pstmt.setInt(2, billId);
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating payment status: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeStatement(pstmt);
        }
    }
    
    /**
     * Deletes a bill.
     * @param billId The bill ID
     * @throws DatabaseException if deletion fails
     */
    public synchronized void deleteBill(int billId) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        
        try {
            pstmt = conn.prepareStatement(DELETE_QUERY);
            pstmt.setInt(1, billId);
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting bill: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeStatement(pstmt);
        }
    }
    
    /**
     * Maps a ResultSet row to a Bill object.
     * @param rs ResultSet containing bill data
     * @return Bill object
     * @throws SQLException if mapping fails
     */
    private Bill mapResultSetToBill(ResultSet rs) throws SQLException {
        return new Bill(
            rs.getInt("bill_id"),
            rs.getInt("order_id"),
            rs.getInt("user_id"),
            rs.getDouble("subtotal"),
            rs.getDouble("tax_amount"),
            rs.getDouble("discount_amount"),
            rs.getDouble("total_amount"),
            rs.getString("payment_method"),
            rs.getString("payment_status"),
            rs.getTimestamp("bill_date"),
            rs.getString("bill_notes")
        );
    }
}
