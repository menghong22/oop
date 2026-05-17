package com.posapp.dao.impl;

import com.posapp.dao.ProductDAO;
import com.posapp.model.Product;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PostgreSQL implementation of ProductDAO.
 * Contains ALL SQL queries for the 'products' table.
 */
public class PostgresProductDAO implements ProductDAO {

    private final DataSource dataSource;

    public PostgresProductDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Product> searchByName(String keyword) {
        String sql = "SELECT * FROM products " +
                     "WHERE name ILIKE ? AND is_active = true " +
                     "ORDER BY name";

        List<Product> products = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + keyword + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching products: " + e.getMessage());
        }
        return products;
    }

    @Override
    public Product findById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToProduct(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding product by id: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Product findByBarcode(String barcode) {
        String sql = "SELECT * FROM products WHERE barcode = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, barcode);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToProduct(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding product by barcode: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Product> findByCategory(int categoryId) {
        String sql = "SELECT * FROM products " +
                     "WHERE category_id = ? AND is_active = true " +
                     "ORDER BY name";

        List<Product> products = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, categoryId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding products by category: " + e.getMessage());
        }
        return products;
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT * FROM products WHERE is_active = true ORDER BY name";

        List<Product> products = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all products: " + e.getMessage());
        }
        return products;
    }

    @Override
    public List<Product> findLowStock() {
        String sql = "SELECT * FROM products " +
                     "WHERE stock <= min_stock AND is_active = true " +
                     "ORDER BY stock ASC";

        List<Product> products = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding low stock products: " + e.getMessage());
        }
        return products;
    }

    @Override
    public boolean save(Product product) {
        if (product.getId() == 0) {
            return insert(product);
        } else {
            return update(product);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "UPDATE products SET is_active = false WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting product: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateStock(int productId, int quantityChange) {
        String sql = "UPDATE products SET stock = stock + ? " +
                     "WHERE id = ? AND stock + ? >= 0";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantityChange);
            stmt.setInt(2, productId);
            stmt.setInt(3, quantityChange);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating stock: " + e.getMessage());
            return false;
        }
    }

    // ── Private Helpers ─────────────────────────────────────────

    private boolean insert(Product product) {
        String sql = "INSERT INTO products (name, barcode, price, cost, stock, " +
                     "min_stock, category_id, is_active, image_path) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getName());
            stmt.setString(2, product.getBarcode());
            stmt.setBigDecimal(3, product.getPrice());
            stmt.setBigDecimal(4, product.getCost() != null ? product.getCost() : BigDecimal.ZERO);
            stmt.setInt(5, product.getStock());
            stmt.setInt(6, product.getMinStock());
            stmt.setInt(7, product.getCategoryId());
            stmt.setBoolean(8, product.isActive());
            stmt.setString(9, product.getImagePath());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error inserting product: " + e.getMessage());
            return false;
        }
    }

    private boolean update(Product product) {
        String sql = "UPDATE products SET name = ?, barcode = ?, price = ?, " +
                     "cost = ?, stock = ?, min_stock = ?, category_id = ?, " +
                     "is_active = ?, image_path = ? " +
                     "WHERE id = ? AND version = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getName());
            stmt.setString(2, product.getBarcode());
            stmt.setBigDecimal(3, product.getPrice());
            stmt.setBigDecimal(4, product.getCost() != null ? product.getCost() : BigDecimal.ZERO);
            stmt.setInt(5, product.getStock());
            stmt.setInt(6, product.getMinStock());
            stmt.setInt(7, product.getCategoryId());
            stmt.setBoolean(8, product.isActive());
            stmt.setString(9, product.getImagePath());
            stmt.setInt(10, product.getId());
            stmt.setInt(11, product.getVersion());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating product: " + e.getMessage());
            return false;
        }
    }

    /**
     * Maps a database row to a Product object.
     */
    private Product mapRowToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setBarcode(rs.getString("barcode"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setCost(rs.getBigDecimal("cost"));
        product.setStock(rs.getInt("stock"));
        product.setMinStock(rs.getInt("min_stock"));
        product.setCategoryId(rs.getInt("category_id"));
        product.setActive(rs.getBoolean("is_active"));
        product.setVersion(rs.getInt("version"));
        product.setCreatedAt(rs.getTimestamp("created_at"));
        product.setUpdatedAt(rs.getTimestamp("updated_at"));
        product.setImagePath(rs.getString("image_path"));
        return product;
    }
}