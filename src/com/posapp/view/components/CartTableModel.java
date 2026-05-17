package com.posapp.view.components;

import com.posapp.model.Sale;
import com.posapp.model.SaleItem;
import com.posapp.util.CurrencyUtil;

import javax.swing.table.AbstractTableModel;

/**
 * Table model for the shopping cart in the POS screen.
 * 
 * WHY THIS EXISTS:
 * JTable needs a TableModel to know what data to display.
 * This class connects the Sale (data) to the JTable (view).
 * 
 * When the sale changes (items added/removed), we call
 * fireTableDataChanged() and the table updates automatically.
 * 
 * @author POS Team
 */
public class CartTableModel extends AbstractTableModel {
    
    // Column names shown in the table header
    private final String[] columnNames = {"Product", "Qty", "Unit Price", "Total"};
    
    // The sale this table displays (the cart)
    private Sale sale;
    
    /**
     * Constructor - creates the model with a sale.
     * 
     * @param sale The current sale/cart to display
     */
    public CartTableModel(Sale sale) {
        this.sale = sale;
    }
    
    /**
     * Updates the sale this model displays.
     * Call this when the cart changes, then call fireTableDataChanged().
     * 
     * @param sale The updated sale
     */
    public void setSale(Sale sale) {
        this.sale = sale;
    }
    
    /**
     * Returns the number of rows in the table.
     * This equals the number of items in the cart.
     */
    @Override
    public int getRowCount() {
        if (sale == null || sale.getItems() == null) {
            return 0;
        }
        return sale.getItems().size();
    }
    
    /**
     * Returns the number of columns (4: Product, Qty, Price, Total).
     */
    @Override
    public int getColumnCount() {
        return columnNames.length;
    }
    
    /**
     * Returns the column header text.
     */
    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }
    
    /**
     * Returns the value for a specific cell.
     * Called by JTable whenever it needs to paint a cell.
     * 
     * @param rowIndex Which row (which cart item)
     * @param columnIndex Which column (0=name, 1=qty, 2=price, 3=total)
     * @return The value to display in that cell
     */
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (sale == null || sale.getItems() == null || 
            rowIndex >= sale.getItems().size()) {
            return "";
        }
        
        SaleItem item = sale.getItems().get(rowIndex);
        
        switch (columnIndex) {
            case 0: // Product Name
                return item.getProductName();
            case 1: // Quantity
                return item.getQuantity();
            case 2: // Unit Price
                return CurrencyUtil.format(item.getUnitPrice());
            case 3: // Total Price (quantity × unit price)
                return CurrencyUtil.format(item.getTotalPrice());
            default:
                return "";
        }
    }
    
    /**
     * Tells JTable what type of data is in each column.
     * This affects sorting and cell rendering.
     */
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
    
    /**
     * All cells are read-only (no editing directly in the table).
     * We use the +/- buttons instead for better control.
     */
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }
    
    /**
     * Gets a specific cart item by row index.
     * Useful when the user selects a row and clicks Remove.
     * 
     * @param rowIndex The selected row
     * @return The SaleItem at that row, or null
     */
    public SaleItem getItemAt(int rowIndex) {
        if (sale != null && sale.getItems() != null && 
            rowIndex >= 0 && rowIndex < sale.getItems().size()) {
            return sale.getItems().get(rowIndex);
        }
        return null;
    }
}