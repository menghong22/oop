package com.posapp.controller;

import com.posapp.dao.ProductDAO;
import com.posapp.dao.SaleDAO;
import com.posapp.model.Sale;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controller for sales reports and analytics.
 * 
 * WHY THIS EXISTS:
 * A café owner needs to know how the business is performing:
 * - How much money did we make today?
 * - What's our best-selling drink?
 * - What time of day is busiest?
 * - Are customers paying cash or card?
 * 
 * This controller takes raw data from the database and
 * presents it in a way that's useful for decision-making.
 * 
 * REPORT TYPES:
 * 1. Daily Summary: Today's total sales, transaction count, average sale
 * 2. Sales History: List of past sales with details
 * 3. Popular Products: Best-selling items ranked by quantity
 * 4. Hourly Breakdown: Sales by hour (for staffing decisions)
 * 5. Payment Methods: Cash vs Card breakdown
 * 
 * @author POS Team
 */
public class ReportController {
    
    private final SaleDAO saleDAO;
    private final ProductDAO productDAO;
    
    /**
     * Constructor with dependency injection.
     * 
     * @param saleDAO For accessing sales data
     * @param productDAO For product information
     */
    public ReportController(SaleDAO saleDAO, ProductDAO productDAO) {
        this.saleDAO = saleDAO;
        this.productDAO = productDAO;
    }
    
    // ===== DAILY SUMMARY =====
    
    /**
     * Gets today's total sales amount.
     * Displayed on the dashboard: "Today's Sales: $1,234.50"
     * 
     * @return Total sales for today
     */
    public BigDecimal getTodayTotal() {
        return saleDAO.getTodayTotal();
    }
    
    /**
     * Gets the number of transactions today.
     * Displayed on the dashboard: "Transactions: 47"
     * 
     * @return Number of sales today
     */
    public int getTodayTransactionCount() {
        return saleDAO.countToday();
    }
    
    /**
     * Gets the average transaction amount for today.
     * Formula: total sales / number of transactions
     * 
     * @return Average sale amount, or ZERO if no sales
     */
    public BigDecimal getTodayAverageSale() {
        int count = saleDAO.countToday();
        if (count == 0) {
            return BigDecimal.ZERO;
        }
        return saleDAO.getTodayTotal()
            .divide(BigDecimal.valueOf(count), 2, java.math.RoundingMode.HALF_UP);
    }
    
    /**
     * Gets total sales for a specific date.
     * 
     * @param date The date to query
     * @return Total sales for that date
     */
    public BigDecimal getTotalByDate(LocalDate date) {
        return saleDAO.getTotalByDate(date);
    }
    
    // ===== SALES HISTORY =====
    
    /**
     * Gets recent sales for the transaction history list.
     * 
     * @param limit Maximum number of sales to return
     * @return List of recent sales
     */
    public List<Sale> getRecentSales(int limit) {
        return saleDAO.findRecentSales(limit);
    }
    
    /**
     * Gets all sales for a specific date.
     * 
     * @param date The date to query
     * @return List of sales on that date
     */
    public List<Sale> getSalesByDate(LocalDate date) {
        return saleDAO.findByDate(date);
    }
    
    /**
     * Gets sales within a date range.
     * 
     * @param startDate Start of range
     * @param endDate End of range
     * @return List of sales in the range
     */
    public List<Sale> getSalesByDateRange(LocalDate startDate, LocalDate endDate) {
        return saleDAO.findByDateRange(startDate, endDate);
    }
    
    /**
     * Gets all sales (use with caution - could be a lot of data).
     * 
     * @return List of all sales
     */
    public List<Sale> getAllSales() {
        return saleDAO.findAll();
    }
    
    /**
     * Gets sales processed by a specific cashier.
     * 
     * @param userId The cashier's user ID
     * @return List of sales by that cashier
     */
    public List<Sale> getSalesByUser(Integer userId) {
        return saleDAO.findByUser(userId);
    }
    
    /**
     * Finds a specific sale by invoice number.
     * Used for receipt lookup.
     * 
     * @param invoiceNumber The invoice number (e.g., "INV-1050")
     * @return The sale, or null if not found
     */
    public Sale getSaleByInvoice(String invoiceNumber) {
        return saleDAO.findByInvoiceNumber(invoiceNumber).orElse(null);
    }
    
    // ===== POPULAR PRODUCTS =====
    
    /**
     * Gets the most popular products by quantity sold.
     * Displayed as a bar chart or ranked list.
     * 
     * @param limit Top N products
     * @return List of maps with product_name and total_quantity
     */
    public List<Map<String, Object>> getPopularProducts(int limit) {
        return saleDAO.getPopularProducts(limit);
    }
    
    // ===== HOURLY BREAKDOWN =====
    
    /**
     * Gets hourly sales breakdown for today.
     * Used to identify peak hours for staffing decisions.
     * 
     * Example output:
     *   8 AM: 12 sales, $85.00
     *   9 AM: 25 sales, $180.50  ← Peak hour!
     *   10 AM: 18 sales, $125.00
     * 
     * @return List of maps with hour, transaction_count, and total_sales
     */
    public List<Map<String, Object>> getHourlySalesToday() {
        return saleDAO.getHourlySalesToday();
    }
    
    // ===== PAYMENT METHODS =====
    
    /**
     * Gets payment method statistics.
     * Shows what percentage of customers pay cash vs card.
     * 
     * @return List of maps with payment_method, count, and total
     */
    public List<Map<String, Object>> getPaymentMethodStats() {
        return saleDAO.getPaymentMethodStats();
    }
    
    // ===== INVENTORY STATS =====
    
    /**
     * Gets the total value of current inventory.
     * 
     * @return Total inventory value
     */
    public BigDecimal getInventoryValue() {
        return productDAO.getInventoryValue();
    }
    
    /**
     * Gets the number of active products.
     * 
     * @return Active product count
     */
    public int getProductCount() {
        return productDAO.countActive();
    }
}