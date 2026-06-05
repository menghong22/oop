package com.posapp.dao;

import com.posapp.model.Product;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Product operations.
 * 
 * WHY THIS EXISTS:
 * Products are the items on the café menu. We need to:
 * - Search for products (by name, barcode, category)
 * - CRUD operations (Create, Read, Update, Delete)
 * - Stock management (update stock, find low stock)
 * 
 * All money-related fields use BigDecimal for precision.
 * 
 * DATABASE TABLE: products
 * 
 * @author POS Team
 */
public interface ProductDAO {
    
    /**
     * Finds a product by its ID.
     * 
     * @param id The product's primary key
     * @return Optional containing the Product if found
     * 
     * SQL: SELECT * FROM products WHERE id = ?
     */
    Optional<Product> findById(Integer id);
    
    /**
     * Finds a product by its barcode.
     * Used for barcode scanner integration.
     * 
     * @param barcode The barcode to scan for
     * @return Optional containing the Product if found
     * 
     * SQL: SELECT * FROM products WHERE barcode = ?
     */
    Optional<Product> findByBarcode(String barcode);
    
    /**
     * Returns ALL products (including inactive ones).
     * Used in admin/inventory management screens.
     * 
     * @return List of all products
     * 
     * SQL: SELECT * FROM products ORDER BY name
     */
    List<Product> findAll();
    
    /**
     * Returns only ACTIVE products.
     * Used in the POS sales screen (don't show discontinued items).
     * 
     * @return List of active products
     * 
     * SQL: SELECT * FROM products WHERE is_active = true ORDER BY name
     */
    List<Product> findActive();
    
    /**
     * Searches products by name (case-insensitive, partial match).
     * This is the MAIN search method used on the POS screen.
     * 
     * Examples:
     *   searchByName("latte")   → Hot Latte, Ice Vanilla Latte, Palm Latte
     *   searchByName("straw")   → Strawberry Frappe, Strawberry Soda, Matcha Strawberry
     * 
     * @param keyword The search term (partial name)
     * @return List of matching products (empty list if none)
     * 
     * SQL: SELECT * FROM products WHERE name ILIKE '%keyword%' AND is_active = true
     */
    List<Product> searchByName(String keyword);
    
    /**
     * Finds products by category.
     * Used for the category filter buttons on the POS screen.
     * 
     * @param categoryId The category to filter by
     * @return List of products in that category
     * 
     * SQL: SELECT * FROM products WHERE category_id = ? AND is_active = true
     */
    List<Product> findByCategory(Integer categoryId);
    
    /**
     * Finds products with low stock (at or below minimum stock level).
     * Used for inventory alerts: "⚠️ Low Stock: Hot Latte (3 remaining)"
     * 
     * @return List of products that need restocking
     * 
     * SQL: SELECT * FROM products WHERE stock <= min_stock AND is_active = true
     */
    List<Product> findLowStock();
    
    /**
     * Finds products that are completely out of stock.
     * 
     * @return List of sold-out products
     * 
     * SQL: SELECT * FROM products WHERE stock = 0 AND is_active = true
     */
    List<Product> findOutOfStock();
    
    /**
     * Saves a NEW product to the database.
     * 
     * @param product The product to save (without ID)
     * @return The saved product (with generated ID)
     * 
     * SQL: INSERT INTO products (name, barcode, image_path, price, cost, stock, min_stock, category_id) 
     *      VALUES (?, ?, ?, ?, ?, ?, ?, ?)
     */
    Product save(Product product);
    
    /**
     * Updates an EXISTING product.
     * Uses optimistic locking (version check) to prevent conflicts.
     * 
     * If two users try to update the same product simultaneously,
     * the second one will fail because the version number won't match.
     * 
     * @param product The product to update (with existing ID)
     * @throws RuntimeException if version conflict detected
     * 
     * SQL: UPDATE products SET name=?, price=?, cost=?, stock=?, min_stock=?, 
     *      category_id=?, is_active=?, version=version+1 
     *      WHERE id=? AND version=?
     */
    void update(Product product);
    
    /**
     * Updates only the stock quantity.
     * Used for quick stock adjustments.
     * 
     * @param productId The product to update
     * @param newStock The new stock quantity
     * 
     * SQL: UPDATE products SET stock=?, updated_at=CURRENT_TIMESTAMP WHERE id=?
     */
    void updateStock(Integer productId, int newStock);
    
    /**
     * Soft-deletes a product by setting is_active = false.
     * We never hard-delete because sales history references products.
     * 
     * @param productId The product to deactivate
     * 
     * SQL: UPDATE products SET is_active=false WHERE id=?
     */
    void deactivate(Integer productId);
    
    /**
     * Reactivates a previously deactivated product.
     * 
     * @param productId The product to reactivate
     * 
     * SQL: UPDATE products SET is_active=true WHERE id=?
     */
    void activate(Integer productId);
    
    /** 
     * Counts total active products.
     * Used for dashboard statistics.
     * 
     * @return Number of active products
     * 
     * SQL: SELECT COUNT(*) FROM products WHERE is_active = true
     */
    int countActive();
    
    /**
     * Gets the total value of all inventory (cost price × quantity).
     * Used for inventory valuation reports.
     * 
     * @return Total inventory value
     * 
     * SQL: SELECT SUM(cost * stock) FROM products WHERE is_active = true
     */
    BigDecimal getInventoryValue();
}