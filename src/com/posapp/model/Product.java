package com.posapp.model;

import com.posapp.util.CurrencyUtil;
import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Represents one product in the inventory.
 * Maps directly to the 'products' table in the database.
 * 
 * IMPORTANT: price and cost use BigDecimal - NEVER double for money!
 */
public class Product {

    // ===== FIELDS =====
    private int id;
    private String name;
    private String barcode;
    private BigDecimal price;       // Selling price (customer pays this)
    private BigDecimal cost;        // Cost price (store paid this to supplier)
    private int stock;              // Current quantity in inventory
    private int minStock;           // Alert when stock drops below this
    private int categoryId;         // Links to categories table
    private boolean isActive;       // false = discontinued, hidden
    private int version;            // Prevents edit conflicts
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // ===== CONSTRUCTORS =====
    
    /** Empty constructor */
    public Product() {
    }

    /** Constructor for creating a new product with essential info */
    public Product(String name, String barcode, BigDecimal price, int stock, int categoryId) {
        this.name = name;
        this.barcode = barcode;
        this.price = price;
        this.stock = stock;
        this.categoryId = categoryId;
        this.isActive = true;
        this.minStock = 5;
        this.cost = BigDecimal.ZERO;
        this.version = 0;
    }

    // ===== GETTERS & SETTERS =====
    
    public int getId() {
        return id;
    }

    public void setId(int id) {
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

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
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
    
    /** Returns true if stock is at or below the reorder threshold */
    public boolean isLowStock() {
        return stock <= minStock;
    }

    /** Returns the profit per unit (price - cost) */
    public BigDecimal getProfitMargin() {
        if (cost == null || cost.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return price.subtract(cost);
    }

    @Override
    public String toString() {
        return name + " - " + CurrencyUtil.format(price) + " (" + stock + " in stock)";
    }

    public String getImagePath() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getImagePath'");
    }

    public void setImagePath(String string) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setImagePath'");
    }
}