package com.posapp.controller;

import com.posapp.dao.ProductDAO;
import com.posapp.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Controller for inventory/product management operations.
 * 
 * WHY THIS EXISTS:
 * The café menu needs constant maintenance:
 * - New drinks are added to the menu
 * - Prices change (inflation, promotions)
 * - Stock needs restocking
 * - Discontinued items need to be hidden
 * - Low stock alerts need monitoring
 * 
 * This controller handles ALL of that business logic.
 * It's used by the InventoryPanel (View) for the management screen.
 * 
 * BUSINESS RULES:
 * - Product names cannot be empty
 * - Prices cannot be negative
 * - Stock cannot go below 0
 * - Deleting is ALWAYS soft-delete (deactivate), never hard-delete
 * - Low stock = stock <= min_stock threshold
 * 
 * @author POS Team
 */
public class InventoryController {
    
    private final ProductDAO productDAO;
    
    /**
     * Constructor with dependency injection.
     * 
     * @param productDAO The ProductDAO implementation
     */
    public InventoryController(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }
    
    // ===== PRODUCT RETRIEVAL =====
    
    /**
     * Gets ALL products (including inactive ones).
     * Used in the admin inventory management screen.
     * 
     * @return List of all products
     */
    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }
    
    /**
     * Gets only ACTIVE products.
     * Used to populate the POS sales screen menu.
     * 
     * @return List of active products
     */
    public List<Product> getActiveProducts() {
        return productDAO.findActive();
    }
    
    /**
     * Searches for products by name.
     * Used by the search box on the POS screen.
     * 
     * @param keyword The search term
     * @return List of matching products
     */
    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getActiveProducts();
        }
        return productDAO.searchByName(keyword.trim());
    }
    
    /**
     * Gets products by category.
     * Used for the category filter buttons (Cold Drinks, Hot Drinks, etc.)
     * 
     * @param categoryId The category ID to filter by
     * @return List of products in that category
     */
    public List<Product> getProductsByCategory(Integer categoryId) {
        return productDAO.findByCategory(categoryId);
    }
    
    /**
     * Finds a product by its ID.
     * 
     * @param id The product ID
     * @return The product, or null if not found
     */
    public Product getProductById(Integer id) {
        return productDAO.findById(id).orElse(null);
    }
    
    /**
     * Finds a product by its barcode.
     * Used for barcode scanner integration.
     * 
     * @param barcode The barcode to scan
     * @return The product, or null if not found
     */
    public Product getProductByBarcode(String barcode) {
        return productDAO.findByBarcode(barcode).orElse(null);
    }
    
    // ===== STOCK MANAGEMENT =====
    
    /**
     * Gets products that are low on stock.
     * Used for the "Low Stock Alert" on the dashboard.
     * 
     * @return List of products needing restock
     */
    public List<Product> getLowStockProducts() {
        return productDAO.findLowStock();
    }
    
    /**
     * Gets products that are completely out of stock.
     * 
     * @return List of sold-out products
     */
    public List<Product> getOutOfStockProducts() {
        return productDAO.findOutOfStock();
    }
    
    /**
     * Updates the stock level for a product.
     * Used when restocking inventory.
     * 
     * @param productId The product to update
     * @param newStock The new stock quantity
     * @throws IllegalArgumentException if stock is negative
     */
    public void updateStock(Integer productId, int newStock) {
        // Validate: Stock cannot be negative
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative!");
        }
        
        productDAO.updateStock(productId, newStock);
        System.out.println("📦 Stock updated: Product #" + productId + 
                          " → " + newStock + " units");
    }
    
    /**
     * Adds stock to a product (restocking).
     * Convenience method — adds to existing stock instead of setting absolute value.
     * 
     * @param productId The product to restock
     * @param quantityToAdd How many units to add
     */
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
        
        System.out.println("📦 Restocked: " + product.getName() + 
                          " +" + quantityToAdd + " → " + newStock + " units");
    }
    
    /**
     * Gets the total value of all inventory.
     * Formula: sum of (cost × stock) for all active products.
     * 
     * @return Total inventory value
     */
    public BigDecimal getInventoryValue() {
        return productDAO.getInventoryValue();
    }
    
    // ===== PRODUCT CRUD =====
    
    /**
     * Adds a NEW product to the menu.
     * 
     * VALIDATION:
     * - Name cannot be empty
     * - Price must be positive
     * - Stock cannot be negative
     * 
     * @param product The product to add
     * @return The saved product with generated ID
     * @throws IllegalArgumentException if validation fails
     */
    public Product addProduct(Product product) {
        // Validate name
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty!");
        }
        
        // Validate price
        if (product.getPrice() == null || 
            product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than $0.00!");
        }
        
        // Validate stock
        if (product.getStock() < 0) {
            throw new IllegalArgumentException("Stock cannot be negative!");
        }
        
        // Set defaults for new products
        product.setActive(true);
        
        // If cost is not set, default to 50% of price
        if (product.getCost() == null || product.getCost().compareTo(BigDecimal.ZERO) == 0) {
            product.setCost(product.getPrice().multiply(new BigDecimal("0.50"))
                .setScale(2, java.math.RoundingMode.HALF_UP));
        }
        
        Product saved = productDAO.save(product);
        System.out.println("✅ New product added: " + saved.getName() + 
                          " | Price: $" + saved.getPrice());
        return saved;
    }
    
    /**
     * Updates an EXISTING product.
     * 
     * @param product The product with updated values
     * @throws IllegalArgumentException if validation fails
     */
    public void updateProduct(Product product) {
        // Validate name
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty!");
        }
        
        // Validate price
        if (product.getPrice() == null || 
            product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than $0.00!");
        }
        
        productDAO.update(product);
        System.out.println("✅ Product updated: " + product.getName());
    }
    
    /**
     * Removes a product from the menu (soft delete).
     * The product still exists in the database for sales history,
     * but won't appear on the POS screen.
     * 
     * @param productId The product to deactivate
     */
    public void removeProduct(Integer productId) {
        Product product = getProductById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found!");
        }
        
        productDAO.deactivate(productId);
        System.out.println("🗑️ Product deactivated: " + product.getName());
    }
    
    /**
     * Restores a previously removed product.
     * 
     * @param productId The product to reactivate
     */
    public void restoreProduct(Integer productId) {
        Product product = getProductById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found!");
        }
        
        productDAO.activate(productId);
        System.out.println("♻️ Product reactivated: " + product.getName());
    }
    
    // ===== STATISTICS =====
    
    /**
     * Gets the total number of active products on the menu.
     * 
     * @return Count of active products
     */
    public int getActiveProductCount() {
        return productDAO.countActive();
    }
    
    /**
     * Gets the number of products that are low on stock.
     * 
     * @return Count of low stock products
     */
    public int getLowStockCount() {
        return getLowStockProducts().size();
    }
}