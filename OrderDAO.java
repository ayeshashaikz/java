package com.canteen.dao;

import com.canteen.models.Order;
import com.canteen.models.OrderItem;
import com.canteen.exceptions.DatabaseException;
import com.canteen.utils.DatabaseConnection;
import java.sql.*;
import java.util.*;

/**
 * Data Access Object (DAO) class for Order entity.
 * Handles all database operations related to orders.
 */
public class OrderDAO {
    private static final String INSERT_ORDER = 
        "INSERT INTO orders (user_id, total_amount, status, payment_status, payment_method) VALUES (?, ?, ?, ?, ?)";
    private static final String INSERT_ORDER_ITEM = 
        "INSERT INTO order_items (order_id, item_id, item_name, quantity, unit_price, total_price) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT_BY_ID = 
        "SELECT * FROM orders WHERE order_id = ?";
    private static final String SELECT_BY_USER = 
        "SELECT * FROM orders WHERE user_id = ? ORDER BY order_date DESC";
    private static final String SELECT_ALL = 
        "SELECT * FROM orders ORDER BY order_date DESC";
    private static final String UPDATE_ORDER_STATUS = 
        "UPDATE orders SET status = ? WHERE order_id = ?";
    private static final String UPDATE_PAYMENT_STATUS = 
        "UPDATE orders SET payment_status = ?, payment_method = ? WHERE order_id = ?";
    private static final String DELETE_ORDER = 
        "DELETE FROM orders WHERE order_id = ?";
    private static final String SELECT_ORDER_ITEMS = 
        "SELECT * FROM order_items WHERE order_id = ?";
    private static final String DELETE_ORDER_ITEMS = 
        "DELETE FROM order_items WHERE order_id = ?";
    
    private DatabaseConnection dbConnection;
    
    public OrderDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Creates a new order with items.
     * @param order Order object to create
     * @return auto-generated order ID
     * @throws DatabaseException if creation fails
     */
    public synchronized int createOrder(Order order) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmtOrder = null;
        PreparedStatement pstmtItem = null;
        ResultSet rs = null;
        int orderId = 0;
        
        try {
            conn.setAutoCommit(false);
            
            // Insert order
            pstmtOrder = conn.prepareStatement(INSERT_ORDER, Statement.RETURN_GENERATED_KEYS);
            pstmtOrder.setInt(1, order.getUserId());
            pstmtOrder.setDouble(2, order.getTotalAmount());
            pstmtOrder.setString(3, order.getStatus());
            pstmtOrder.setString(4, order.getPaymentStatus());
            pstmtOrder.setString(5, order.getPaymentMethod());
            pstmtOrder.executeUpdate();
            
            rs = pstmtOrder.getGeneratedKeys();
            if (rs.next()) {
                orderId = rs.getInt(1);
            } else {
                throw new DatabaseException("Failed to create order: Unable to retrieve order ID");
            }
            
            // Insert order items
            pstmtItem = conn.prepareStatement(INSERT_ORDER_ITEM);
            for (OrderItem item : order.getOrderItems()) {
                pstmtItem.setInt(1, orderId);
                pstmtItem.setInt(2, item.getItemId());
                pstmtItem.setString(3, item.getItemName());
                pstmtItem.setInt(4, item.getQuantity());
                pstmtItem.setDouble(5, item.getUnitPrice());
                pstmtItem.setDouble(6, item.getTotalPrice());
                pstmtItem.executeUpdate();
            }
            
            conn.commit();
            return orderId;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Rollback failed: " + rollbackEx.getMessage());
            }
            throw new DatabaseException("Error creating order: " + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting autocommit: " + e.getMessage());
            }
            DatabaseConnection.closeResources(pstmtOrder, rs);
            DatabaseConnection.closeStatement(pstmtItem);
        }
    }
    
    /**
     * Retrieves an order by order ID with all its items.
     * @param orderId The order ID
     * @return Order object if found, null otherwise
     * @throws DatabaseException if query fails
     */
    public Order getOrderById(int orderId) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = conn.prepareStatement(SELECT_BY_ID);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                order.setOrderItems(getOrderItems(orderId));
                return order;
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving order: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves all orders for a specific user.
     * @param userId The user ID
     * @return List of Order objects
     * @throws DatabaseException if query fails
     */
    public List<Order> getOrdersByUserId(int userId) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Order> orders = new ArrayList<>();
        
        try {
            pstmt = conn.prepareStatement(SELECT_BY_USER);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                order.setOrderItems(getOrderItems(order.getOrderId()));
                orders.add(order);
            }
            return orders;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving user orders: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves all orders.
     * @return List of Order objects
     * @throws DatabaseException if query fails
     */
    public List<Order> getAllOrders() throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Order> orders = new ArrayList<>();
        
        try {
            pstmt = conn.prepareStatement(SELECT_ALL);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                order.setOrderItems(getOrderItems(order.getOrderId()));
                orders.add(order);
            }
            return orders;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving orders: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves order items for a specific order.
     * @param orderId The order ID
     * @return List of OrderItem objects
     * @throws DatabaseException if query fails
     */
    public List<OrderItem> getOrderItems(int orderId) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<OrderItem> items = new ArrayList<>();
        
        try {
            pstmt = conn.prepareStatement(SELECT_ORDER_ITEMS);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToOrderItem(rs));
            }
            return items;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving order items: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Updates the status of an order.
     * @param orderId The order ID
     * @param status The new status
     * @throws DatabaseException if update fails
     */
    public synchronized void updateOrderStatus(int orderId, String status) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        
        try {
            pstmt = conn.prepareStatement(UPDATE_ORDER_STATUS);
            pstmt.setString(1, status);
            pstmt.setInt(2, orderId);
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating order status: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeStatement(pstmt);
        }
    }
    
    /**
     * Updates payment status of an order.
     * @param orderId The order ID
     * @param paymentStatus The payment status
     * @param paymentMethod The payment method
     * @throws DatabaseException if update fails
     */
    public synchronized void updatePaymentStatus(int orderId, String paymentStatus, String paymentMethod) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        
        try {
            pstmt = conn.prepareStatement(UPDATE_PAYMENT_STATUS);
            pstmt.setString(1, paymentStatus);
            pstmt.setString(2, paymentMethod);
            pstmt.setInt(3, orderId);
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating payment status: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeStatement(pstmt);
        }
    }
    
    /**
     * Cancels (deletes) an order.
     * @param orderId The order ID
     * @throws DatabaseException if deletion fails
     */
    public synchronized void cancelOrder(int orderId) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmtItems = null;
        PreparedStatement pstmtOrder = null;
        
        try {
            conn.setAutoCommit(false);
            
            // Delete order items first
            pstmtItems = conn.prepareStatement(DELETE_ORDER_ITEMS);
            pstmtItems.setInt(1, orderId);
            pstmtItems.executeUpdate();
            
            // Delete order
            pstmtOrder = conn.prepareStatement(DELETE_ORDER);
            pstmtOrder.setInt(1, orderId);
            pstmtOrder.executeUpdate();
            
            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Rollback failed: " + rollbackEx.getMessage());
            }
            throw new DatabaseException("Error canceling order: " + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting autocommit: " + e.getMessage());
            }
            DatabaseConnection.closeStatement(pstmtItems);
            DatabaseConnection.closeStatement(pstmtOrder);
        }
    }
    
    /**
     * Maps a ResultSet row to an Order object.
     * @param rs ResultSet containing order data
     * @return Order object
     * @throws SQLException if mapping fails
     */
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setStatus(rs.getString("status"));
        order.setOrderDate(rs.getTimestamp("order_date"));
        order.setDeliveryDate(rs.getTimestamp("delivery_date"));
        order.setPaymentStatus(rs.getString("payment_status"));
        order.setPaymentMethod(rs.getString("payment_method"));
        return order;
    }
    
    /**
     * Maps a ResultSet row to an OrderItem object.
     * @param rs ResultSet containing order item data
     * @return OrderItem object
     * @throws SQLException if mapping fails
     */
    private OrderItem mapResultSetToOrderItem(ResultSet rs) throws SQLException {
        return new OrderItem(
            rs.getInt("order_item_id"),
            rs.getInt("order_id"),
            rs.getInt("item_id"),
            rs.getString("item_name"),
            rs.getInt("quantity"),
            rs.getDouble("unit_price"),
            rs.getDouble("total_price")
        );
    }
}
