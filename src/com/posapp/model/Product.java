package com.posapp.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Product {
    
    private Integer id;
    private String name;
    private String barcode;
    private String imagePath;
    private BigDecimal price;
    private BigDecimal cost;
    private int stock;
    private int minStock;
    private Integer categoryId;
    private boolean isActive;
    private int version;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    public Product() {
        this.isActive = true;
        this.stock = 0;
        this.minStock = 5;
        this.version = 0;
    }
    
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
    
    public boolean isLowStock() {
        return stock <= minStock;
    }
    
    public boolean isOutOfStock() {
        return stock <= 0;
    }
    
    public void reduceStock(int quantity) {
        if (quantity > this.stock) {
            throw new IllegalArgumentException(
                "Not enough stock for " + name + 
                ". Available: " + stock + ", Requested: " + quantity);
        }
        this.stock -= quantity;
    }
    
    public void increaseStock(int quantity) {
        this.stock += quantity;
    }
    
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