package com.posapp.dao.impl;

import com.posapp.dao.ProductDAO;
import com.posapp.model.Product;
<<<<<<< HEAD

=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
<<<<<<< HEAD

/**
 * PostgreSQL implementation of ProductDAO.
 * 
 * WHY THIS EXISTS:
 * Handles all product-related database operations for the café menu.
 * Products are the items that appear on the POS screen for baristas to sell.
 * 
 * KEY FEATURES:
 * - Search by name (for the POS search box)
 * - Filter by category (Cold Drinks, Hot Drinks, Frappe, Soda)
 * - Stock management (low stock alerts, inventory updates)
 * - Optimistic locking (version field prevents concurrent update conflicts)
 * 
 * DATABASE: Supabase PostgreSQL
 * 
 * @author POS Team
 */
public class PostgresProductDAO implements ProductDAO {
    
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
=======
import javax.sql.DataSource;

/**
 * PostgreSQL implementation of ProductDAO.
 * Uses HikariCP connection pool from AppContext.
 */
public class PostgresProductDAO implements ProductDAO {
    
    private final DataSource dataSource;
    
    public PostgresProductDAO(DataSource dataSource) {
        this.dataSource = dataSource;
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
    }
    
    @Override
    public Optional<Product> findById(Integer id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding product by ID: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
        }
        
=======
        }
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        return Optional.empty();
    }
    
    @Override
    public Optional<Product> findByBarcode(String barcode) {
        String sql = "SELECT * FROM products WHERE barcode = ?";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, barcode);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding product by barcode: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
        }
        
=======
        }
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        return Optional.empty();
    }
    
    @Override
    public List<Product> findAll() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY name";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all products: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
        }
        
=======
        }
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        return products;
    }
    
    @Override
    public List<Product> findActive() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE is_active = true ORDER BY name";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding active products: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
        }
        
=======
        }
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        return products;
    }
    
    @Override
    public List<Product> searchByName(String keyword) {
        List<Product> products = new ArrayList<>();
<<<<<<< HEAD
        // ILIKE = case-insensitive search in PostgreSQL
        // %keyword% = contains the keyword anywhere in the name
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        String sql = "SELECT * FROM products " +
                     "WHERE name ILIKE ? AND is_active = true " +
                     "ORDER BY name";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Add % wildcards around the keyword for partial matching
=======
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            stmt.setString(1, "%" + keyword + "%");
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching products: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
        }
        
=======
        }
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        return products;
    }
    
    @Override
    public List<Product> findByCategory(Integer categoryId) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products " +
                     "WHERE category_id = ? AND is_active = true " +
                     "ORDER BY name";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, categoryId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding products by category: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
        }
        
=======
        }
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        return products;
    }
    
    @Override
    public List<Product> findLowStock() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products " +
                     "WHERE stock <= min_stock AND is_active = true " +
                     "ORDER BY stock ASC";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding low stock products: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
        }
        
=======
        }
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        return products;
    }
    
    @Override
    public List<Product> findOutOfStock() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products " +
                     "WHERE stock = 0 AND is_active = true " +
                     "ORDER BY name";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding out of stock products: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
        }
        
=======
        }
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        return products;
    }
    
    @Override
    public Product save(Product product) {
        String sql = "INSERT INTO products (name, barcode, price, cost, stock, min_stock, category_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getBarcode());
            stmt.setBigDecimal(3, product.getPrice());
            stmt.setBigDecimal(4, product.getCost());
            stmt.setInt(5, product.getStock());
            stmt.setInt(6, product.getMinStock());
            
            if (product.getCategoryId() != null) {
                stmt.setInt(7, product.getCategoryId());
            } else {
                stmt.setNull(7, Types.INTEGER);
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    product.setId(rs.getInt("id"));
                }
            }
            
            System.out.println("✅ Product saved: " + product.getName());
            return product;
            
        } catch (SQLException e) {
            System.err.println("Error saving product: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            throw new RuntimeException("Failed to save product", e);
        }
    }
    
    @Override
    public void update(Product product) {
<<<<<<< HEAD
        // Optimistic locking: version must match, and we increment it
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        String sql = "UPDATE products SET name=?, barcode=?, price=?, cost=?, " +
                     "stock=?, min_stock=?, category_id=?, is_active=?, " +
                     "version = version + 1, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE id = ? AND version = ?";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getBarcode());
            stmt.setBigDecimal(3, product.getPrice());
            stmt.setBigDecimal(4, product.getCost());
            stmt.setInt(5, product.getStock());
            stmt.setInt(6, product.getMinStock());
            
            if (product.getCategoryId() != null) {
                stmt.setInt(7, product.getCategoryId());
            } else {
                stmt.setNull(7, Types.INTEGER);
            }
            
            stmt.setBoolean(8, product.isActive());
            stmt.setInt(9, product.getId());
<<<<<<< HEAD
            stmt.setInt(10, product.getVersion());  // Optimistic locking check
=======
            stmt.setInt(10, product.getVersion());
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            
            int rowsUpdated = stmt.executeUpdate();
            
            if (rowsUpdated == 0) {
                throw new SQLException(
<<<<<<< HEAD
                    "⚠️ Update conflict! Product was modified by another user. " +
                    "Please refresh and try again. (Product: " + product.getName() + ")"
=======
                    "Update conflict! Product was modified by another user."
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
                );
            }
            
            System.out.println("✅ Product updated: " + product.getName());
            
        } catch (SQLException e) {
            System.err.println("Error updating product: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
            throw new RuntimeException("Failed to update product", e);
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        }
    }
    
    @Override
    public void updateStock(Integer productId, int newStock) {
        String sql = "UPDATE products SET stock=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, newStock);
            stmt.setInt(2, productId);
            stmt.executeUpdate();
            
<<<<<<< HEAD
            System.out.println("✅ Stock updated for product ID " + productId + ": " + newStock);
            
        } catch (SQLException e) {
            System.err.println("Error updating stock: " + e.getMessage());
            e.printStackTrace();
=======
        } catch (SQLException e) {
            System.err.println("Error updating stock: " + e.getMessage());
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        }
    }
    
    @Override
    public void deactivate(Integer productId) {
        String sql = "UPDATE products SET is_active=false WHERE id=?";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, productId);
            stmt.executeUpdate();
<<<<<<< HEAD
            System.out.println("✅ Product deactivated: " + productId);
            
        } catch (SQLException e) {
            System.err.println("Error deactivating product: " + e.getMessage());
            e.printStackTrace();
=======
            
        } catch (SQLException e) {
            System.err.println("Error deactivating product: " + e.getMessage());
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        }
    }
    
    @Override
    public void activate(Integer productId) {
        String sql = "UPDATE products SET is_active=true WHERE id=?";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, productId);
            stmt.executeUpdate();
<<<<<<< HEAD
            System.out.println("✅ Product activated: " + productId);
            
        } catch (SQLException e) {
            System.err.println("Error activating product: " + e.getMessage());
            e.printStackTrace();
=======
            
        } catch (SQLException e) {
            System.err.println("Error activating product: " + e.getMessage());
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        }
    }
    
    @Override
    public int countActive() {
        String sql = "SELECT COUNT(*) FROM products WHERE is_active = true";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting active products: " + e.getMessage());
        }
<<<<<<< HEAD
        
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        return 0;
    }
    
    @Override
    public BigDecimal getInventoryValue() {
        String sql = "SELECT COALESCE(SUM(cost * stock), 0) FROM products WHERE is_active = true";
<<<<<<< HEAD
        // COALESCE returns 0 if SUM is NULL (no products)
        
        try (Connection conn = getConnection();
=======
        
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting inventory value: " + e.getMessage());
        }
<<<<<<< HEAD
        
        return BigDecimal.ZERO;
    }
    
    /**
     * Maps a database row to a Product object.
     */
=======
        return BigDecimal.ZERO;
    }
    
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
    private Product mapRowToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setBarcode(rs.getString("barcode"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setCost(rs.getBigDecimal("cost"));
        product.setStock(rs.getInt("stock"));
        product.setMinStock(rs.getInt("min_stock"));
        
        int categoryId = rs.getInt("category_id");
        if (!rs.wasNull()) {
            product.setCategoryId(categoryId);
        }
        
        product.setActive(rs.getBoolean("is_active"));
        product.setVersion(rs.getInt("version"));
        product.setCreatedAt(rs.getTimestamp("created_at"));
        product.setUpdatedAt(rs.getTimestamp("updated_at"));
        return product;
    }
}