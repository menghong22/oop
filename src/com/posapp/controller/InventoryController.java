package com.posapp.controller;

import com.posapp.dao.ProductDAO;
import com.posapp.model.Product;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class InventoryController {
    
    private final ProductDAO productDAO;
    
    public InventoryController(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }
    
    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }
    
    public List<Product> getActiveProducts() {
        return productDAO.findActive();
    }
    
    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getActiveProducts();
        }
        return productDAO.searchByName(keyword.trim());
    }
    
    public List<Product> getProductsByCategory(Integer categoryId) {
        return productDAO.findByCategory(categoryId);
    }
    
    public Product getProductById(Integer id) {
        return productDAO.findById(id).orElse(null);
    }
    
    public Product getProductByBarcode(String barcode) {
        return productDAO.findByBarcode(barcode).orElse(null);
    }
    
    public List<Product> getLowStockProducts() {
        return productDAO.findLowStock();
    }
    
    public List<Product> getOutOfStockProducts() {
        return productDAO.findOutOfStock();
    }
    
    public void updateStock(Integer productId, int newStock) {
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative!");
        }
        productDAO.updateStock(productId, newStock);
    }
    
    public void restockProduct(Integer productId, int quantityToAdd) {
        if (quantityToAdd <= 0) {
            throw new IllegalArgumentException("Restock quantity must be positive!");
        }
        Product product = getProductById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found!");
        }
        int newStock = product.getStock() + quantityToAdd;
        updateStock(productId, newStock);
    }
    
    public BigDecimal getInventoryValue() {
        return productDAO.getInventoryValue();
    }
    
    public Product addProduct(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty!");
        }
        if (product.getPrice() == null || 
            product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than $0.00!");
        }
        if (product.getStock() < 0) {
            throw new IllegalArgumentException("Stock cannot be negative!");
        }
        product.setActive(true);
        if (product.getCost() == null || product.getCost().compareTo(BigDecimal.ZERO) == 0) {
            product.setCost(product.getPrice().multiply(new BigDecimal("0.50"))
                .setScale(2, java.math.RoundingMode.HALF_UP));
        }
        return productDAO.save(product);
    }
    
    public void updateProduct(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty!");
        }
        if (product.getPrice() == null || 
            product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than $0.00!");
        }
        productDAO.update(product);
    }
    
    public void deleteProduct(Integer productId) throws SQLException {
        Product product = getProductById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found!");
        }
        productDAO.delete(productId);
    }
    
    public void removeProduct(Integer productId) throws SQLException {
        Product product = getProductById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found!");
        }
        productDAO.deactivate(productId);
    }
    
    public void restoreProduct(Integer productId) throws SQLException {
        Product product = getProductById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found!");
        }
        productDAO.activate(productId);
    }
    
    public int getActiveProductCount() {
        return productDAO.countActive();
    }
    
    public int getLowStockCount() {
        return getLowStockProducts().size();
    }
}