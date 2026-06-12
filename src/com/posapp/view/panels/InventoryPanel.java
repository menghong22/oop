package com.posapp.view.panels;

import com.posapp.AppContext;
import com.posapp.model.Product;
import com.posapp.util.SwingWorkerUtil;
import com.posapp.view.components.ProductTableModel;
import com.posapp.view.dialogs.AddProductDialog;
import com.posapp.view.dialogs.CategoryManagerDialog;
import com.posapp.view.dialogs.EditProductDialog;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;


public class InventoryPanel extends JPanel {
    
    private final AppContext context;
    
    private JTable productTable;
    private ProductTableModel tableModel;
    private JTextField searchField;
    private JButton addButton;
    private JButton editButton;
    private JButton toggleButton;
    private JButton removeButton;
    private JButton restockButton;
    private JButton manageCategoriesButton;
    private JButton refreshButton;
    private JLabel statusLabel;
    private JLabel lowStockAlertLabel;
    
    private static final Color CAFE_BROWN = new Color(101, 67, 33);
    private static final Color CAFE_GREEN = new Color(76, 175, 80);
    private static final Color CAFE_RED = new Color(211, 47, 47);
    private static final Color CAFE_ORANGE = new Color(255, 152, 0);
    
    //Constructor
    public InventoryPanel(AppContext context) {
        this.context = context;
        
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);
        
        add(createToolbar(), BorderLayout.NORTH);
        add(createProductTable(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);
        
        refreshProductList();
        checkLowStock();
    }
    
    //Toolbar
    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(10, 10));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        
        JLabel titleLabel = new JLabel("Inventory Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(CAFE_BROWN);
        toolbar.add(titleLabel, BorderLayout.NORTH);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(Color.WHITE);
        
        addButton = new JButton("Add Product");
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addButton.setBackground(CAFE_GREEN);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> openAddProductDialog());
        
        editButton = new JButton("Edit");
        editButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        editButton.setBackground(CAFE_BROWN);
        editButton.setForeground(Color.WHITE);
        editButton.setFocusPainted(false);
        editButton.addActionListener(e -> openEditProductDialog());
        
        toggleButton = new JButton("Toggle Active");
        toggleButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        toggleButton.setBackground(CAFE_ORANGE);
        toggleButton.setForeground(Color.WHITE);
        toggleButton.setFocusPainted(false);
        toggleButton.addActionListener(e -> toggleProductStatus());
        
        removeButton = new JButton("Remove");
        removeButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        removeButton.setBackground(CAFE_RED);
        removeButton.setForeground(Color.WHITE);
        removeButton.setFocusPainted(false);
        removeButton.addActionListener(e -> removeProduct());

        manageCategoriesButton = new JButton("Manage Categories");
        manageCategoriesButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        manageCategoriesButton.setBackground(CAFE_BROWN);
        manageCategoriesButton.setForeground(Color.WHITE);
        manageCategoriesButton.setFocusPainted(false);
        manageCategoriesButton.addActionListener(e -> openCategoryManagerDialog());
        
        restockButton = new JButton("Restock");
        restockButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        restockButton.setBackground(CAFE_BROWN);
        restockButton.setForeground(Color.WHITE);
        restockButton.setFocusPainted(false);
        restockButton.addActionListener(e -> restockProduct());
        
        refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        refreshButton.addActionListener(e -> refreshProductList());
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(toggleButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(manageCategoriesButton);
        buttonPanel.add(restockButton);
        buttonPanel.add(refreshButton);
        
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBackground(Color.WHITE);
        
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(200, 35));
        searchField.putClientProperty("JTextField.placeholderText", "Search products...");
        searchField.addActionListener(e -> searchProducts());
        
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchProducts());
        
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        
        JPanel bottomToolbar = new JPanel(new BorderLayout());
        bottomToolbar.setBackground(Color.WHITE);
        bottomToolbar.add(buttonPanel, BorderLayout.WEST);
        bottomToolbar.add(searchPanel, BorderLayout.EAST);
        
        toolbar.add(bottomToolbar, BorderLayout.CENTER);
        
        return toolbar;
    }

    //Product Table
    private JScrollPane createProductTable() {
        tableModel = new ProductTableModel();
        productTable = new JTable(tableModel);
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        productTable.setRowHeight(30);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        productTable.getTableHeader().setBackground(CAFE_BROWN);
        productTable.getTableHeader().setForeground(Color.WHITE);
        
        productTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openEditProductDialog();
                }
            }
        });
        
        productTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        productTable.getColumnModel().getColumn(3).setPreferredWidth(60);
        productTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        productTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        
        // Center align ID, Price, Stock, Category, and Status columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        
        productTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer); // ID
        productTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer); // Price
        productTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer); // Stock
        productTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer); // Category
        
        // Status column with conditional coloring
        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                JLabel label = (JLabel) c;
                label.setHorizontalAlignment(JLabel.CENTER);
                
                if (value != null && "Active".equals(value.toString())) {
                    label.setForeground(CAFE_GREEN);
                } else {
                    label.setForeground(CAFE_RED);
                }
                
                return label;
            }
        };
        productTable.getColumnModel().getColumn(5).setCellRenderer(statusRenderer); // Status
        
        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(CAFE_BROWN, 1),
            "Product List",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 13),
            CAFE_BROWN
        ));
        
        return scrollPane;
    }
    
    //Status Bar
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(Color.WHITE);
        statusBar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(Color.GRAY);
        
        lowStockAlertLabel = new JLabel("");
        lowStockAlertLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lowStockAlertLabel.setForeground(CAFE_RED);
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(lowStockAlertLabel, BorderLayout.EAST);
        
        return statusBar;
    }
    
    //Refresh Product
    private void refreshProductList() {
        setStatus("Loading products...");

        SwingWorkerUtil.execute(
            () -> context.getInventoryController().getAllProducts(),
            products -> {
                tableModel.setProducts(products);
                setStatus(products.size() + " products loaded");
                checkLowStock();

                // also load categories and provide names to the table model
                SwingWorkerUtil.execute(
                    () -> context.getCategoryController().getAllCategories(),
                    categories -> tableModel.setCategoryNames(categories),
                    err -> {}
                );
            },
            error -> {
                setStatus("Error: " + error.getMessage());
                showError("Failed to load products: " + error.getMessage());
            }
        );
    }

    //Search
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
    
    //Check Stock
    private void checkLowStock() {
        SwingWorkerUtil.execute(
            () -> context.getInventoryController().getLowStockProducts(),
            lowStockProducts -> {
                if (lowStockProducts.isEmpty()) {
                    lowStockAlertLabel.setText("");
                } else {
                    lowStockAlertLabel.setText(lowStockProducts.size() + " product(s) low on stock!");
                }
            },
            error -> {}
        );
    }
    
    //Add Product Dialog
    private void openAddProductDialog() {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        AddProductDialog dialog = new AddProductDialog(parent, context);
        dialog.setVisible(true);
        
        if (dialog.isProductAdded()) {
            refreshProductList();
            setStatus("Product added successfully");
        }
    }
    
    //Edit Product Dialog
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
    
    //Toggle Active/Inactive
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
            } catch (SQLException e) {
                showError("Failed to " + action + " product: " + e.getMessage());
            }
        }
    }
    
    //Restock Product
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

    //Remove Product
    private void removeProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a product to remove!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Product product = tableModel.getProductAt(selectedRow);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to permanently remove \"" + product.getName() + "\"?\n" +
            "This action cannot be undone!",
            "Confirm Remove",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                context.getInventoryController().deleteProduct(product.getId());
                refreshProductList();
                setStatus("Product removed: " + product.getName());
            } catch (SQLException e) {
                showError("Failed to remove product: " + e.getMessage());
            }
        }
    }

    //Category Manager Dialog
    private void openCategoryManagerDialog() {
        Frame parent = JOptionPane.getFrameForComponent(this);
        CategoryManagerDialog dialog = new CategoryManagerDialog(parent, context);
        dialog.setVisible(true);
        refreshProductList();
    }
    
    private void setStatus(String message) {
        statusLabel.setText(message);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}