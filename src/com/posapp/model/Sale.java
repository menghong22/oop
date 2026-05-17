package com.posapp.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a COMPLETE SALE TRANSACTION.
 * 
 * WHY THIS EXISTS:
 * This is the heart of the POS system. Every time a customer buys something,
 * we create a Sale object that captures:
 * - WHO processed the sale (user/cashier)
 * - WHAT was bought (list of SaleItems)
 * - HOW MUCH was paid (subtotal, tax, total)
 * - HOW they paid (cash, card, mobile)
 * - WHEN it happened (timestamp)
 * 
 * A Sale is the "parent" of SaleItems. Think of it like:
 * Sale = the entire receipt
 * SaleItems = each line on the receipt
 * 
 * DATABASE TABLES: sales + sale_items (one-to-many relationship)
 * 
 * @author POS Team
 */
public class Sale {
    
    // ===== FIELDS =====
    
    private Integer id;                // SERIAL PRIMARY KEY
    private String invoiceNumber;      // Human-readable: "INV-1001", "INV-1002"...
    private Integer userId;            // Who processed this sale?
    private String cashierName;        // Denormalized for display convenience
    private BigDecimal subtotal;       // Sum of all items BEFORE tax
    private BigDecimal tax;            // Tax amount
    private BigDecimal discount;       // Any discount applied
    private BigDecimal total;          // Final amount to pay
    private String paymentMethod;      // "cash", "card", "mobile"
    private String paymentReference;   // Card last 4 digits or mobile ref
    private BigDecimal amountPaid;     // How much the customer gave
    private BigDecimal change;         // Amount to return to customer
    private Timestamp saleTime;        // When the sale happened
    private String status;             // "completed", "refunded", "void"
    
    // The list of items in this sale (not stored in sales table, but in sale_items)
    private List<SaleItem> items;
    
    // ===== CONSTRUCTORS =====
    
    /**
     * Default constructor.
     * Initializes an empty items list.
     */
    public Sale() {
        this.items = new ArrayList<>();
        this.status = "completed";
        this.subtotal = BigDecimal.ZERO;
        this.tax = BigDecimal.ZERO;
        this.discount = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
        this.amountPaid = BigDecimal.ZERO;
        this.change = BigDecimal.ZERO;
    }
    
    /**
     * Creates a new sale with items and user.
     * 
     * @param userId Who is processing this sale
     * @param cashierName Display name of the cashier
     * @param items The products being purchased
     */
    public Sale(Integer userId, String cashierName, List<SaleItem> items) {
        this();
        this.userId = userId;
        this.cashierName = cashierName;
        this.items = items != null ? items : new ArrayList<>();
        calculateTotals();
    }
    
    // ===== GETTERS & SETTERS =====
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getInvoiceNumber() {
        return invoiceNumber;
    }
    
    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }
    
    public Integer getUserId() {
        return userId;
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public String getCashierName() {
        return cashierName;
    }
    
    public void setCashierName(String cashierName) {
        this.cashierName = cashierName;
    }
    
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    
    public BigDecimal getTax() {
        return tax;
    }
    
    public void setTax(BigDecimal tax) {
        this.tax = tax;
    }
    
    public BigDecimal getDiscount() {
        return discount;
    }
    
    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }
    
    public BigDecimal getTotal() {
        return total;
    }
    
    public void setTotal(BigDecimal total) {
        this.total = total;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public String getPaymentReference() {
        return paymentReference;
    }
    
    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }
    
    public BigDecimal getAmountPaid() {
        return amountPaid;
    }
    
    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
        // Auto-calculate change when amount paid is set
        if (this.total != null) {
            this.change = amountPaid.subtract(this.total)
                    .max(BigDecimal.ZERO)
                    .setScale(2, java.math.RoundingMode.HALF_UP);
        }
    }
    
    public BigDecimal getChange() {
        return change;
    }
    
    public void setChange(BigDecimal change) {
        this.change = change;
    }
    
    public Timestamp getSaleTime() {
        return saleTime;
    }
    
    public void setSaleTime(Timestamp saleTime) {
        this.saleTime = saleTime;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public List<SaleItem> getItems() {
        return items;
    }
    
    public void setItems(List<SaleItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        calculateTotals();
    }
    
    // ===== HELPER METHODS =====
    
    /**
     * Adds an item to the sale and recalculates totals.
     * 
     * @param item The SaleItem to add
     */
    public void addItem(SaleItem item) {
        this.items.add(item);
        calculateTotals();
    }
    
    /**
     * Removes an item from the sale and recalculates totals.
     * 
     * @param index The index of the item to remove
     */
    public void removeItem(int index) {
        if (index >= 0 && index < items.size()) {
            this.items.remove(index);
            calculateTotals();
        }
    }
    
    /**
     * Removes all items (clear cart).
     */
    public void clearItems() {
        this.items.clear();
        this.subtotal = BigDecimal.ZERO;
        this.tax = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
    }
    
    /**
     * Calculates subtotal, tax, and total from the items list.
     * Called automatically whenever items change.
     * 
     * Formula:
     *   subtotal = sum of all item totals
     *   tax = subtotal × 10%
     *   total = subtotal + tax - discount
     */
    public void calculateTotals() {
        // Sum all item totals
        this.subtotal = BigDecimal.ZERO;
        for (SaleItem item : items) {
            this.subtotal = this.subtotal.add(item.getTotalPrice());
        }
        
        // Calculate tax (10%)
        this.tax = this.subtotal.multiply(new BigDecimal("0.10"))
                .setScale(2, java.math.RoundingMode.HALF_UP);
        
        // Calculate final total
        this.total = this.subtotal.add(this.tax).subtract(this.discount)
                .max(BigDecimal.ZERO)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
    
    /**
     * Gets the total number of items (sum of quantities).
     * 
     * @return Total item count
     */
    public int getItemCount() {
        int count = 0;
        for (SaleItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }
    
    /**
     * Checks if the cart is empty.
     * 
     * @return true if no items in the sale
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }
    
    /**
     * Checks if the sale has been paid.
     * 
     * @return true if payment has been processed
     */
    public boolean isPaid() {
        return paymentMethod != null && !paymentMethod.trim().isEmpty();
    }
    
    @Override
    public String toString() {
        return "Sale{" +
                "invoiceNumber='" + invoiceNumber + '\'' +
                ", cashierName='" + cashierName + '\'' +
                ", items=" + items.size() +
                ", total=" + total +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}