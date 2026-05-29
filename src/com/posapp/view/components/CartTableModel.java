package com.posapp.view.components;

import com.posapp.model.Sale;
import com.posapp.model.SaleItem;
import com.posapp.util.CurrencyUtil;

import javax.swing.table.AbstractTableModel;

public class CartTableModel extends AbstractTableModel {
    
    private final String[] columnNames = {"Product", "Qty", "Unit Price", "Total"};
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
        
        switch (columnIndex) {
            case 0:
                return item.getProductName();
            case 1:
                return item.getQuantity();
            case 2:
                return CurrencyUtil.format(item.getUnitPrice());
            case 3:
                return CurrencyUtil.format(item.getTotalPrice());
            default:
                return "";
        }
    }
    
    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 0: return String.class;
            case 1: return Integer.class;
            case 2: return String.class;
            case 3: return String.class;
            default: return Object.class;
        }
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