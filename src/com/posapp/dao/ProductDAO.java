package com.posapp.dao;

import com.posapp.model.Product;
import java.util.List;

/**
 * Data Access Object for the 'products' table.
 * 
 * This INTERFACE defines WHAT product operations exist.
 * Implementation handles HOW with PostgreSQL.
 * 
 * Analogy: Café Menu Board
 * - Interface = What drinks you can ask for
 * - Implementation = How the barista actually makes them
 */
public interface ProductDAO {

    /**
     * Searches for drinks by name (case-insensitive partial match).
     * "lat" would match "Hot Latte" and "Ice Matcha Latte".
     * Used in POS panel search bar.
     */
    List<Product> searchByName(String keyword);

    /**
     * Finds a single drink by its database ID.
     */
    Product findById(int id);

    /**
     * Finds a drink by its barcode.
     * Used for barcode scanner support.
     */
    Product findByBarcode(String barcode);

    /**
     * Returns all drinks in a specific category.
     * Used when user clicks a category filter.
     */
    List<Product> findByCategory(int categoryId);

    /**
     * Returns ALL active drinks in the menu.
     */
    List<Product> findAll();

    /**
     * Returns drinks where stock is below min_stock.
     * Used for low stock alerts.
     */
    List<Product> findLowStock();

    /**
     * Saves a product (creates new or updates existing).
     * If product.getId() == 0 → INSERT new
     * If product.getId() > 0  → UPDATE existing
     */
    boolean save(Product product);

    /**
     * Soft-deletes a product by setting is_active = false.
     * Does NOT actually delete the row (preserves sales history).
     */
    boolean delete(int id);

    /**
     * Updates the stock quantity for a product.
     * Positive = restock, Negative = sold.
     * Used automatically by the sales trigger, 
     * and manually by inventory adjustments.
     */
    boolean updateStock(int productId, int quantityChange);
}