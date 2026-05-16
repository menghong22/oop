package com.posapp.view.components;

import com.posapp.model.Product;
import com.posapp.util.CurrencyUtil;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Table model for the product list in Inventory Panel.
 * 
 * WHY THIS EXISTS:
 * The inventory screen needs to display all products in a table.
 * This model connects the List<Product> data to the JTable view.
 * 
 * COLUMNS:
 * 1. ID - Product ID number
 * 2. Name - Product name
 * 3. Price - Selling price
 * 4. Stock - Current quantity
 * 5. Category - Category ID (we show the number for now)
 * 6. Status - Active/Inactive
 * 
 * @author POS Team
 */
public class ProductTableModel extends AbstractTableModel {
    
    private final String[] columnNames = {"ID", "Name", "Price", "Stock", "Category", "Status"};
    private List<Product> products;
    
    /**
     * Constructor with empty product list.
     */
    public ProductTableModel() {
        this.products = new ArrayList<>();
    }
    
    /**
     * Constructor with initial product list.
     */
    public ProductTableModel(List<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
    }
    
    /**
     * Replaces the entire product list.
     */
    public void setProducts(List<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
        fireTableDataChanged();
    }
    
    /**
     * Gets a product by its row index.
     */
    public Product getProductAt(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < products.size()) {
            return products.get(rowIndex);
        }
        return null;
    }
    
    /**
     * Adds a product to the list.
     */
    public void addProduct(Product product) {
        products.add(product);
        fireTableRowsInserted(products.size() - 1, products.size() - 1);
    }
    
    /**
     * Updates a product in the list.
     */
    public void updateProduct(int rowIndex, Product product) {
        if (rowIndex >= 0 && rowIndex < products.size()) {
            products.set(rowIndex, product);
            fireTableRowsUpdated(rowIndex, rowIndex);
        }
    }
    
    /**
     * Removes a product from the list.
     */
    public void removeProduct(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < products.size()) {
            products.remove(rowIndex);
            fireTableRowsDeleted(rowIndex, rowIndex);
        }
    }
    
    @Override
    public int getRowCount() {
        return products.size();
    }
    
    @Override
    public int getColumnCount() {
        return columnNames.length;
    }
    
    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }
    
    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 0: return Integer.class;   // ID
            case 1: return String.class;    // Name
            case 2: return String.class;    // Price (formatted)
            case 3: return Integer.class;   // Stock
            case 4: return String.class;    // Category
            case 5: return String.class;    // Status
            default: return Object.class;
        }
    }
    
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex < 0 || rowIndex >= products.size()) {
            return null;
        }
        
        Product product = products.get(rowIndex);
        
        switch (columnIndex) {
            case 0: return product.getId();
            case 1: return product.getName();
            case 2: return CurrencyUtil.format(product.getPrice());
            case 3: return product.getStock();
            case 4: 
                // Show category ID (we could look up the name later)
                return product.getCategoryId() != null ? 
                    "Cat #" + product.getCategoryId() : "None";
            case 5: return product.isActive() ? "✅ Active" : "❌ Inactive";
            default: return null;
        }
    }
    
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false; // No direct cell editing
    }
}