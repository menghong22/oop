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
    private String size;
    private String iceLevel;
    
    public SaleItem() {
        this.quantity = 1;
        this.sugarLevel = "100";
        this.size = "M";
        this.iceLevel = "Normal";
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
        this.sugarLevel = sugarLevel != null && !sugarLevel.trim().isEmpty() ? sugarLevel : "100";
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
            BigDecimal adjustedPrice = getAdjustedUnitPrice();
            this.totalPrice = adjustedPrice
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
    
    public String getSize() {
        return size != null && !size.trim().isEmpty() ? size : "M";
    }
    
    public void setSize(String size) {
        this.size = size != null && !size.trim().isEmpty() ? size : "M";
        // Recalculate total price with new size multiplier
        if (this.unitPrice != null) {
            BigDecimal adjustedPrice = getAdjustedUnitPrice();
            this.totalPrice = adjustedPrice
                    .multiply(BigDecimal.valueOf(this.quantity))
                    .setScale(2, java.math.RoundingMode.HALF_UP);
        }
    }
    
    public String getIceLevel() {
        return iceLevel != null && !iceLevel.trim().isEmpty() ? iceLevel : "Normal";
    }
    
    public void setIceLevel(String iceLevel) {
        this.iceLevel = iceLevel != null && !iceLevel.trim().isEmpty() ? iceLevel : "Normal";
    }
    
    private BigDecimal getSizeMultiplier() {
        return switch(getSize()) {
            case "S" -> new BigDecimal("0.8");
            case "M" -> BigDecimal.ONE;
            case "L" -> new BigDecimal("1.3");
            case "XL" -> new BigDecimal("1.6");
            default -> BigDecimal.ONE;
        };
    }
    
    public BigDecimal getAdjustedUnitPrice() {
        if (unitPrice == null) return BigDecimal.ZERO;
        return unitPrice.multiply(getSizeMultiplier())
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
    

    public String getDisplayName() {
        StringBuilder display = new StringBuilder(productName);
        StringBuilder details = new StringBuilder();
        
        if (!getSugarLevel().equals("100")) {
            details.append(getSugarLevel()).append("% sugar");
        }
        
        if (!getIceLevel().equals("Normal")) {
            if (details.length() > 0) details.append(", ");
            details.append(getIceLevel()).append(" ice");
        }
        
        if (details.length() > 0) {
            display.append(" (").append(details).append(")");
        }
        
        return display.toString();
    }
    
    public void incrementQuantity() {
        this.quantity++;
        BigDecimal adjustedPrice = getAdjustedUnitPrice();
        this.totalPrice = adjustedPrice
                .multiply(BigDecimal.valueOf(this.quantity))
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
    
    public void decrementQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
            BigDecimal adjustedPrice = getAdjustedUnitPrice();
            this.totalPrice = adjustedPrice
                    .multiply(BigDecimal.valueOf(this.quantity))
                    .setScale(2, java.math.RoundingMode.HALF_UP);
        }
    }
    
    @Override
    public String toString() {
        return quantity + "× " + getDisplayName() + " @ " + unitPrice + " = " + totalPrice;
    }
}