package com.canteen.services;

import com.canteen.models.FoodItem;
import com.canteen.dao.FoodItemDAO;
import com.canteen.exceptions.DatabaseException;
import com.canteen.exceptions.InsufficientStockException;
import java.util.*;

/**
 * Service class for food item management.
 * Handles menu operations, inventory management, and stock tracking.
 */
public class FoodService {
    private FoodItemDAO foodItemDAO;
    private static volatile FoodService instance;
    
    private FoodService() {
        this.foodItemDAO = new FoodItemDAO();
    }
    
    /**
     * Gets singleton instance of FoodService.
     */
    public static FoodService getInstance() {
        if (instance == null) {
            synchronized (FoodService.class) {
                if (instance == null) {
                    instance = new FoodService();
                }
            }
        }
        return instance;
    }
    
    /**
     * Adds a new food item to the menu (admin function).
     * @param foodItem The food item to add
     * @return Item ID if successful
     * @throws DatabaseException if operation fails
     */
    public int addFoodItem(FoodItem foodItem) throws DatabaseException {
        validateFoodItem(foodItem);
        return foodItemDAO.addFoodItem(foodItem);
    }
    
    /**
     * Gets a food item by ID.
     * @param itemId The item ID
     * @return FoodItem object if found
     * @throws DatabaseException if query fails
     */
    public FoodItem getFoodItemById(int itemId) throws DatabaseException {
        return foodItemDAO.getFoodItemById(itemId);
    }
    
    /**
     * Gets all available food items.
     * @return List of available FoodItem objects
     * @throws DatabaseException if query fails
     */
    public List<FoodItem> getAllAvailableFoodItems() throws DatabaseException {
        return foodItemDAO.getAllAvailableFoodItems();
    }
    
    /**
     * Gets all food items (including unavailable ones).
     * @return List of all FoodItem objects
     * @throws DatabaseException if query fails
     */
    public List<FoodItem> getAllFoodItems() throws DatabaseException {
        return foodItemDAO.getAllFoodItems();
    }
    
    /**
     * Gets food items by category.
     * @param category The category
     * @return List of FoodItem objects in that category
     * @throws DatabaseException if query fails
     */
    public List<FoodItem> getFoodItemsByCategory(String category) throws DatabaseException {
        return foodItemDAO.getFoodItemsByCategory(category);
    }
    
    /**
     * Gets items with low stock.
     * @return List of FoodItem objects with low stock
     * @throws DatabaseException if query fails
     */
    public List<FoodItem> getLowStockItems() throws DatabaseException {
        return foodItemDAO.getLowStockItems();
    }
    
    /**
     * Updates food item information (admin function).
     * @param foodItem The food item with updated data
     * @throws DatabaseException if update fails
     */
    public void updateFoodItem(FoodItem foodItem) throws DatabaseException {
        if (foodItem.getItemId() <= 0) {
            throw new DatabaseException("Invalid item ID");
        }
        validateFoodItem(foodItem);
        foodItemDAO.updateFoodItem(foodItem);
    }
    
    /**
     * Reduces stock when an order is placed.
     * Synchronized to prevent race conditions.
     * @param itemId The item ID
     * @param quantity The quantity to reduce
     * @throws InsufficientStockException if stock is insufficient
     * @throws DatabaseException if operation fails
     */
    public synchronized void reduceStock(int itemId, int quantity) throws InsufficientStockException, DatabaseException {
        FoodItem item = getFoodItemById(itemId);
        if (item == null) {
            throw new DatabaseException("Food item not found");
        }
        
        if (!item.reduceStock(quantity)) {
            throw new InsufficientStockException(
                "Insufficient stock for item: " + item.getItemName(),
                quantity,
                item.getStockQuantity()
            );
        }
        
        foodItemDAO.updateStockQuantity(itemId, item.getStockQuantity());
    }
    
    /**
     * Increases stock (restocking or order cancellation).
     * Synchronized to prevent race conditions.
     * @param itemId The item ID
     * @param quantity The quantity to add
     * @throws DatabaseException if operation fails
     */
    public synchronized void increaseStock(int itemId, int quantity) throws DatabaseException {
        FoodItem item = getFoodItemById(itemId);
        if (item == null) {
            throw new DatabaseException("Food item not found");
        }
        
        item.increaseStock(quantity);
        foodItemDAO.updateStockQuantity(itemId, item.getStockQuantity());
    }
    
    /**
     * Checks if an item is in stock.
     * @param itemId The item ID
     * @param quantity The quantity needed
     * @return true if stock is available, false otherwise
     * @throws DatabaseException if query fails
     */
    public boolean isInStock(int itemId, int quantity) throws DatabaseException {
        FoodItem item = getFoodItemById(itemId);
        return item != null && item.getStockQuantity() >= quantity;
    }
    
    /**
     * Deletes a food item (admin function).
     * @param itemId The item ID
     * @throws DatabaseException if deletion fails
     */
    public void deleteFoodItem(int itemId) throws DatabaseException {
        foodItemDAO.deleteFoodItem(itemId);
    }
    
    /**
     * Restocks a food item.
     * @param itemId The item ID
     * @param quantity The quantity to restock
     * @throws DatabaseException if operation fails
     */
    public synchronized void restockItem(int itemId, int quantity) throws DatabaseException {
        increaseStock(itemId, quantity);
    }
    
    /**
     * Gets the menu organized by categories.
     * @return Map of category to list of food items
     * @throws DatabaseException if query fails
     */
    public Map<String, List<FoodItem>> getMenuByCategory() throws DatabaseException {
        Map<String, List<FoodItem>> menu = new HashMap<>();
        List<FoodItem> allItems = getAllAvailableFoodItems();
        
        for (FoodItem item : allItems) {
            menu.computeIfAbsent(item.getCategory(), k -> new ArrayList<>()).add(item);
        }
        
        return menu;
    }
    
    /**
     * Validates food item data.
     * @param foodItem The food item to validate
     * @throws DatabaseException if validation fails
     */
    private void validateFoodItem(FoodItem foodItem) throws DatabaseException {
        if (foodItem.getItemName() == null || foodItem.getItemName().trim().isEmpty()) {
            throw new DatabaseException("Item name cannot be empty");
        }
        
        if (foodItem.getPrice() < 0) {
            throw new DatabaseException("Price cannot be negative");
        }
        
        if (foodItem.getStockQuantity() < 0) {
            throw new DatabaseException("Stock quantity cannot be negative");
        }
        
        if (foodItem.getCategory() == null || foodItem.getCategory().trim().isEmpty()) {
            throw new DatabaseException("Category cannot be empty");
        }
    }
}
