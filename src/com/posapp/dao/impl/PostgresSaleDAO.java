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
import javax.sql.DataSource;

public class PostgresSaleDAO implements SaleDAO {
    
    private final DataSource dataSource;
    
    public PostgresSaleDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }
    
    @Override
    public Sale save(Sale sale) {
        Connection conn = null;
        
        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);
            
            try {
                String invoiceNumber = getNextInvoiceNumberWithConnection(conn);
                sale.setInvoiceNumber(invoiceNumber);
                
                Integer saleId = insertSale(conn, sale);
                sale.setId(saleId);
                
                for (SaleItem item : sale.getItems()) {
                    item.setSaleId(saleId);
                    insertSaleItem(conn, item);
                }
                
                conn.commit();
                
                System.out.println("✅ Sale saved: " + invoiceNumber + 
                    " | Items: " + sale.getItems().size() + 
                    " | Total: $" + sale.getTotal());
                
                return sale;
                
            } catch (SQLException e) {
                try { conn.rollback(); } catch (SQLException ignored) {}
                throw new RuntimeException("Failed to save sale", e);
            }
            
        } catch (SQLException e) {
            System.err.println("Error saving sale: " + e.getMessage());
            throw new RuntimeException("Failed to save sale", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }
    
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
            stmt.setBigDecimal(6, sale.getDiscount() != null ? sale.getDiscount() : BigDecimal.ZERO);
            stmt.setBigDecimal(7, sale.getTotal());
            stmt.setString(8, sale.getPaymentMethod());
            stmt.setString(9, sale.getPaymentReference());
            stmt.setBigDecimal(10, sale.getAmountPaid() != null ? sale.getAmountPaid() : BigDecimal.ZERO);
            stmt.setBigDecimal(11, sale.getChange() != null ? sale.getChange() : BigDecimal.ZERO);
            stmt.setString(12, sale.getStatus() != null ? sale.getStatus() : "completed");
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        throw new SQLException("Failed to insert sale");
    }
    
    private void insertSaleItem(Connection conn, SaleItem item) throws SQLException {
        String sql = "INSERT INTO sale_items (sale_id, product_id, product_name, " +
                     "quantity, unit_price, total_price, sugar_level, size, ice_level) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, item.getSaleId());
            stmt.setInt(2, item.getProductId());
            stmt.setString(3, item.getProductName());
            stmt.setInt(4, item.getQuantity());
            stmt.setBigDecimal(5, item.getUnitPrice());
            stmt.setBigDecimal(6, item.getTotalPrice());
            stmt.setString(7, item.getSugarLevel() != null ? item.getSugarLevel() : "100");
            stmt.setString(8, item.getSize() != null ? item.getSize() : "M");
            stmt.setString(9, item.getIceLevel() != null ? item.getIceLevel() : "Normal");
            stmt.executeUpdate();
        }
    }
    
    @Override
    public Optional<Sale> findById(Integer id) {
        String sql = "SELECT * FROM sales WHERE id = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Sale sale = mapRowToSale(rs);
                    sale.setItems(findSaleItems(conn, sale.getId()));
                    return Optional.of(sale);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding sale: " + e.getMessage());
        }
        return Optional.empty();
    }
    
    @Override
    public Optional<Sale> findByInvoiceNumber(String invoiceNumber) {
        String sql = "SELECT * FROM sales WHERE invoice_number = ?";
        
        try (Connection conn = dataSource.getConnection();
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
            System.err.println("Error finding sale: " + e.getMessage());
        }
        return Optional.empty();
    }
    
    @Override
    public List<Sale> findAll() {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales ORDER BY sale_time DESC";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Sale sale = mapRowToSale(rs);
                sale.setItems(findSaleItems(conn, sale.getId()));
                sales.add(sale);
            }
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
        return sales;
    }
    
    @Override
    public List<Sale> findRecentSales(int limit) {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales ORDER BY sale_time DESC LIMIT ?";
        
        try (Connection conn = dataSource.getConnection();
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
            System.err.println("Error: " + e.getMessage());
        }
        return sales;
    }
    
    @Override
    public List<Sale> findByDate(LocalDate date) {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE DATE(sale_time) = ? ORDER BY sale_time DESC";
        
        try (Connection conn = dataSource.getConnection();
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
            System.err.println("Error: " + e.getMessage());
        }
        return sales;
    }
    
    @Override
    public List<Sale> findByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE sale_time BETWEEN ? AND ? ORDER BY sale_time DESC";
        
        try (Connection conn = dataSource.getConnection();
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
            System.err.println("Error: " + e.getMessage());
        }
        return sales;
    }
    
    @Override
    public List<Sale> findByUser(Integer userId) {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE user_id = ? ORDER BY sale_time DESC";
        
        try (Connection conn = dataSource.getConnection();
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
            System.err.println("Error: " + e.getMessage());
        }
        return sales;
    }
    
    @Override
    public BigDecimal getTodayTotal() {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM sales " +
                     "WHERE DATE(sale_time) = CURRENT_DATE AND status = 'completed'";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }
    
    @Override
    public BigDecimal getTotalByDate(LocalDate date) {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM sales " +
                     "WHERE DATE(sale_time) = ? AND status = 'completed'";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(date));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }
    
    @Override
    public int countToday() {
        String sql = "SELECT COUNT(*) FROM sales WHERE DATE(sale_time) = CURRENT_DATE AND status = 'completed'";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
        return 0;
    }
    
    @Override
    public List<Map<String, Object>> getPopularProducts(int limit) {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = "SELECT product_name, SUM(quantity) as total_quantity, " +
                     "SUM(total_price) as total_revenue FROM sale_items " +
                     "GROUP BY product_name ORDER BY total_quantity DESC LIMIT ?";
        
        try (Connection conn = dataSource.getConnection();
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
            System.err.println("Error: " + e.getMessage());
        }
        return results;
    }
    
    @Override
    public List<Map<String, Object>> getHourlySalesToday() {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = "SELECT EXTRACT(HOUR FROM sale_time) as hour, " +
                     "COUNT(*) as transaction_count, SUM(total) as total_sales " +
                     "FROM sales WHERE DATE(sale_time) = CURRENT_DATE AND status = 'completed' " +
                     "GROUP BY EXTRACT(HOUR FROM sale_time) ORDER BY hour";
        
        try (Connection conn = dataSource.getConnection();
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
            System.err.println("Error: " + e.getMessage());
        }
        return results;
    }
    
    @Override
    public List<Map<String, Object>> getPaymentMethodStats() {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = "SELECT payment_method, COUNT(*) as count, SUM(total) as total " +
                     "FROM sales WHERE status = 'completed' GROUP BY payment_method";
        
        try (Connection conn = dataSource.getConnection();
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
            System.err.println("Error: " + e.getMessage());
        }
        return results;
    }
    
    @Override
    public void voidSale(Integer saleId) {
        String sql = "UPDATE sales SET status='void' WHERE id=?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, saleId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    @Override
    public String getNextInvoiceNumber() {
        try (Connection conn = dataSource.getConnection()) {
            return getNextInvoiceNumberWithConnection(conn);
        } catch (SQLException e) {
            return "INV-ERROR";
        }
    }
    
    @Override
    public List<Map<String, Object>> getPopularProductsByDateRange(
            LocalDate startDate, LocalDate endDate, int limit) {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = "SELECT si.product_name, SUM(si.quantity) as total_quantity, " +
                     "SUM(si.total_price) as total_revenue " +
                     "FROM sale_items si " +
                     "JOIN sales s ON si.sale_id = s.id " +
                     "WHERE s.sale_time >= ? AND s.sale_time < ? " +
                     "AND s.status = 'completed' " +
                     "GROUP BY si.product_name " +
                     "ORDER BY total_quantity DESC " +
                     "LIMIT ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(startDate.atStartOfDay()));
            stmt.setTimestamp(2, Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
            stmt.setInt(3, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("product_name",   rs.getString("product_name"));
                    row.put("total_quantity",  rs.getInt("total_quantity"));
                    row.put("total_revenue",   rs.getBigDecimal("total_revenue"));
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
        return results;
    }
    private String getNextInvoiceNumberWithConnection(Connection conn) throws SQLException {
        String sql = "SELECT nextval('invoice_seq')";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return "INV-" + rs.getInt(1);
        }
        throw new SQLException("Failed to generate invoice number");
    }
    
    private List<SaleItem> findSaleItems(Connection conn, Integer saleId) throws SQLException {
        List<SaleItem> items = new ArrayList<>();
        String sql = "SELECT * FROM sale_items WHERE sale_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, saleId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) items.add(mapRowToSaleItem(rs));
            }
        }
        return items;
    }
    
    private Sale mapRowToSale(ResultSet rs) throws SQLException {
        Sale sale = new Sale();
        sale.setId(rs.getInt("id"));
        sale.setInvoiceNumber(rs.getString("invoice_number"));
        sale.setUserId(rs.getInt("user_id"));
        sale.setSubtotal(rs.getBigDecimal("subtotal"));
        sale.setTax(rs.getBigDecimal("tax"));
        sale.setDiscount(rs.getBigDecimal("discount"));
        sale.setTotal(rs.getBigDecimal("total"));
        sale.setPaymentMethod(rs.getString("payment_method"));
        sale.setPaymentReference(rs.getString("payment_reference"));
        sale.setSaleTime(rs.getTimestamp("sale_time"));
        sale.setStatus(rs.getString("status"));
        
        try { sale.setCashierName(rs.getString("cashier_name")); } catch (SQLException e) {}
        try { sale.setAmountPaid(rs.getBigDecimal("amount_paid")); } catch (SQLException e) {}
        try { sale.setChange(rs.getBigDecimal("change_amount")); } catch (SQLException e) {}
        
        return sale;
    }
    
    private SaleItem mapRowToSaleItem(ResultSet rs) throws SQLException {
        SaleItem item = new SaleItem();
        item.setId(rs.getInt("id"));
        item.setSaleId(rs.getInt("sale_id"));
        item.setProductId(rs.getInt("product_id"));
        item.setProductName(rs.getString("product_name"));
        item.setQuantity(rs.getInt("quantity"));
        item.setUnitPrice(rs.getBigDecimal("unit_price"));
        item.setTotalPrice(rs.getBigDecimal("total_price"));
        item.setSugarLevel(rs.getString("sugar_level"));
        
        try { item.setSize(rs.getString("size")); } catch (SQLException e) { item.setSize("M"); }
        try { item.setIceLevel(rs.getString("ice_level")); } catch (SQLException e) { item.setIceLevel("Normal"); }
        
        return item;
    }
}