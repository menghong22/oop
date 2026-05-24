package com.posapp.view.panels;

import com.posapp.AppContext;
import com.posapp.model.Product;
<<<<<<< HEAD
=======
import com.posapp.util.CurrencyUtil;
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
import com.posapp.util.SwingWorkerUtil;
import com.posapp.view.components.ProductTableModel;
import com.posapp.view.dialogs.AddProductDialog;
import com.posapp.view.dialogs.EditProductDialog;
<<<<<<< HEAD
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
=======

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4

/**
 * Inventory Panel - Product management screen.
 * 
 * WHY THIS EXISTS:
 * Managers need to maintain the café menu:
 * - View all products in a table
 * - Add new drinks to the menu
 * - Edit prices, stock levels, categories
 * - Activate/deactivate products (soft delete)
 * - Monitor low stock alerts
 * 
 * This panel provides all those functions in one screen.
 * 
 * @author POS Team
 */
public class InventoryPanel extends JPanel {
    
    private final AppContext context;
    
    // UI Components
    private JTable productTable;
    private ProductTableModel tableModel;
    private JTextField searchField;
    private JButton addButton;
    private JButton editButton;
    private JButton toggleButton;
    private JButton restockButton;
    private JButton refreshButton;
    private JLabel statusLabel;
    private JLabel lowStockAlertLabel;
    
    // Café colors
    private static final Color CAFE_BROWN = new Color(101, 67, 33);
    private static final Color CAFE_GREEN = new Color(76, 175, 80);
    private static final Color CAFE_RED = new Color(211, 47, 47);
    private static final Color CAFE_ORANGE = new Color(255, 152, 0);
    
    /**
     * Constructor - Builds the inventory management screen.
     */
    public InventoryPanel(AppContext context) {
        this.context = context;
        
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);
        
        // Build sections
        add(createToolbar(), BorderLayout.NORTH);
        add(createProductTable(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);
        
        // Load data
        refreshProductList();
        checkLowStock();
    }
    
    /**
     * Creates the toolbar with action buttons and search.
     */
    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(10, 10));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        
        // ===== TITLE =====
        JLabel titleLabel = new JLabel("📦 Inventory Management");
<<<<<<< HEAD
        titleLabel.setFont(new Font("Work Sans", Font.BOLD, 20));
=======
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        titleLabel.setForeground(CAFE_BROWN);
        toolbar.add(titleLabel, BorderLayout.NORTH);
        
        // ===== BUTTONS =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(Color.WHITE);
        
        addButton = new JButton("➕ Add Product");
<<<<<<< HEAD
        addButton.setFont(new Font("Work Sans", Font.BOLD, 13));
=======
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        addButton.setBackground(CAFE_GREEN);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> openAddProductDialog());
        
        editButton = new JButton("✏️ Edit");
<<<<<<< HEAD
        editButton.setFont(new Font("Work Sans", Font.PLAIN, 13));
=======
        editButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        editButton.setBackground(CAFE_BROWN);
        editButton.setForeground(Color.WHITE);
        editButton.setFocusPainted(false);
        editButton.addActionListener(e -> openEditProductDialog());
        
        toggleButton = new JButton("🔄 Toggle Active");
<<<<<<< HEAD
        toggleButton.setFont(new Font("Work Sans", Font.PLAIN, 13));
=======
        toggleButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        toggleButton.setBackground(CAFE_ORANGE);
        toggleButton.setForeground(Color.WHITE);
        toggleButton.setFocusPainted(false);
        toggleButton.addActionListener(e -> toggleProductStatus());
        
        restockButton = new JButton("📦 Restock");
<<<<<<< HEAD
        restockButton.setFont(new Font("Work Sans", Font.PLAIN, 13));
=======
        restockButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        restockButton.setBackground(CAFE_BROWN);
        restockButton.setForeground(Color.WHITE);
        restockButton.setFocusPainted(false);
        restockButton.addActionListener(e -> restockProduct());
        
        refreshButton = new JButton("🔄 Refresh");
<<<<<<< HEAD
        refreshButton.setFont(new Font("Work Sans", Font.PLAIN, 13));
=======
        refreshButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        refreshButton.addActionListener(e -> refreshProductList());
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(toggleButton);
        buttonPanel.add(restockButton);
        buttonPanel.add(refreshButton);
        
        // ===== SEARCH =====
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBackground(Color.WHITE);
        
        searchField = new JTextField();
<<<<<<< HEAD
        searchField.setFont(new Font("Work Sans", Font.PLAIN, 14));
=======
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        searchField.setPreferredSize(new Dimension(200, 35));
        searchField.putClientProperty("JTextField.placeholderText", "🔍 Search products...");
        searchField.addActionListener(e -> searchProducts());
        
        JButton searchButton = new JButton("🔍");
        searchButton.addActionListener(e -> searchProducts());
        
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        
        // Assemble toolbar
        JPanel bottomToolbar = new JPanel(new BorderLayout());
        bottomToolbar.setBackground(Color.WHITE);
        bottomToolbar.add(buttonPanel, BorderLayout.WEST);
        bottomToolbar.add(searchPanel, BorderLayout.EAST);
        
        toolbar.add(bottomToolbar, BorderLayout.CENTER);
        
        return toolbar;
    }
    
    /**
     * Creates the product table with scroll pane.
     */
    private JScrollPane createProductTable() {
        tableModel = new ProductTableModel();
        productTable = new JTable(tableModel);
<<<<<<< HEAD
        productTable.setFont(new Font("Work Sans", Font.PLAIN, 13));
        productTable.setRowHeight(30);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.getTableHeader().setFont(new Font("Work Sans", Font.BOLD, 12));
=======
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        productTable.setRowHeight(30);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        productTable.getTableHeader().setBackground(CAFE_BROWN);
        productTable.getTableHeader().setForeground(Color.WHITE);
        
        // Double-click to edit
        productTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openEditProductDialog();
                }
            }
        });
        
        // Column widths
        productTable.getColumnModel().getColumn(0).setPreferredWidth(40);   // ID
        productTable.getColumnModel().getColumn(1).setPreferredWidth(200);  // Name
        productTable.getColumnModel().getColumn(2).setPreferredWidth(80);   // Price
        productTable.getColumnModel().getColumn(3).setPreferredWidth(60);   // Stock
        productTable.getColumnModel().getColumn(4).setPreferredWidth(80);   // Category
        productTable.getColumnModel().getColumn(5).setPreferredWidth(80);   // Status
        
        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(CAFE_BROWN, 1),
            "Product List",
            TitledBorder.LEFT,
            TitledBorder.TOP,
<<<<<<< HEAD
            new Font("Work Sans", Font.BOLD, 13),
=======
            new Font("Segoe UI", Font.BOLD, 13),
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            CAFE_BROWN
        ));
        
        return scrollPane;
    }
    
    /**
     * Creates the status bar with alerts.
     */
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(Color.WHITE);
        statusBar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        statusLabel = new JLabel("Ready");
<<<<<<< HEAD
        statusLabel.setFont(new Font("Work Sans", Font.PLAIN, 12));
        statusLabel.setForeground(Color.GRAY);
        
        lowStockAlertLabel = new JLabel("");
        lowStockAlertLabel.setFont(new Font("Work Sans", Font.BOLD, 12));
=======
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(Color.GRAY);
        
        lowStockAlertLabel = new JLabel("");
        lowStockAlertLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        lowStockAlertLabel.setForeground(CAFE_RED);
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(lowStockAlertLabel, BorderLayout.EAST);
        
        return statusBar;
    }
    
    // ===== DATA OPERATIONS =====
    
    /**
     * Refreshes the product list from the database.
     */
    private void refreshProductList() {
        setStatus("Loading products...");
        
        SwingWorkerUtil.execute(
            () -> context.getInventoryController().getAllProducts(),
            products -> {
                tableModel.setProducts(products);
                setStatus(products.size() + " products loaded");
                checkLowStock();
            },
            error -> {
                setStatus("Error: " + error.getMessage());
                showError("Failed to load products: " + error.getMessage());
            }
        );
    }
    
    /**
     * Searches products by name.
     */
    private void searchProducts() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            refreshProductList();
            return;
        }
        
        SwingWorkerUtil.execute(
            () -> context.getInventoryController().searchProducts(keyword),
            products -> {
                tableModel.setProducts(products);
                setStatus("Found " + products.size() + " matching products");
            },
            error -> showError("Search failed: " + error.getMessage())
        );
    }
    
    /**
     * Checks for low stock products.
     */
    private void checkLowStock() {
        SwingWorkerUtil.execute(
            () -> context.getInventoryController().getLowStockProducts(),
            lowStockProducts -> {
                if (lowStockProducts.isEmpty()) {
                    lowStockAlertLabel.setText("");
                } else {
                    lowStockAlertLabel.setText("⚠️ " + lowStockProducts.size() + 
                        " product(s) low on stock!");
                }
            },
            error -> {} // Silent fail for stock check
        );
    }
    
    // ===== DIALOG OPERATIONS =====
    
    /**
     * Opens the Add Product dialog.
     */
    private void openAddProductDialog() {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        AddProductDialog dialog = new AddProductDialog(parent, context);
        dialog.setVisible(true);
        
        if (dialog.isProductAdded()) {
            refreshProductList();
            setStatus("Product added successfully");
        }
    }
    
    /**
     * Opens the Edit Product dialog for the selected product.
     */
    private void openEditProductDialog() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a product to edit!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Product selectedProduct = tableModel.getProductAt(selectedRow);
        
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        EditProductDialog dialog = new EditProductDialog(parent, context, selectedProduct);
        dialog.setVisible(true);
        
        if (dialog.isProductUpdated()) {
            refreshProductList();
            setStatus("Product updated successfully");
        }
    }
    
    /**
     * Toggles the active status of the selected product.
     */
    private void toggleProductStatus() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a product!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Product product = tableModel.getProductAt(selectedRow);
        String action = product.isActive() ? "deactivate" : "reactivate";
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to " + action + " \"" + product.getName() + "\"?",
            "Confirm " + action,
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (product.isActive()) {
                    context.getInventoryController().removeProduct(product.getId());
                } else {
                    context.getInventoryController().restoreProduct(product.getId());
                }
                refreshProductList();
                setStatus("Product " + action + "d: " + product.getName());
            } catch (Exception e) {
                showError("Failed to " + action + " product: " + e.getMessage());
            }
        }
    }
    
    /**
     * Opens a dialog to restock the selected product.
     */
    private void restockProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a product to restock!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Product product = tableModel.getProductAt(selectedRow);
        
        String input = JOptionPane.showInputDialog(this,
            "Enter quantity to add for \"" + product.getName() + "\":\n" +
            "Current stock: " + product.getStock(),
            "Restock Product",
            JOptionPane.QUESTION_MESSAGE);
        
        if (input != null && !input.trim().isEmpty()) {
            try {
                int quantity = Integer.parseInt(input.trim());
                if (quantity <= 0) {
                    showError("Quantity must be positive!");
                    return;
                }
                
                context.getInventoryController().restockProduct(product.getId(), quantity);
                refreshProductList();
                setStatus("Restocked " + product.getName() + " +" + quantity);
                
            } catch (NumberFormatException e) {
                showError("Please enter a valid number!");
            } catch (Exception e) {
                showError("Restock failed: " + e.getMessage());
            }
        }
    }
    
    // ===== HELPERS =====
    
    private void setStatus(String message) {
        statusLabel.setText(message);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}