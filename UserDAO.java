package com.canteen.dao;

import com.canteen.models.User;
import com.canteen.exceptions.DatabaseException;
import com.canteen.utils.DatabaseConnection;
import java.sql.*;
import java.util.*;

/**
 * Data Access Object (DAO) class for User entity.
 * Handles all database operations related to users.
 */
public class UserDAO {
    private static final String INSERT_QUERY = 
        "INSERT INTO users (username, password, email, phone_number, role, wallet_balance) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT_BY_ID = 
        "SELECT * FROM users WHERE user_id = ?";
    private static final String SELECT_BY_USERNAME = 
        "SELECT * FROM users WHERE username = ?";
    private static final String SELECT_ALL = 
        "SELECT * FROM users WHERE is_active = TRUE";
    private static final String UPDATE_QUERY = 
        "UPDATE users SET email = ?, phone_number = ?, wallet_balance = ?, is_active = ? WHERE user_id = ?";
    private static final String DELETE_QUERY = 
        "UPDATE users SET is_active = FALSE WHERE user_id = ?";
    private static final String UPDATE_WALLET = 
        "UPDATE users SET wallet_balance = ? WHERE user_id = ?";
    
    private DatabaseConnection dbConnection;
    
    public UserDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Registers a new user in the system.
     * @param user User object to register
     * @return auto-generated user ID
     * @throws DatabaseException if registration fails
     */
    public synchronized int registerUser(User user) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = conn.prepareStatement(INSERT_QUERY, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getPhoneNumber());
            pstmt.setString(5, user.getRole());
            pstmt.setDouble(6, user.getWalletBalance());
            
            pstmt.executeUpdate();
            rs = pstmt.getGeneratedKeys();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            throw new DatabaseException("Failed to register user: Unable to retrieve user ID");
        } catch (SQLException e) {
            throw new DatabaseException("Error registering user: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves a user by user ID.
     * @param userId The user ID
     * @return User object if found, null otherwise
     * @throws DatabaseException if query fails
     */
    public User getUserById(int userId) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = conn.prepareStatement(SELECT_BY_ID);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving user: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves a user by username.
     * @param username The username
     * @return User object if found, null otherwise
     * @throws DatabaseException if query fails
     */
    public User getUserByUsername(String username) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = conn.prepareStatement(SELECT_BY_USERNAME);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving user: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves all active users.
     * @return List of User objects
     * @throws DatabaseException if query fails
     */
    public List<User> getAllUsers() throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<User> users = new ArrayList<>();
        
        try {
            pstmt = conn.prepareStatement(SELECT_ALL);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            return users;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving users: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Updates user information.
     * @param user User object with updated data
     * @throws DatabaseException if update fails
     */
    public synchronized void updateUser(User user) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        
        try {
            pstmt = conn.prepareStatement(UPDATE_QUERY);
            pstmt.setString(1, user.getEmail());
            pstmt.setString(2, user.getPhoneNumber());
            pstmt.setDouble(3, user.getWalletBalance());
            pstmt.setBoolean(4, user.isActive());
            pstmt.setInt(5, user.getUserId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating user: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeStatement(pstmt);
        }
    }
    
    /**
     * Updates user's wallet balance.
     * @param userId The user ID
     * @param newBalance The new wallet balance
     * @throws DatabaseException if update fails
     */
    public synchronized void updateWalletBalance(int userId, double newBalance) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        
        try {
            pstmt = conn.prepareStatement(UPDATE_WALLET);
            pstmt.setDouble(1, newBalance);
            pstmt.setInt(2, userId);
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating wallet balance: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeStatement(pstmt);
        }
    }
    
    /**
     * Deletes a user (soft delete - marks as inactive).
     * @param userId The user ID
     * @throws DatabaseException if deletion fails
     */
    public synchronized void deleteUser(int userId) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        
        try {
            pstmt = conn.prepareStatement(DELETE_QUERY);
            pstmt.setInt(1, userId);
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting user: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeStatement(pstmt);
        }
    }
    
    /**
     * Maps a ResultSet row to a User object.
     * @param rs ResultSet containing user data
     * @return User object
     * @throws SQLException if mapping fails
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("user_id"),
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("email"),
            rs.getString("phone_number"),
            rs.getString("role"),
            rs.getDouble("wallet_balance"),
            rs.getTimestamp("created_date"),
            rs.getBoolean("is_active")
        );
    }
}
