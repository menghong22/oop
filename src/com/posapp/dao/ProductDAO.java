package com.posapp.dao;

import com.posapp.model.Product;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ProductDAO {
    Optional<Product> findById(Integer id);
    Optional<Product> findByBarcode(String barcode);
    List<Product> findAll();
    List<Product> findActive();
    List<Product> searchByName(String keyword);
    List<Product> findByCategory(Integer categoryId);
    List<Product> findLowStock();
    List<Product> findOutOfStock();
    Product save(Product product);
    void update(Product product);
    void updateStock(Integer productId, int newStock);
    void delete(Integer productId) throws SQLException;
    void deactivate(Integer productId) throws SQLException;
    void activate(Integer productId) throws SQLException;
    int countActive();
    BigDecimal getInventoryValue();
}