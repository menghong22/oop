package com.posapp.dao.impl;

import com.posapp.dao.SaleDAO;
import com.posapp.model.Sale;
import com.posapp.model.SaleItem;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * PostgreSQL implementation of SaleDAO.
 * 
 * WHY THIS IS THE MOST IMPORTANT DAO:
 * This handles the ENTIRE sales transaction - saving a complete sale with
 * all its line items in a DATABASE TRANSACTION. If anything fails, the
 * entire sale is rolled back to prevent data corruption.
 * 
 * WHAT IS A DATABASE TRANSACTION?
 * A group of operations that must ALL succeed or ALL fail.
 * 
 * Example of WHY this matters:
 * Without transaction:
 *   1. INSERT into sales table ✓ (sale saved)
 *   2. INSERT into sale_items ✗ (ERROR! Item not saved)
 *   → Result: Sale exists but has no items! CORRUPTED DATA!
 * 
 * With transaction:
 *   1. BEGIN TRANSACTION
 *   2. INSERT into sales table ✓
 *   3. INSERT into sale_items ✗ (ERROR!)
 *   4. ROLLBACK (undo step 2!)
 *   → Result: Nothing saved. DATA IS SAFE!
 * 
 * ACID PROPERTIES:
 * Atomicity: All or nothing (our transaction)
 * Consistency: Database rules enforced (constraints, triggers)
 * Isolation: Multiple sales don't interfere with each other
 * Durability: Once saved, data survives crashes
 * 
 * @author POS Team
 */
public class PostgresSaleDAO implements SaleDAO {
    
    private static final String DB_URL = System.getenv("DB_URL");
    private static final String DB_USER = System.getenv("DB_USER");
    private static final String DB_PASS = System.getenv("DB_PASS");
    
    private Connection getConnection() throws SQLException {
        if (DB_URL == null || DB_USER == null || DB_PASS == null) {
            throw new SQLException(
                "❌ Database environment variables not set!\n" +
                "Please set DB_URL, DB_USER, and DB_PASS."
            );
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }
    
    /**
     * Saves a COMPLETE sale with all its line items in ONE transaction.
     * 
     * THIS IS THE MOST CRITICAL METHOD IN THE ENTIRE SYSTEM.
     * It handles the core function of the POS: recording a sale.
     * 
     * FLOW:
     * 1. Generate invoice number (INV-1001, INV-1002...)
     * 2. BEGIN TRANSACTION
     * 3. INSERT into sales table → get sale_id
     * 4. For each item: INSERT into sale_items table
     * 5. Database triggers automatically:
     *    - Update product stock
     *    - Create inventory_transactions record
     * 6. COMMIT (if everything succeeded)
     * 7. If ANY step fails → ROLLBACK everything
     * 
     * @param sale The complete sale object with all items
     * @return The saved sale with generated ID and invoice number
     * @throws RuntimeException if the save fails
     */
    @Override
    public Sale save(Sale sale) {
        Connection conn = null;
        
        try {
            conn = getConnection();
            
            // TURN OFF auto-commit so we can control the transaction manually
            // auto-commit = true means each SQL statement is its own transaction
            // auto-commit = false means we group multiple statements into ONE transaction
            conn.setAutoCommit(false);
            
            try {
                // Step 1: Generate invoice number
                String invoiceNumber = getNextInvoiceNumberWithConnection(conn);
                sale.setInvoiceNumber(invoiceNumber);
                
                // Step 2: Insert the main sale record
                Integer saleId = insertSale(conn, sale);
                sale.setId(saleId);
                
                // Step 3: Insert each line item
                for (SaleItem item : sale.getItems()) {
                    item.setSaleId(saleId);
                    insertSaleItem(conn, item);
                }
                
                // Step 4: EVERYTHING WORKED! Commit the transaction.
                conn.commit();
                
                System.out.println("✅ Sale saved: " + invoiceNumber + 
                    " | Items: " + sale.getItems().size() + 
                    " | Total: $" + sale.getTotal());
                
                return sale;
                
            } catch (SQLException e) {
                // SOMETHING FAILED! Roll back everything.
                try {
                    conn.rollback();
                    System.err.println("❌ Transaction rolled back: " + e.getMessage());
                } catch (SQLException rollbackEx) {
                    System.err.println("❌ Rollback failed: " + rollbackEx.getMessage());
                }
                throw new RuntimeException("Failed to save sale. All changes rolled back.", e);
            }
            
        } catch (SQLException e) {
            System.err.println("Error saving sale: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to save sale", e);
        } finally {
            // ALWAYS close the connection, even if an error occurred
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);  // Reset to default
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error closing connection: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * Inserts the main sale record into the sales table.
     * 
     * @param conn Active database connection (part of transaction)
     * @param sale The sale to insert
     * @return The generated sale ID
     */
    private Integer insertSale(Connection conn, Sale sale) throws SQLException {
        String sql = "INSERT INTO sales (invoice_number, user_id, cashier_name, " +
                     "subtotal, tax, discount, total, payment_method, payment_reference, " +
                     "amount_paid, change_amount, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, sale.getInvoiceNumber());
            stmt.setInt(2, sale.getUserId());
            stmt.setString(3, sale.getCashierName());
            stmt.setBigDecimal(4, sale.getSubtotal());
            stmt.setBigDecimal(5, sale.getTax());
            stmt.setBigDecimal(6, sale.getDiscount());
            stmt.setBigDecimal(7, sale.getTotal());
            stmt.setString(8, sale.getPaymentMethod());
            stmt.setString(9, sale.getPaymentReference());
            stmt.setBigDecimal(10, sale.getAmountPaid());
            stmt.setBigDecimal(11, sale.getChange());
            stmt.setString(12, sale.getStatus() != null ? sale.getStatus() : "completed");
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        throw new SQLException("Failed to insert sale - no ID returned");
    }
    
    /**
     * Inserts a single line item into the sale_items table.
     * 
     * @param conn Active database connection (part of transaction)
     * @param item The sale item to insert
     */
    private void insertSaleItem(Connection conn, SaleItem item) throws SQLException {
        String sql = "INSERT INTO sale_items (sale_id, product_id, product_name, " +
                     "quantity, unit_price, total_price) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, item.getSaleId());
            stmt.setInt(2, item.getProductId());
            stmt.setString(3, item.getProductName());
            stmt.setInt(4, item.getQuantity());
            stmt.setBigDecimal(5, item.getUnitPrice());
            stmt.setBigDecimal(6, item.getTotalPrice());
            stmt.executeUpdate();
        }
        // Note: The database triggers (update_stock_on_sale) fire automatically here
        // They update products.stock and insert into inventory_transactions
    }
    
    @Override
    public Optional<Sale> findById(Integer id) {
        String sql = "SELECT * FROM sales WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Sale sale = mapRowToSale(rs);
                    // Load the line items for this sale
                    sale.setItems(findSaleItems(conn, sale.getId()));
                    return Optional.of(sale);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding sale by ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return Optional.empty();
    }
    
    @Override
    public Optional<Sale> findByInvoiceNumber(String invoiceNumber) {
        String sql = "SELECT * FROM sales WHERE invoice_number = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, invoiceNumber);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Sale sale = mapRowToSale(rs);
                    sale.setItems(findSaleItems(conn, sale.getId()));
                    return Optional.of(sale);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding sale by invoice: " + e.getMessage());
            e.printStackTrace();
        }
        
        return Optional.empty();
    }
    
    @Override
    public List<Sale> findAll() {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales ORDER BY sale_time DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Sale sale = mapRowToSale(rs);
                sale.setItems(findSaleItems(conn, sale.getId()));
                sales.add(sale);
            }
        } catch (SQLException e) {
            System.err.println("Error finding all sales: " + e.getMessage());
            e.printStackTrace();
        }
        
        return sales;
    }
    
    @Override
    public List<Sale> findRecentSales(int limit) {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales ORDER BY sale_time DESC LIMIT ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Sale sale = mapRowToSale(rs);
                    sale.setItems(findSaleItems(conn, sale.getId()));
                    sales.add(sale);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding recent sales: " + e.getMessage());
            e.printStackTrace();
        }
        
        return sales;
    }
    
    @Override
    public List<Sale> findByDate(LocalDate date) {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE DATE(sale_time) = ? ORDER BY sale_time DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(date));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Sale sale = mapRowToSale(rs);
                    sale.setItems(findSaleItems(conn, sale.getId()));
                    sales.add(sale);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding sales by date: " + e.getMessage());
            e.printStackTrace();
        }
        
        return sales;
    }
    
    @Override
    public List<Sale> findByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE sale_time BETWEEN ? AND ? ORDER BY sale_time DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(startDate.atStartOfDay()));
            stmt.setTimestamp(2, Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Sale sale = mapRowToSale(rs);
                    sale.setItems(findSaleItems(conn, sale.getId()));
                    sales.add(sale);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding sales by date range: " + e.getMessage());
            e.printStackTrace();
        }
        
        return sales;
    }
    
    @Override
    public List<Sale> findByUser(Integer userId) {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE user_id = ? ORDER BY sale_time DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Sale sale = mapRowToSale(rs);
                    sale.setItems(findSaleItems(conn, sale.getId()));
                    sales.add(sale);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding sales by user: " + e.getMessage());
            e.printStackTrace();
        }
        
        return sales;
    }
    
    @Override
    public BigDecimal getTodayTotal() {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM sales " +
                     "WHERE DATE(sale_time) = CURRENT_DATE AND status = 'completed'";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting today's total: " + e.getMessage());
        }
        
        return BigDecimal.ZERO;
    }
    
    @Override
    public BigDecimal getTotalByDate(LocalDate date) {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM sales " +
                     "WHERE DATE(sale_time) = ? AND status = 'completed'";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(date));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting total by date: " + e.getMessage());
        }
        
        return BigDecimal.ZERO;
    }
    
    @Override
    public int countToday() {
        String sql = "SELECT COUNT(*) FROM sales " +
                     "WHERE DATE(sale_time) = CURRENT_DATE AND status = 'completed'";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting today's sales: " + e.getMessage());
        }
        
        return 0;
    }
    
    @Override
    public List<Map<String, Object>> getPopularProducts(int limit) {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = "SELECT product_name, SUM(quantity) as total_quantity, " +
                     "SUM(total_price) as total_revenue " +
                     "FROM sale_items " +
                     "GROUP BY product_name " +
                     "ORDER BY total_quantity DESC LIMIT ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("product_name", rs.getString("product_name"));
                    row.put("total_quantity", rs.getInt("total_quantity"));
                    row.put("total_revenue", rs.getBigDecimal("total_revenue"));
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting popular products: " + e.getMessage());
        }
        
        return results;
    }
    
    @Override
    public List<Map<String, Object>> getHourlySalesToday() {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = "SELECT EXTRACT(HOUR FROM sale_time) as hour, " +
                     "COUNT(*) as transaction_count, " +
                     "SUM(total) as total_sales " +
                     "FROM sales " +
                     "WHERE DATE(sale_time) = CURRENT_DATE AND status = 'completed' " +
                     "GROUP BY EXTRACT(HOUR FROM sale_time) " +
                     "ORDER BY hour";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("hour", rs.getInt("hour"));
                row.put("transaction_count", rs.getInt("transaction_count"));
                row.put("total_sales", rs.getBigDecimal("total_sales"));
                results.add(row);
            }
        } catch (SQLException e) {
            System.err.println("Error getting hourly sales: " + e.getMessage());
        }
        
        return results;
    }
    
    @Override
    public List<Map<String, Object>> getPaymentMethodStats() {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = "SELECT payment_method, COUNT(*) as count, SUM(total) as total " +
                     "FROM sales WHERE status = 'completed' " +
                     "GROUP BY payment_method";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("payment_method", rs.getString("payment_method"));
                row.put("count", rs.getInt("count"));
                row.put("total", rs.getBigDecimal("total"));
                results.add(row);
            }
        } catch (SQLException e) {
            System.err.println("Error getting payment stats: " + e.getMessage());
        }
        
        return results;
    }
    
    @Override
    public void voidSale(Integer saleId) {
        String sql = "UPDATE sales SET status='void' WHERE id=?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, saleId);
            stmt.executeUpdate();
            System.out.println("✅ Sale voided: " + saleId);
            
        } catch (SQLException e) {
            System.err.println("Error voiding sale: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public String getNextInvoiceNumber() {
        try (Connection conn = getConnection()) {
            return getNextInvoiceNumberWithConnection(conn);
        } catch (SQLException e) {
            System.err.println("Error getting next invoice number: " + e.getMessage());
            return "INV-ERROR";
        }
    }
    
    /**
     * Gets the next invoice number using an existing connection.
     * Used internally during transactions.
     */
    private String getNextInvoiceNumberWithConnection(Connection conn) throws SQLException {
        String sql = "SELECT nextval('invoice_seq')";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                int nextVal = rs.getInt(1);
                return "INV-" + nextVal;
            }
        }
        throw new SQLException("Failed to generate invoice number");
    }
    
    /**
     * Loads all sale items for a given sale.
     */
    private List<SaleItem> findSaleItems(Connection conn, Integer saleId) throws SQLException {
        List<SaleItem> items = new ArrayList<>();
        String sql = "SELECT * FROM sale_items WHERE sale_id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, saleId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRowToSaleItem(rs));
                }
            }
        }
        
        return items;
    }
    
    /**
     * Maps a database row to a Sale object.
     */
    private Sale mapRowToSale(ResultSet rs) throws SQLException {
        Sale sale = new Sale();
        sale.setId(rs.getInt("id"));
        sale.setInvoiceNumber(rs.getString("invoice_number"));
        sale.setUserId(rs.getInt("user_id"));
        sale.setCashierName(rs.getString("cashier_name"));
        sale.setSubtotal(rs.getBigDecimal("subtotal"));
        sale.setTax(rs.getBigDecimal("tax"));
        sale.setDiscount(rs.getBigDecimal("discount"));
        sale.setTotal(rs.getBigDecimal("total"));
        sale.setPaymentMethod(rs.getString("payment_method"));
        sale.setPaymentReference(rs.getString("payment_reference"));
        sale.setSaleTime(rs.getTimestamp("sale_time"));
        sale.setStatus(rs.getString("status"));
        
        // These columns might not exist if you didn't run the ALTER TABLE
        try {
            sale.setAmountPaid(rs.getBigDecimal("amount_paid"));
        } catch (SQLException e) {
            sale.setAmountPaid(BigDecimal.ZERO);
        }
        try {
            sale.setChange(rs.getBigDecimal("change_amount"));
        } catch (SQLException e) {
            sale.setChange(BigDecimal.ZERO);
        }
        
        return sale;
    }
    
    /**
     * Maps a database row to a SaleItem object.
     */
    private SaleItem mapRowToSaleItem(ResultSet rs) throws SQLException {
        SaleItem item = new SaleItem();
        item.setId(rs.getInt("id"));
        item.setSaleId(rs.getInt("sale_id"));
        item.setProductId(rs.getInt("product_id"));
        item.setProductName(rs.getString("product_name"));
        item.setQuantity(rs.getInt("quantity"));
        item.setUnitPrice(rs.getBigDecimal("unit_price"));
        item.setTotalPrice(rs.getBigDecimal("total_price"));
        return item;
    }
}