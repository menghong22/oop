package com.posapp.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
/**
 * Represents one complete sale transaction.
 * Like a full receipt - contains all items, totals, and payment info.
 * 
 * Database: sales table
 * Created by: SalesController during checkout
 * Used by: PostgresSaleDAO (save), ReportController (reports), ReceiptDialog (display)
 */
public class Sale {

    private int id;
    private String invoiceNumber;       // "INV-1001"
    private int userId;                 // Which cashier made the sale
    private BigDecimal subtotal;        // Sum of all items before tax
    private BigDecimal tax;             // Tax amount (10%)
    private BigDecimal discount;        // Any discount applied
    private BigDecimal total;           // Final amount paid
    private String paymentMethod;       // "cash", "card", "mobile"
    private String paymentReference;    // Card last 4 digits, etc.
    private LocalDateTime saleTime;     // When the sale happened
    private String status;              // "completed", "refunded", "void"
    private List<SaleItem> items;       // All line items in this sale

    public Sale() {
        this.items = new ArrayList<>();
        this.subtotal = BigDecimal.ZERO;
        this.tax = BigDecimal.ZERO;
        this.discount = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
        this.status = "completed";
        this.saleTime = LocalDateTime.now();
    }

    /**
     * Recalculates subtotal, tax, and total based on current items.
     * Call this after adding/removing items.
     */
    public void calculateTotals() {
        // Sum all item totals
        this.subtotal = BigDecimal.ZERO;
        for (SaleItem item : items) {
            this.subtotal = this.subtotal.add(item.getTotalPrice());
        }
        
        // Calculate 10% tax
        this.tax = subtotal.multiply(new BigDecimal("0.10"))
                           .setScale(2, RoundingMode.HALF_UP);
        
        // Final total
        this.total = subtotal.add(tax).subtract(discount);
    }
}