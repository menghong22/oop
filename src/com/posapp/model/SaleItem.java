package com.posapp.model;

import java.math.BigDecimal;

/**
 * Represents ONE LINE ITEM on a sale/receipt.
 * 
 * WHY THIS EXISTS:
 * A sale is made up of individual line items. For example:
 * 
 * Receipt #1001:
 *   2 × Hot Latte        @ $2.50 = $5.00   ← SaleItem #1
 *   1 × Strawberry Frappe @ $3.50 = $3.50   ← SaleItem #2
 *   ─────────────────────────────────────
 *   Total: $8.50
 * 
 * Each SaleItem stores:
 * - What product was sold (productId, productName)
 * - How many (quantity)
 * - At what price (unitPrice - the price AT THE TIME of sale)
 * - The line total (quantity × unitPrice)
 * 
 * WHY STORE PRODUCT NAME AND PRICE?
 * Even if the product is later renamed or repriced, the receipt
 * still shows exactly what was sold at the time. This is called
 * "denormalization" and is standard practice in POS systems.
 * 
 * DATABASE TABLE: sale_items
 * 
 * @author POS Team
 */
public class SaleItem {
    
    // ===== FIELDS =====
    
    private Integer id;            // SERIAL PRIMARY KEY
    private Integer saleId;        // Which sale does this item belong to?
    private Integer productId;     // Which product was sold?
    private String productName;    // Product name at time of sale (denormalized)
    private int quantity;          // How many units? (always > 0)
    private BigDecimal unitPrice;  // Price per unit at time of sale
    private BigDecimal totalPrice; // quantity × unitPrice
    
    // ===== CONSTRUCTORS =====
    
    /**
     * Default constructor.
     */
    public SaleItem() {
        this.quantity = 1;
    }
    
    /**
     * Creates a sale item from a product and quantity.
     * This is the constructor you'll use when adding items to cart.
     * 
     * @param product The product being sold
     * @param quantity How many units
     */
    public SaleItem(Product product, int quantity) {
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
    
    /**
     * Full constructor for loading from database.
     */
    public SaleItem(Integer id, Integer saleId, Integer productId, 
                    String productName, int quantity, 
                    BigDecimal unitPrice, BigDecimal totalPrice) {
        this.id = id;
        this.saleId = saleId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
    }
    
    // ===== GETTERS & SETTERS =====
    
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
        // Recalculate total when quantity changes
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
    
    // ===== HELPER METHODS =====
    
    /**
     * Increases quantity by 1 and recalculates total.
     * Used when the "+" button is clicked in the cart.
     */
    public void incrementQuantity() {
        this.quantity++;
        this.totalPrice = this.unitPrice
                .multiply(BigDecimal.valueOf(this.quantity))
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
    
    /**
     * Decreases quantity by 1 and recalculates total.
     * Used when the "-" button is clicked in the cart.
     * Won't go below 1 (use removeItem() to delete from cart).
     */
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
        return quantity + "× " + productName + " @ " + unitPrice + " = " + totalPrice;
    }
}