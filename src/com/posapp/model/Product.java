package com.posapp.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Represents a product (drink/food item) on the café menu.
 * 
 * WHY THIS EXISTS:
 * Every item sold in the café is a Product. The POS system needs to:
 * - Display products on the menu
 * - Track how many are in stock
 * - Calculate prices during sales
 * - Alert when stock is running low
 * 
 * MONEY FIELDS (price, cost) use BigDecimal, NOT double!
 * Using double for money causes rounding errors.
 * Example: double price = 0.10 + 0.20; // 0.30000000000000004 (WRONG!)
 *          BigDecimal price = new BigDecimal("0.10").add(new BigDecimal("0.20")); // 0.30 (CORRECT!)
 * 
 * DATABASE TABLE: products
 * 
 * @author POS Team
 */
public class Product {
    
    // ===== FIELDS =====
    
    private Integer id;              // SERIAL PRIMARY KEY
    private String name;             // "Hot Latte", "Strawberry Frappe"
    private String barcode;          // Optional barcode for scanner
    private String imagePath;        // Local file path or URL for the product picture
    private BigDecimal price;        // Selling price (MUST be BigDecimal!)
    private BigDecimal cost;         // Cost price for profit calculation
    private int stock;               // Current quantity in inventory
    private int minStock;            // Low stock alert threshold (default: 5)
    private Integer categoryId;      // Foreign key to categories table
    private boolean isActive;        // Soft delete (false = hidden from menu)
    private int version;             // Optimistic locking version number
    private Timestamp createdAt;     // When this product was added
    private Timestamp updatedAt;     // Last modified time
    
    // ===== CONSTRUCTORS =====
    
    /**
     * Default constructor.
     */
    public Product() {
        this.isActive = true;
        this.stock = 0;
        this.minStock = 5;
        this.version = 0;
    }
    
    /**
     * Quick constructor for creating a product with essential fields.
     */
    public Product(String name, BigDecimal price, int stock, Integer categoryId) {
        this();
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.categoryId = categoryId;
    }
    
    /**
     * Full constructor for loading from database.
     */
    public Product(Integer id, String name, String barcode, String imagePath, BigDecimal price, 
                   BigDecimal cost, int stock, int minStock, Integer categoryId,
                   boolean isActive, int version, Timestamp createdAt, Timestamp updatedAt) {
        this.id = id;
        this.name = name;
        this.barcode = barcode;
        this.imagePath = imagePath;
        this.price = price;
        this.cost = cost;
        this.stock = stock;
        this.minStock = minStock;
        this.categoryId = categoryId;
        this.isActive = isActive;
        this.version = version;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    // ===== GETTERS & SETTERS =====
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getBarcode() {
        return barcode;
    }
    
    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }
    
    public String getImagePath() {
        return imagePath;
    }
    
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public BigDecimal getCost() {
        return cost;
    }
    
    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }
    
    public int getStock() {
        return stock;
    }
    
    public void setStock(int stock) {
        this.stock = stock;
    }
    
    public int getMinStock() {
        return minStock;
    }
    
    public void setMinStock(int minStock) {
        this.minStock = minStock;
    }
    
    public Integer getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public int getVersion() {
        return version;
    }
    
    public void setVersion(int version) {
        this.version = version;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    public Timestamp getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // ===== HELPER METHODS =====
    
    /**
     * Checks if stock is below the minimum threshold.
     * Used to show "Low Stock!" alerts in the inventory panel.
     * 
     * @return true if stock is low and needs reordering
     */
    public boolean isLowStock() {
        return stock <= minStock;
    }
    
    /**
     * Checks if the product is completely out of stock.
     * Used to disable the "Add to Cart" button.
     * 
     * @return true if no items remaining
     */
    public boolean isOutOfStock() {
        return stock <= 0;
    }
    
    /**
     * Reduces stock by a given quantity.
     * Called AFTER a sale is completed.
     * The database trigger also does this, but we update the object
     * so the UI reflects the change immediately.
     * 
     * @param quantity Number of items sold
     * @throws IllegalArgumentException if not enough stock
     */
    public void reduceStock(int quantity) {
        if (quantity > this.stock) {
            throw new IllegalArgumentException(
                "Not enough stock for " + name + 
                ". Available: " + stock + ", Requested: " + quantity);
        }
        this.stock -= quantity;
    }
    
    /**
     * Increases stock (restocking).
     * 
     * @param quantity Number of items added to inventory
     */
    public void increaseStock(int quantity) {
        this.stock += quantity;
    }
    
    /**
     * Calculates the profit margin percentage.
     * Formula: ((price - cost) / price) × 100
     * 
     * @return Profit margin as percentage, or 0 if price/cost is missing
     */
    public BigDecimal getProfitMargin() {
        if (price == null || cost == null || 
            price.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return price.subtract(cost)
                    .divide(price, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(1, java.math.RoundingMode.HALF_UP);
    }
    
    /**
     * toString() for debugging.
     */
    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", isActive=" + isActive +
                '}';
    }
}