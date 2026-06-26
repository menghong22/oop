package com.posapp.controller;

import com.posapp.dao.ProductDAO;
import com.posapp.dao.SaleDAO;
import com.posapp.model.Sale;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ReportController {
    
    private final SaleDAO saleDAO;
    private final ProductDAO productDAO;
    
    public ReportController(SaleDAO saleDAO, ProductDAO productDAO) {
        this.saleDAO = saleDAO;
        this.productDAO = productDAO;
    }
    
    public BigDecimal getTodayTotal() {
        return saleDAO.getTodayTotal();
    }
    
    public int getTodayTransactionCount() {
        return saleDAO.countToday();
    }
    
    public BigDecimal getTodayAverageSale() {
        int count = saleDAO.countToday();
        if (count == 0) {
            return BigDecimal.ZERO;
        }
        return saleDAO.getTodayTotal()
            .divide(BigDecimal.valueOf(count), 2, java.math.RoundingMode.HALF_UP);
    }
    
    public BigDecimal getTotalByDate(LocalDate date) {
        return saleDAO.getTotalByDate(date);
    }
    
    public List<Sale> getRecentSales(int limit) {
        return saleDAO.findRecentSales(limit);
    }
    
    public List<Sale> getSalesByDate(LocalDate date) {
        return saleDAO.findByDate(date);
    }
    
    public List<Sale> getSalesByDateRange(LocalDate startDate, LocalDate endDate) {
        return saleDAO.findByDateRange(startDate, endDate);
    }
    
    public List<Sale> getAllSales() {
        return saleDAO.findAll();
    }
    
    public List<Sale> getSalesByUser(Integer userId) {
        return saleDAO.findByUser(userId);
    }
    
    public Sale getSaleByInvoice(String invoiceNumber) {
        return saleDAO.findByInvoiceNumber(invoiceNumber).orElse(null);
    }
    
    public List<Map<String, Object>> getPopularProducts(int limit) {
        return saleDAO.getPopularProducts(limit);
    }
    
    public List<Map<String, Object>> getHourlySalesToday() {
        return saleDAO.getHourlySalesToday();
    }
    
    public List<Map<String, Object>> getPaymentMethodStats() {
        return saleDAO.getPaymentMethodStats();
    }
    
    public BigDecimal getInventoryValue() {
        return productDAO.getInventoryValue();
    }
    
    public int getProductCount() {
        return productDAO.countActive();
    }

    // ── ADD these methods to your existing ReportController.java ─────────────────
// Place them after your existing getSalesByDateRange() method.
// Also add this import at the top of ReportController.java if not already present:
//   import java.util.List;   ← already there
//   import java.util.Map;    ← already there
//   import java.time.LocalDate; ← already there

    /**
     * Returns popular products (by qty sold) for any date range.
     * Used by ExcelExportService for daily / monthly / yearly / custom exports.
     */
    public List<Map<String, Object>> getPopularProductsByDateRange(
            LocalDate startDate, LocalDate endDate, int limit) {
        return saleDAO.getPopularProductsByDateRange(startDate, endDate, limit);
    }
}
