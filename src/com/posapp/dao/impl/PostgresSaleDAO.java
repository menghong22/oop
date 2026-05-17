package com.posapp.dao.impl;

import com.posapp.dao.SaleDAO;
import com.posapp.model.Sale;
import com.posapp.model.SaleItem;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PostgreSQL implementation of SaleDAO.
 * Handles BOTH sales and sale_items tables.
 * Uses TRANSACTIONS for data integrity.
 */
public class PostgresSaleDAO implements SaleDAO {

    private final DataSource dataSource;

    public PostgresSaleDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Sale save(Sale sale) {
        String saleSql = "INSERT INTO sales (invoice_number, user_id, subtotal, " +
                         "tax, discount, total, payment_method, payment_reference) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String itemSql = "INSERT INTO sale_items (sale_id, product_id, product_name, " +
                         "quantity, unit_price, total_price) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);

            // Step 1: Insert the sale
            try (PreparedStatement saleStmt = conn.prepareStatement(saleSql,
                    PreparedStatement.RETURN_GENERATED_KEYS)) {

                saleStmt.setString(1, sale.getInvoiceNumber());
                saleStmt.setInt(2, sale.getUserId());
                saleStmt.setBigDecimal(3, sale.getSubtotal());
                saleStmt.setBigDecimal(4, sale.getTax());
                saleStmt.setBigDecimal(5, sale.getDiscount());
                saleStmt.setBigDecimal(6, sale.getTotal());
                saleStmt.setString(7, sale.getPaymentMethod());
                saleStmt.setString(8, sale.getPaymentReference());
                saleStmt.executeUpdate();

                // Get generated sale ID
                try (ResultSet keys = saleStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        sale.setId(keys.getInt(1));
                    }
                }
            }

            // Step 2: Insert each item
            try (PreparedStatement itemStmt = conn.prepareStatement(itemSql)) {
                for (SaleItem item : sale.getItems()) {
                    itemStmt.setInt(1, sale.getId());
                    itemStmt.setInt(2, item.getProductId());
                    itemStmt.setString(3, item.getProductName());
                    itemStmt.setInt(4, item.getQuantity());
                    itemStmt.setBigDecimal(5, item.getUnitPrice());
                    itemStmt.setBigDecimal(6, item.getTotalPrice());
                    itemStmt.executeUpdate();
                }
            }

            conn.commit();
            return sale;

        } catch (SQLException e) {
            System.err.println("Error saving sale: " + e.getMessage());
            return null;
        }
    }

    @Override
    public Sale findById(int id) {
        Sale sale = null;
        String saleSql = "SELECT * FROM sales WHERE id = ?";
        String itemsSql = "SELECT * FROM sale_items WHERE sale_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(saleSql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    sale = mapRowToSale(rs);
                }
            }

            if (sale != null) {
                try (PreparedStatement itemStmt = conn.prepareStatement(itemsSql)) {
                    itemStmt.setInt(1, id);
                    try (ResultSet rs = itemStmt.executeQuery()) {
                        List<SaleItem> items = new ArrayList<>();
                        while (rs.next()) {
                            items.add(mapRowToSaleItem(rs));
                        }
                        sale.setItems(items);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding sale: " + e.getMessage());
        }
        return sale;
    }

    @Override
    public List<Sale> findByDateRange(LocalDate from, LocalDate to) {
        String sql = "SELECT * FROM sales " +
                     "WHERE DATE(sale_time) BETWEEN ? AND ? " +
                     "AND status = 'completed' " +
                     "ORDER BY sale_time DESC";

        List<Sale> sales = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(from));
            stmt.setDate(2, Date.valueOf(to));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sales.add(mapRowToSale(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding sales by date: " + e.getMessage());
        }
        return sales;
    }

    @Override
    public List<Sale> findByUser(int userId) {
        String sql = "SELECT * FROM sales WHERE user_id = ? ORDER BY sale_time DESC";
        List<Sale> sales = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sales.add(mapRowToSale(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding sales by user: " + e.getMessage());
        }
        return sales;
    }

    @Override
    public List<Sale> findTodaySales() {
        String sql = "SELECT * FROM sales " +
                     "WHERE DATE(sale_time) = CURRENT_DATE " +
                     "AND status = 'completed' " +
                     "ORDER BY sale_time DESC";

        List<Sale> sales = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                sales.add(mapRowToSale(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding today's sales: " + e.getMessage());
        }
        return sales;
    }

    @Override
    public Map<String, Object> getDailySummary() {
        String sql = "SELECT COALESCE(COUNT(*), 0) as order_count, " +
                     "COALESCE(SUM(total), 0) as total_revenue, " +
                     "COALESCE(AVG(total), 0) as avg_order " +
                     "FROM sales " +
                     "WHERE DATE(sale_time) = CURRENT_DATE " +
                     "AND status = 'completed'";

        Map<String, Object> summary = new HashMap<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                summary.put("count", rs.getInt("order_count"));
                summary.put("total", rs.getBigDecimal("total_revenue"));
                summary.put("average", rs.getBigDecimal("avg_order"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting daily summary: " + e.getMessage());
        }
        return summary;
    }

    @Override
    public boolean refund(int saleId) {
        String sql = "UPDATE sales SET status = 'refunded' WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, saleId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error refunding sale: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Map<String, Object>> getTopSellingDrinks(LocalDate from, LocalDate to) {
        String sql = "SELECT si.product_name, " +
                     "SUM(si.quantity) as total_qty, " +
                     "SUM(si.total_price) as total_rev " +
                     "FROM sale_items si " +
                     "JOIN sales s ON si.sale_id = s.id " +
                     "WHERE DATE(s.sale_time) BETWEEN ? AND ? " +
                     "AND s.status = 'completed' " +
                     "GROUP BY si.product_name " +
                     "ORDER BY total_qty DESC " +
                     "LIMIT 10";

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(from));
            stmt.setDate(2, Date.valueOf(to));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("product_name", rs.getString("product_name"));
                    row.put("total_quantity", rs.getInt("total_qty"));
                    row.put("total_revenue", rs.getBigDecimal("total_rev"));
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting top drinks: " + e.getMessage());
        }
        return results;
    }

    // ── Private Mappers ─────────────────────────────────────────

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
        sale.setSaleTime(rs.getTimestamp("sale_time").toLocalDateTime());
        sale.setStatus(rs.getString("status"));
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
        return item;
    }
}