package com.canteen.dao;

import com.canteen.models.FoodItem;
import com.canteen.exceptions.DatabaseException;
import com.canteen.utils.DatabaseConnection;
import java.sql.*;
import java.util.*;

/**
 * Data Access Object (DAO) class for FoodItem entity.
 * Handles all database operations related to food items.
 */
public class FoodItemDAO {
    private static final String INSERT_QUERY = 
        "INSERT INTO food_items (item_name, price, category, description, stock_quantity, is_available, reorder_level) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SELECT_BY_ID = 
        "SELECT * FROM food_items WHERE item_id = ?";
    private static final String SELECT_ALL = 
        "SELECT * FROM food_items";
    private static final String SELECT_BY_CATEGORY = 
        "SELECT * FROM food_items WHERE category = ? AND is_available = TRUE";
    private static final String SELECT_AVAILABLE = 
        "SELECT * FROM food_items WHERE is_available = TRUE";
    private static final String SELECT_LOW_STOCK = 
        "SELECT * FROM food_items WHERE stock_quantity <= reorder_level AND is_available = TRUE";
    private static final String UPDATE_QUERY = 
        "UPDATE food_items SET item_name = ?, price = ?, description = ?, is_available = ?, reorder_level = ? WHERE item_id = ?";
    private static final String UPDATE_STOCK = 
        "UPDATE food_items SET stock_quantity = ? WHERE item_id = ?";
    private static final String DELETE_QUERY = 
        "DELETE FROM food_items WHERE item_id = ?";
    
    private DatabaseConnection dbConnection;
    
    public FoodItemDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Adds a new food item to the menu.
     * @param item FoodItem object to add
     * @return auto-generated item ID
     * @throws DatabaseException if insertion fails
     */
    public synchronized int addFoodItem(FoodItem item) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = conn.prepareStatement(INSERT_QUERY, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, item.getItemName());
            pstmt.setDouble(2, item.getPrice());
            pstmt.setString(3, item.getCategory());
            pstmt.setString(4, item.getDescription());
            pstmt.setInt(5, item.getStockQuantity());
            pstmt.setBoolean(6, item.isAvailable());
            pstmt.setInt(7, item.getReorderLevel());
            
            pstmt.executeUpdate();
            rs = pstmt.getGeneratedKeys();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            throw new DatabaseException("Failed to add food item: Unable to retrieve item ID");
        } catch (SQLException e) {
            throw new DatabaseException("Error adding food item: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves a food item by item ID.
     * @param itemId The item ID
     * @return FoodItem object if found, null otherwise
     * @throws DatabaseException if query fails
     */
    public FoodItem getFoodItemById(int itemId) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = conn.prepareStatement(SELECT_BY_ID);
            pstmt.setInt(1, itemId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToFoodItem(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving food item: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves all available food items.
     * @return List of FoodItem objects
     * @throws DatabaseException if query fails
     */
    public List<FoodItem> getAllAvailableFoodItems() throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<FoodItem> items = new ArrayList<>();
        
        try {
            pstmt = conn.prepareStatement(SELECT_AVAILABLE);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToFoodItem(rs));
            }
            return items;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving food items: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves all food items.
     * @return List of FoodItem objects
     * @throws DatabaseException if query fails
     */
    public List<FoodItem> getAllFoodItems() throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<FoodItem> items = new ArrayList<>();
        
        try {
            pstmt = conn.prepareStatement(SELECT_ALL);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToFoodItem(rs));
            }
            return items;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving food items: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves food items by category.
     * @param category The category
     * @return List of FoodItem objects in that category
     * @throws DatabaseException if query fails
     */
    public List<FoodItem> getFoodItemsByCategory(String category) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<FoodItem> items = new ArrayList<>();
        
        try {
            pstmt = conn.prepareStatement(SELECT_BY_CATEGORY);
            pstmt.setString(1, category);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToFoodItem(rs));
            }
            return items;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving food items by category: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Retrieves items with low stock (below reorder level).
     * @return List of FoodItem objects with low stock
     * @throws DatabaseException if query fails
     */
    public List<FoodItem> getLowStockItems() throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<FoodItem> items = new ArrayList<>();
        
        try {
            pstmt = conn.prepareStatement(SELECT_LOW_STOCK);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToFoodItem(rs));
            }
            return items;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving low stock items: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeResources(pstmt, rs);
        }
    }
    
    /**
     * Updates food item information.
     * @param item FoodItem object with updated data
     * @throws DatabaseException if update fails
     */
    public synchronized void updateFoodItem(FoodItem item) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        
        try {
            pstmt = conn.prepareStatement(UPDATE_QUERY);
            pstmt.setString(1, item.getItemName());
            pstmt.setDouble(2, item.getPrice());
            pstmt.setString(3, item.getDescription());
            pstmt.setBoolean(4, item.isAvailable());
            pstmt.setInt(5, item.getReorderLevel());
            pstmt.setInt(6, item.getItemId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating food item: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeStatement(pstmt);
        }
    }
    
    /**
     * Updates the stock quantity of a food item.
     * @param itemId The item ID
     * @param newQuantity The new stock quantity
     * @throws DatabaseException if update fails
     */
    public synchronized void updateStockQuantity(int itemId, int newQuantity) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        
        try {
            pstmt = conn.prepareStatement(UPDATE_STOCK);
            pstmt.setInt(1, newQuantity);
            pstmt.setInt(2, itemId);
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating stock quantity: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeStatement(pstmt);
        }
    }
    
    /**
     * Deletes a food item.
     * @param itemId The item ID
     * @throws DatabaseException if deletion fails
     */
    public synchronized void deleteFoodItem(int itemId) throws DatabaseException {
        Connection conn = dbConnection.getConnection();
        PreparedStatement pstmt = null;
        
        try {
            pstmt = conn.prepareStatement(DELETE_QUERY);
            pstmt.setInt(1, itemId);
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting food item: " + e.getMessage(), e);
        } finally {
            DatabaseConnection.closeStatement(pstmt);
        }
    }
    
    /**
     * Maps a ResultSet row to a FoodItem object.
     * @param rs ResultSet containing food item data
     * @return FoodItem object
     * @throws SQLException if mapping fails
     */
    private FoodItem mapResultSetToFoodItem(ResultSet rs) throws SQLException {
        return new FoodItem(
            rs.getInt("item_id"),
            rs.getString("item_name"),
            rs.getDouble("price"),
            rs.getString("category"),
            rs.getString("description"),
            rs.getInt("stock_quantity"),
            rs.getBoolean("is_available"),
            rs.getTimestamp("added_date"),
            rs.getInt("reorder_level")
        );
    }
}
