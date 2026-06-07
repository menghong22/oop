package com.posapp.view.components;

import com.posapp.model.Product;
import com.posapp.util.CurrencyUtil;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;

public class ProductTableModel extends AbstractTableModel {
    
private final String[] columnNames = {"ID", "Image", "Name", "Price", "Stock", "Category", "Status"};
    private List<Product> products;
    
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
        switch (columnIndex) {
            case 0: return Integer.class;   
            case 1: return Icon.class;      
            case 2: return String.class;    
            case 3: return String.class;    
            case 4: return Integer.class;   
            case 5: return String.class;    
            case 6: return String.class;    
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

    private Icon loadProductIcon(Product product) {
        String imagePath = product.getImagePath();
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return null;
        }

        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            return null;
        }

        ImageIcon icon = new ImageIcon(imagePath);
        Image image = icon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
        return new ImageIcon(image);
    }
}