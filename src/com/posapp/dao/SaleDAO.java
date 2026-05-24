package com.posapp.dao;

import com.posapp.model.Sale;
<<<<<<< HEAD
import com.posapp.model.SaleItem;
import java.math.BigDecimal;
import java.sql.Timestamp;
=======
import java.math.BigDecimal;
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data Access Object interface for Sale operations.
 * 
 * WHY THIS EXISTS:
 * Sales are the core of the POS system. Every transaction is recorded here.
 * The SaleDAO handles:
 * - Saving complete sales (with all their line items)
 * - Retrieving sales history
 * - Generating reports (daily totals, popular items, etc.)
 * 
 * IMPORTANT: Saving a sale is a TRANSACTION that involves:
 * 1. INSERT into sales table
 * 2. INSERT each item into sale_items table
 * 3. UPDATE product stock (handled by database trigger)
 * 4. INSERT inventory_transactions (handled by database trigger)
 * 
 * If any step fails, the ENTIRE transaction rolls back.
 * 
 * DATABASE TABLES: sales, sale_items
 * 
 * @author POS Team
 */
public interface SaleDAO {
    
    /**
     * Saves a COMPLETE sale with all its line items.
     * This is the most important method in the entire POS system.
     * 
     * WHAT HAPPENS INSIDE:
     * 1. Generate invoice number (INV-1001, INV-1002...)
     * 2. INSERT into sales table
     * 3. INSERT each SaleItem into sale_items table
     * 4. Database triggers automatically update stock
     * 
     * ALL OF THIS HAPPENS IN ONE DATABASE TRANSACTION.
     * If step 3 fails, steps 1-2 are rolled back.
     * 
     * @param sale The complete sale object with items, totals, and payment info
     * @return The saved sale (with generated ID and invoice number)
     * 
     * SQL:
     * BEGIN TRANSACTION;
     *   INSERT INTO sales (...) VALUES (...) RETURNING id;
     *   INSERT INTO sale_items (sale_id, ...) VALUES (?, ...);
     *   INSERT INTO sale_items (sale_id, ...) VALUES (?, ...);
     * COMMIT;
     */
    Sale save(Sale sale);
    
    /**
     * Finds a sale by its ID, including all line items.
     * 
     * @param id The sale's primary key
     * @return Optional containing the Sale with all items, or empty
     * 
     * SQL:
     * SELECT * FROM sales WHERE id = ?;
     * SELECT * FROM sale_items WHERE sale_id = ?;
     */
    Optional<Sale> findById(Integer id);
    
    /**
     * Finds a sale by its invoice number.
     * Used for receipt lookup: "Can I see invoice INV-1050?"
     * 
     * @param invoiceNumber The invoice number (e.g., "INV-1050")
     * @return Optional containing the Sale if found
     * 
     * SQL: SELECT * FROM sales WHERE invoice_number = ?
     */
    Optional<Sale> findByInvoiceNumber(String invoiceNumber);
    
    /**
     * Returns ALL sales, ordered by most recent first.
     * Includes all line items for each sale.
     * 
     * WARNING: This could return a LOT of data.
     * Use findRecentSales() for the sales history screen.
     * 
     * @return List of all sales (newest first)
     * 
     * SQL: SELECT * FROM sales ORDER BY sale_time DESC
     */
    List<Sale> findAll();
    
    /**
     * Returns recent sales (last N sales).
     * Used for the "Recent Transactions" list on the POS screen.
     * 
     * @param limit Maximum number of sales to return
     * @return List of recent sales (newest first)
     * 
     * SQL: SELECT * FROM sales ORDER BY sale_time DESC LIMIT ?
     */
    List<Sale> findRecentSales(int limit);
    
    /**
     * Finds sales for a specific date.
     * Used for end-of-day reports and sales history.
     * 
     * @param date The date to query
     * @return List of sales on that date
     * 
     * SQL: SELECT * FROM sales WHERE DATE(sale_time) = ? ORDER BY sale_time DESC
     */
    List<Sale> findByDate(LocalDate date);
    
    /**
     * Finds sales within a date range.
     * Used for custom date range reports.
     * 
     * @param startDate Start of range (inclusive)
     * @param endDate End of range (inclusive)
     * @return List of sales in the date range
     * 
     * SQL: SELECT * FROM sales WHERE sale_time BETWEEN ? AND ? ORDER BY sale_time DESC
     */
    List<Sale> findByDateRange(LocalDate startDate, LocalDate endDate);
    
    /**
     * Finds sales processed by a specific user (cashier).
     * Used for performance tracking: "How many sales did Mengly process today?"
     * 
     * @param userId The cashier's user ID
     * @return List of sales by that cashier
     * 
     * SQL: SELECT * FROM sales WHERE user_id = ? ORDER BY sale_time DESC
     */
    List<Sale> findByUser(Integer userId);
    
    /**
     * Gets total sales amount for TODAY.
     * Used for the dashboard: "Today's Sales: $1,234.50"
     * 
     * @return Total sales amount for today
     * 
     * SQL: SELECT COALESCE(SUM(total), 0) FROM sales 
     *      WHERE DATE(sale_time) = CURRENT_DATE AND status = 'completed'
     */
    BigDecimal getTodayTotal();
    
    /**
     * Gets total sales amount for a specific date.
     * 
     * @param date The date
     * @return Total sales for that date
     * 
     * SQL: SELECT COALESCE(SUM(total), 0) FROM sales 
     *      WHERE DATE(sale_time) = ? AND status = 'completed'
     */
    BigDecimal getTotalByDate(LocalDate date);
    
    /**
     * Counts total sales for TODAY.
     * Used for dashboard: "Transactions Today: 47"
     * 
     * @return Number of sales today
     * 
     * SQL: SELECT COUNT(*) FROM sales 
     *      WHERE DATE(sale_time) = CURRENT_DATE AND status = 'completed'
     */
    int countToday();
    
    /**
     * Gets the most popular products (by quantity sold).
     * Used for "Popular Items" report.
     * 
     * @param limit Top N products to return (e.g., top 10)
     * @return List of maps with product_name and total_quantity
     * 
     * SQL: SELECT product_name, SUM(quantity) as total_quantity 
     *      FROM sale_items GROUP BY product_name 
     *      ORDER BY total_quantity DESC LIMIT ?
     */
    List<Map<String, Object>> getPopularProducts(int limit);
    
    /**
     * Gets hourly sales breakdown for today.
     * Used for the "Peak Hours" chart on the dashboard.
     * 
     * @return List of maps with hour and total_sales
     * 
     * SQL: SELECT EXTRACT(HOUR FROM sale_time) as hour, SUM(total) as total_sales
     *      FROM sales WHERE DATE(sale_time) = CURRENT_DATE 
     *      GROUP BY EXTRACT(HOUR FROM sale_time) ORDER BY hour
     */
    List<Map<String, Object>> getHourlySalesToday();
    
    /**
     * Gets payment method breakdown.
     * Used for "Payment Methods" pie chart.
     * 
     * @return List of maps with payment_method and count
     * 
     * SQL: SELECT payment_method, COUNT(*) as count, SUM(total) as total
     *      FROM sales WHERE status = 'completed' GROUP BY payment_method
     */
    List<Map<String, Object>> getPaymentMethodStats();
    
    /**
     * Voids a sale (marks as void instead of deleting).
     * We NEVER delete sales for audit trail purposes.
     * 
     * @param saleId The sale to void
     * 
     * SQL: UPDATE sales SET status='void' WHERE id=?
     */
    void voidSale(Integer saleId);
    
    /**
     * Gets the next invoice number from the sequence.
     * Format: INV-1001, INV-1002, INV-1003...
     * 
     * @return The next invoice number string
     * 
     * SQL: SELECT nextval('invoice_seq')
     */
    String getNextInvoiceNumber();
}