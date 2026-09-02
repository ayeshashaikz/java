package com.canteen.models;

import java.io.Serializable;
import java.util.Date;

/**
 * FoodItem model class representing a food item in the canteen menu.
 */
public class FoodItem implements Serializable, Comparable<FoodItem> {
    private static final long serialVersionUID = 1L;
    
    private int itemId;
    private String itemName;
    private double price;
    private String category; // BREAKFAST, LUNCH, DINNER, BEVERAGE, SNACKS
    private String description;
    private int stockQuantity;
    private boolean isAvailable;
    private Date addedDate;
    private int reorderLevel;
    
    // Constructors
    public FoodItem() {
    }
    
    public FoodItem(String itemName, double price, String category, String description, int stockQuantity) {
        this.itemName = itemName;
        this.price = price;
        this.category = category;
        this.description = description;
        this.stockQuantity = stockQuantity;
        this.isAvailable = stockQuantity > 0;
        this.addedDate = new Date();
        this.reorderLevel = 10;
    }
    
    public FoodItem(int itemId, String itemName, double price, String category, 
                    String description, int stockQuantity, boolean isAvailable, Date addedDate, int reorderLevel) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.price = price;
        this.category = category;
        this.description = description;
        this.stockQuantity = stockQuantity;
        this.isAvailable = isAvailable;
        this.addedDate = addedDate;
        this.reorderLevel = reorderLevel;
    }
    
    // Getters and Setters
    public int getItemId() {
        return itemId;
    }
    
    public void setItemId(int itemId) {
        this.itemId = itemId;
    }
    
    public String getItemName() {
        return itemName;
    }
    
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getStockQuantity() {
        return stockQuantity;
    }
    
    public synchronized void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
        this.isAvailable = stockQuantity > 0;
    }
    
    public boolean isAvailable() {
        return isAvailable && stockQuantity > 0;
    }
    
    public void setAvailable(boolean available) {
        isAvailable = available;
    }
    
    public Date getAddedDate() {
        return addedDate;
    }
    
    public void setAddedDate(Date addedDate) {
        this.addedDate = addedDate;
    }
    
    public int getReorderLevel() {
        return reorderLevel;
    }
    
    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }
    
    /**
     * Reduces stock quantity in a thread-safe manner.
     * @param quantity The quantity to reduce
     * @return true if reduction was successful, false if insufficient stock
     */
    public synchronized boolean reduceStock(int quantity) {
        if (stockQuantity >= quantity) {
            stockQuantity -= quantity;
            if (stockQuantity == 0) {
                isAvailable = false;
            }
            return true;
        }
        return false;
    }
    
    /**
     * Increases stock quantity in a thread-safe manner.
     * @param quantity The quantity to add
     */
    public synchronized void increaseStock(int quantity) {
        stockQuantity += quantity;
        isAvailable = true;
    }
    
    @Override
    public String toString() {
        return "FoodItem{" +
                "itemId=" + itemId +
                ", itemName='" + itemName + '\'' +
                ", price=" + price +
                ", category='" + category + '\'' +
                ", stockQuantity=" + stockQuantity +
                ", isAvailable=" + isAvailable +
                '}';
    }
    
    @Override
    public int compareTo(FoodItem other) {
        return this.itemName.compareTo(other.itemName);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        FoodItem foodItem = (FoodItem) obj;
        return itemId == foodItem.itemId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(itemId);
    }
}
