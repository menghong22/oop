package com.posapp.view.components;

import com.posapp.model.Product;
import com.posapp.model.Category;
import com.posapp.util.CurrencyUtil;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class ProductTableModel extends AbstractTableModel {
    
private final String[] columnNames = {"ID", "Name", "Price", "Stock", "Category", "Status"};
    private List<Product> products;
    private java.util.Map<Integer, String> categoryNames = new java.util.HashMap<>();
    
    public ProductTableModel() {
        this.products = new ArrayList<>();
    }

    public ProductTableModel(List<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
    }
    
    public void setProducts(List<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
        fireTableDataChanged();
    }

    public void setCategoryNames(List<Category> categories) {
        categoryNames.clear();
        if (categories != null) {
            for (Category c : categories) {
                if (c != null && c.getId() != null) {
                    categoryNames.put(c.getId(), c.getName());
                }
            }
        }
        fireTableDataChanged();
    }
    
    public Product getProductAt(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < products.size()) {
            return products.get(rowIndex);
        }
        return null;
    }
    
    public void addProduct(Product product) {
        products.add(product);
        fireTableRowsInserted(products.size() - 1, products.size() - 1);
    }
    
    public void updateProduct(int rowIndex, Product product) {
        if (rowIndex >= 0 && rowIndex < products.size()) {
            products.set(rowIndex, product);
            fireTableRowsUpdated(rowIndex, rowIndex);
        }
    }
    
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
    return switch (columnIndex) {
        case 0 -> Integer.class;
        case 1 -> String.class;
        case 2 -> String.class;
        case 3 -> Integer.class;
        case 4 -> String.class;
        case 5 -> String.class;
        default -> Object.class;
    };
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex < 0 || rowIndex >= products.size()) {
            return null;
        }
        
        Product product = products.get(rowIndex);
        
        return switch (columnIndex) {
        case 0 -> product.getId();
        case 1 -> product.getName();
        case 2 -> CurrencyUtil.format(product.getPrice());
        case 3 -> product.getStock();
        case 4 -> {
            Integer cid = product.getCategoryId();
            if (cid == null) yield "None";
            String name = categoryNames.get(cid);
            yield name != null ? name : "Cat #" + cid;
        }
        case 5 -> product.isActive() ? "Active" : "Inactive";
        default -> null;
    }; // Show category ID (we could look up the name later)
    }
}