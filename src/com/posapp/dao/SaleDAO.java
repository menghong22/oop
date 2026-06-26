package com.posapp.dao;

import com.posapp.model.Sale;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface SaleDAO {
    Sale save(Sale sale);
    Optional<Sale> findById(Integer id);
    Optional<Sale> findByInvoiceNumber(String invoiceNumber);
    List<Sale> findAll();
    List<Sale> findRecentSales(int limit);
    List<Sale> findByDate(LocalDate date);
    List<Sale> findByDateRange(LocalDate startDate, LocalDate endDate);
    List<Sale> findByUser(Integer userId);
    BigDecimal getTodayTotal();
    BigDecimal getTotalByDate(LocalDate date);
    int countToday();
    List<Map<String, Object>> getPopularProducts(int limit);
    List<Map<String, Object>> getPopularProductsByDateRange(LocalDate startDate, LocalDate endDate, int limit); // NEW
    List<Map<String, Object>> getHourlySalesToday();
    List<Map<String, Object>> getPaymentMethodStats();
    void voidSale(Integer saleId);
    String getNextInvoiceNumber();
}