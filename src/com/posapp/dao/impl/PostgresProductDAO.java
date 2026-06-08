package com.posapp.dao.impl;

import com.posapp.dao.ProductDAO;
import com.posapp.model.Product;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

public class PostgresProductDAO implements ProductDAO {
    
    private final DataSource dataSource;
    
    public PostgresProductDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }
    
    @Override
    public Optional<Product> findById(Integer id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding product by ID: " + e.getMessage());
        }
        return Optional.empty();
    }
    
    @Override
    public Optional<Product> findByBarcode(String barcode) {
        String sql = "SELECT * FROM products WHERE barcode = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, barcode);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding product by barcode: " + e.getMessage());
        }
        return Optional.empty();
    }
    
    @Override
    public List<Product> findAll() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY name";
        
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
    public List<Product> findActive() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE is_active = true ORDER BY name";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding active products: " + e.getMessage());
        }
        return products;
    }
    
    @Override
    public List<Product> searchByName(String keyword) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products " +
                     "WHERE name ILIKE ? AND is_active = true " +
                     "ORDER BY name";
        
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
    public List<Product> findByCategory(Integer categoryId) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products " +
                     "WHERE category_id = ? AND is_active = true " +
                     "ORDER BY name";
        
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
    public List<Product> findLowStock() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products " +
                     "WHERE stock <= min_stock AND is_active = true " +
                     "ORDER BY stock ASC";
        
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
    public List<Product> findOutOfStock() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products " +
                     "WHERE stock = 0 AND is_active = true " +
                     "ORDER BY name";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding out of stock products: " + e.getMessage());
        }
        return products;
    }
    
    @Override
    public Product save(Product product) {
        String sql = "INSERT INTO products (name, barcode, image_path, price, cost, stock, min_stock, category_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getBarcode());
            if (product.getImagePath() != null) {
                stmt.setString(3, product.getImagePath());
            } else {
                stmt.setNull(3, Types.VARCHAR);
            }
            stmt.setBigDecimal(4, product.getPrice());
            stmt.setBigDecimal(5, product.getCost());
            stmt.setInt(6, product.getStock());
            stmt.setInt(7, product.getMinStock());
            
            if (product.getCategoryId() != null) {
                stmt.setInt(8, product.getCategoryId());
            } else {
                stmt.setNull(8, Types.INTEGER);
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    product.setId(rs.getInt("id"));
                }
            }
            
            System.out.println("Product saved: " + product.getName());
            return product;
            
        } catch (SQLException e) {
            System.err.println("Error saving product: " + e.getMessage());
            throw new RuntimeException("Failed to save product", e);
        }
    }
    
    @Override
    public void update(Product product) {
        String sql = "UPDATE products SET name=?, barcode=?, image_path=?, price=?, cost=?, " +
                     "stock=?, min_stock=?, category_id=?, is_active=?, " +
                     "version = version + 1, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE id = ? AND version = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getBarcode());
            if (product.getImagePath() != null) {
                stmt.setString(3, product.getImagePath());
            } else {
                stmt.setNull(3, Types.VARCHAR);
            }
            stmt.setBigDecimal(4, product.getPrice());
            stmt.setBigDecimal(5, product.getCost());
            stmt.setInt(6, product.getStock());
            stmt.setInt(7, product.getMinStock());
            
            if (product.getCategoryId() != null) {
                stmt.setInt(8, product.getCategoryId());
            } else {
                stmt.setNull(8, Types.INTEGER);
            }
            
            stmt.setBoolean(9, product.isActive());
            stmt.setInt(10, product.getId());
            stmt.setInt(11, product.getVersion());
            
            int rowsUpdated = stmt.executeUpdate();
            
            if (rowsUpdated == 0) {
                throw new SQLException("Update conflict! Product was modified by another user.");
            }
            
            System.out.println("Product updated: " + product.getName());
            
        } catch (SQLException e) {
            System.err.println("Error updating product: " + e.getMessage());
        }
    }
    
    @Override
    public void updateStock(Integer productId, int newStock) {
        String sql = "UPDATE products SET stock=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, newStock);
            stmt.setInt(2, productId);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error updating stock: " + e.getMessage());
        }
    }
    
    @Override
    public void deactivate(Integer productId) throws SQLException {
        String sql = "UPDATE products SET is_active=false WHERE id=?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, productId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Product not found with id: " + productId);
            }
            
        } catch (SQLException e) {
            System.err.println("Error deactivating product: " + e.getMessage());
            throw e;
        }
    }
    
    @Override
    public void activate(Integer productId) throws SQLException {
        String sql = "UPDATE products SET is_active=true WHERE id=?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, productId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Product not found with id: " + productId);
            }
            
        } catch (SQLException e) {
            System.err.println("Error activating product: " + e.getMessage());
            throw e;
        }
    }
    
    @Override
    public void delete(Integer productId) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, productId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Product not found with id: " + productId);
            }
            
        } catch (SQLException e) {
            System.err.println("Error deleting product: " + e.getMessage());
            throw e;
        }
    }
    
    @Override
    public int countActive() {
        String sql = "SELECT COUNT(*) FROM products WHERE is_active = true";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting active products: " + e.getMessage());
        }
        return 0;
    }
    
    @Override
    public BigDecimal getInventoryValue() {
        String sql = "SELECT COALESCE(SUM(cost * stock), 0) FROM products WHERE is_active = true";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting inventory value: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }
    
    private Product mapRowToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setBarcode(rs.getString("barcode"));
        product.setImagePath(rs.getString("image_path"));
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