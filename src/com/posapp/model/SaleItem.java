package com.posapp.model;

import java.math.BigDecimal;
/**
 * Represents one line item in a sale.
 * Like a single line on a grocery receipt.
 * 
 * IMPORTANT: productName and unitPrice are STORED here
 * (not looked up from products table) so receipts are
 * historically accurate even if products change later.
 * 
 * Database: sale_items table
 * Created by: SalesController during checkout
 * Used by: Sale (parent), ReceiptDialog (display)
 */
public class SaleItem {
    
    private int id;
    private int saleId;             // Which sale this belongs to
    private int productId;          // Which product was sold
    private String productName;     // Product name AT TIME OF SALE
    private int quantity;           // How many units
    private BigDecimal unitPrice;   // Price per unit AT TIME OF SALE and it can be different from the current product price
    private BigDecimal totalPrice;  // quantity × unitPrice

    public SaleItem() {
    }

    public SaleItem(int productId, String productName, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
    //setters and getters for all fields
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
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
    /**
     * Sets unitPrice AND auto-updates totalPrice.
     * This prevents bugs where someone forgets to update the total.
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        if (unitPrice != null) {
            this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    //helpful toString for debugging and display purposes
    @Override
    public String toString() {
        return quantity + "x " + productName + " @ $" + unitPrice + " = $" + totalPrice;
    }
}