package com.posapp.view.components;

import com.posapp.model.Sale;
import com.posapp.model.SaleItem;
import com.posapp.util.CurrencyUtil;
import javax.swing.table.AbstractTableModel;

public class CartTableModel extends AbstractTableModel {
    
    private final String[] columnNames = {"Product", "Size", "Qty", "Unit Price", "Total"};
    private Sale sale;
    
    public CartTableModel(Sale sale) {
        this.sale = sale;
    }
    
    public void setSale(Sale sale) {
        this.sale = sale;
    }
    
    @Override
    public int getRowCount() {
        if (sale == null || sale.getItems() == null) {
            return 0;
        }
        return sale.getItems().size();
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
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (sale == null || sale.getItems() == null || 
            rowIndex >= sale.getItems().size()) {
            return "";
        }
        
        SaleItem item = sale.getItems().get(rowIndex);
        
        return switch (columnIndex) {
            case 0 -> item.getDisplayName();
            case 1 -> item.getSize();
            case 2 -> item.getQuantity();
            case 3 -> CurrencyUtil.format(item.getAdjustedUnitPrice());
            case 4 -> CurrencyUtil.format(item.getTotalPrice());
            default -> "";
        };
    }
    
    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 0 -> String.class;
            case 1 -> String.class;
            case 2 -> Integer.class;
            case 3 -> String.class;
            case 4 -> String.class;
            default -> Object.class;
        };
    }
    
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }
    
    public SaleItem getItemAt(int rowIndex) {
        if (sale != null && sale.getItems() != null && 
            rowIndex >= 0 && rowIndex < sale.getItems().size()) {
            return sale.getItems().get(rowIndex);
        }
        return null;
    }
}