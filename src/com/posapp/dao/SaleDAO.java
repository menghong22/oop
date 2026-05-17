package com.posapp.dao;

import com.posapp.model.Sale;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for the 'sales' and 'sale_items' tables.
 * 
 * This INTERFACE defines WHAT sale operations exist.
 * Implementation handles HOW with PostgreSQL.
 * 
 * Analogy: Receipt Book
 * - Interface = What you can do with receipts
 * - Implementation = How receipts are stored and retrieved
 */
public interface SaleDAO {

    /**
     * Saves a complete sale including all its items.
     * This is a TRANSACTION – either all succeeds or all fails.
     * 
     * Steps:
     * 1. INSERT into sales table
     * 2. INSERT each item into sale_items table
     * 3. Return the sale with its generated ID
     * 
     * @param sale The complete sale with all items
     * @return The saved sale with generated ID and invoice number
     */
    Sale save(Sale sale);

    /**
     * Finds a sale by its ID, including all items.
     */
    Sale findById(int id);

    /**
     * Returns all sales within a date range.
     * @param from Start date (inclusive)
     * @param to   End date (inclusive)
     */
    List<Sale> findByDateRange(LocalDate from, LocalDate to);

    /**
     * Returns all sales made by a specific user/cashier.
     */
    List<Sale> findByUser(int userId);

    /**
     * Returns all sales made today.
     */
    List<Sale> findTodaySales();

    /**
     * Returns a summary of today's sales:
     * - Number of orders
     * - Total revenue
     * - Average order value
     * 
     * @return Map with keys: "count", "total", "average"
     */
    Map<String, Object> getDailySummary();

    /**
     * Marks a sale as refunded.
     * Does NOT delete the sale (preserves audit trail).
     */
    boolean refund(int saleId);

    /**
     * Returns the top selling drinks for a date range.
     * Used for "Most Popular" reports.
     * 
     * @return List of maps with: "product_name", "total_quantity", "total_revenue"
     */
    List<Map<String, Object>> getTopSellingDrinks(LocalDate from, LocalDate to);
}