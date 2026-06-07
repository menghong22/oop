package com.posapp.model;

import java.math.BigDecimal;

public class SaleItem {
    
    private Integer id;
    private Integer saleId;
    private Integer productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String sugarLevel;
    
    public SaleItem() {
        this.quantity = 1;
        this.sugarLevel = "100";
    }
    
    public SaleItem(Product product, int quantity) {
        this(product, quantity, "100");
    }
    
    public SaleItem(Product product, int quantity) {
        this(product, quantity, "100");
    }

    public SaleItem(Product product, int quantity, String sugarLevel) {
        this();
        this.productId = product.getId();
        this.productName = product.getName();
        this.quantity = quantity;
        this.unitPrice = product.getPrice();
        // Calculate the line total
        this.totalPrice = product.getPrice()
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
    
    public SaleItem(Integer id, Integer saleId, Integer productId, 
                    String productName, int quantity, 
                    BigDecimal unitPrice, BigDecimal totalPrice,
                    String sugarLevel) {
        this.id = id;
        this.saleId = saleId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
        this.sugarLevel = sugarLevel != null && !sugarLevel.trim().isEmpty() ? sugarLevel : "100";
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getSaleId() {
        return saleId;
    }
    
    public void setSaleId(Integer saleId) {
        this.saleId = saleId;
    }
    
    public Integer getProductId() {
        return productId;
    }
    
    public void setProductId(Integer productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        if (this.unitPrice != null) {
            this.totalPrice = this.unitPrice
                    .multiply(BigDecimal.valueOf(quantity))
                    .setScale(2, java.math.RoundingMode.HALF_UP);
        }
    }
    
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
    
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    public String getSugarLevel() {
        return sugarLevel != null && !sugarLevel.trim().isEmpty() ? sugarLevel : "100";
    }
    
    public void setSugarLevel(String sugarLevel) {
        this.sugarLevel = sugarLevel != null && !sugarLevel.trim().isEmpty() ? sugarLevel : "100";
    }
    

    public String getDisplayName() {
        if (getSugarLevel().equals("100")) {
            return productName;
        }
        return productName + " (" + getSugarLevel() + "% sugar)";
    }
    
    public void incrementQuantity() {
        this.quantity++;
        this.totalPrice = this.unitPrice
                .multiply(BigDecimal.valueOf(this.quantity))
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
    
    public void decrementQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
            this.totalPrice = this.unitPrice
                    .multiply(BigDecimal.valueOf(this.quantity))
                    .setScale(2, java.math.RoundingMode.HALF_UP);
        }
    }
    
    @Override
    public String toString() {
        return quantity + "× " + getDisplayName() + " @ " + unitPrice + " = " + totalPrice;
    }
}