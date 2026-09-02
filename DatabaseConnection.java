package com.canteen.utils;

import com.canteen.exceptions.DatabaseException;
import java.sql.*;

/**
 * Database utility class for managing JDBC connections.
 * Uses connection pooling with synchronized access for thread safety.
 */
public class DatabaseConnection {
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/canteen_system";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root";
    
    private static DatabaseConnection instance;
    private Connection connection;
    
    /**
     * Private constructor for Singleton pattern.
     */
    private DatabaseConnection() {
    }
    
    /**
     * Gets the singleton instance of DatabaseConnection.
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    /**
     * Establishes a database connection.
     * @return Connection object
     * @throws DatabaseException if connection fails
     */
    public synchronized Connection getConnection() throws DatabaseException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName(DB_DRIVER);
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("Database connection established successfully.");
            }
            return connection;
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("Database driver not found: " + e.getMessage(), e);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to establish database connection: " + e.getMessage(), e);
        }
    }
    
    /**
     * Closes the database connection.
     * @throws DatabaseException if closing fails
     */
    public synchronized void closeConnection() throws DatabaseException {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed successfully.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to close database connection: " + e.getMessage(), e);
        }
    }
    
    /**
     * Closes a ResultSet safely.
     * @param rs ResultSet to close
     */
    public static void closeResultSet(ResultSet rs) {
        try {
            if (rs != null && !rs.isClosed()) {
                rs.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing ResultSet: " + e.getMessage());
        }
    }
    
    /**
     * Closes a Statement safely.
     * @param stmt Statement to close
     */
    public static void closeStatement(Statement stmt) {
        try {
            if (stmt != null && !stmt.isClosed()) {
                stmt.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing Statement: " + e.getMessage());
        }
    }
    
    /**
     * Closes both Statement and ResultSet.
     * @param stmt Statement to close
     * @param rs ResultSet to close
     */
    public static void closeResources(Statement stmt, ResultSet rs) {
        closeResultSet(rs);
        closeStatement(stmt);
    }
    
    /**
     * Checks if the database connection is active.
     * @return true if connection is active, false otherwise
     */
    public synchronized boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Tests the database connection.
     * @return true if test is successful, false otherwise
     */
    public synchronized boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (DatabaseException | SQLException e) {
            System.err.println("Connection test failed: " + e.getMessage());
            return false;
        }
    }
}
