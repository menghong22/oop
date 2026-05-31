package com.posapp.view.dialogs;

import com.posapp.AppContext;
import com.posapp.model.Category;
import com.posapp.model.Product;
import java.awt.*;
import java.math.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Dialog for adding a new product to the menu.
 * 
 * @author POS Team
 */
public class AddProductDialog extends JDialog {
    
    private final AppContext context;
    private boolean productAdded = false;
    
    private JTextField nameField;
    private JTextField priceField;
    private JTextField costField;
    private JTextField stockField;
    private JComboBox<Category> categoryCombo;
    private DefaultComboBoxModel<Category> categoryModel;
    
    private static final Color CAFE_BROWN = new Color(101, 67, 33);
    private static final Color CAFE_GREEN = new Color(76, 175, 80);
    
    public AddProductDialog(JFrame parent, AppContext context) {
        super(parent, "Add New Product", true);
        this.context = context;
        
        initComponents();
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));
        mainPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Add New Product", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(CAFE_BROWN);
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createLabel("Product Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createLabel("Price ($):"), gbc);
        gbc.gridx = 1;
        priceField = new JTextField("0.00", 10);
        priceField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(priceField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Cost ($):"), gbc);
        gbc.gridx = 1;
        costField = new JTextField("0.00", 10);
        costField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(costField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Initial Stock:"), gbc);
        gbc.gridx = 1;
        stockField = new JTextField("0", 10);
        stockField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(stockField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createLabel("Category:"), gbc);
        gbc.gridx = 1;
        
        categoryModel = new DefaultComboBoxModel<>();
        categoryCombo = new JComboBox<>(categoryModel);
        categoryCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Load existing categories
        loadCategories();
        
        // Add "Create New Category" option
        categoryModel.addElement(null); // Separator position
        
        JPanel categoryPanel = new JPanel(new BorderLayout(5, 0));
        categoryPanel.setBackground(Color.WHITE);
        categoryPanel.add(categoryCombo, BorderLayout.CENTER);
        
        JButton addCategoryBtn = new JButton("+ New");
        addCategoryBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        addCategoryBtn.setBackground(new Color(255, 152, 0)); // Orange
        addCategoryBtn.setForeground(Color.WHITE);
        addCategoryBtn.setFocusPainted(false);
        addCategoryBtn.setPreferredSize(new Dimension(70, 30));
        addCategoryBtn.addActionListener(e -> openNewCategoryDialog());
        
        categoryPanel.add(addCategoryBtn, BorderLayout.EAST);
        formPanel.add(categoryPanel, gbc);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton saveButton = new JButton("Save Product");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveButton.setBackground(CAFE_GREEN);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(e -> saveProduct());
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(CAFE_BROWN);
        return label;
    }
    
    private void saveProduct() {
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                showError("Product name is required!");
                return;
            }
            
            BigDecimal price = new BigDecimal(priceField.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                showError("Price must be greater than $0.00!");
                return;
            }
            
            BigDecimal cost = costField.getText().trim().isEmpty() ? 
                BigDecimal.ZERO : new BigDecimal(costField.getText().trim());
            
            int stock = Integer.parseInt(stockField.getText().trim());
            if (stock < 0) {
                showError("Stock cannot be negative!");
                return;
            }
            
            Category selectedCategory = (Category) categoryCombo.getSelectedItem();
            if (selectedCategory == null) {
                showError("Please select a category!");
                return;
            }
            
            Product product = new Product(name, price, stock, selectedCategory.getId());
            product.setCost(cost);
            product.setCategory(selectedCategory);
            
            context.getInventoryController().addProduct(product);
            
            productAdded = true;
            dispose();
            
        } catch (NumberFormatException e) {
            showError("Please enter valid numbers for price, cost, and stock!");
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    private void loadCategories() {
        // Default categories
        categoryModel.addElement(new Category(1, "Cold Drinks"));
        categoryModel.addElement(new Category(2, "Hot Drinks"));
        categoryModel.addElement(new Category(3, "Frappe"));
        categoryModel.addElement(new Category(4, "Soda"));
        
        // Set the first category as default
        if (categoryModel.getSize() > 0) {
            categoryCombo.setSelectedIndex(0);
        }
    }
    
    private void openNewCategoryDialog() {
        String categoryName = JOptionPane.showInputDialog(this, 
            "Enter new category name:", 
            "New Category", 
            JOptionPane.PLAIN_MESSAGE);
        
        if (categoryName != null && !categoryName.trim().isEmpty()) {
            // For now, generate a new ID (in production, this should be from database)
            int newId = categoryModel.getSize(); // Simple ID generation
            
            Category newCategory = new Category(newId, categoryName.trim());
            
            // Insert before the null separator
            if (categoryModel.getSize() > 0 && categoryModel.getElementAt(categoryModel.getSize() - 1) == null) {
                categoryModel.insertElementAt(newCategory, categoryModel.getSize() - 1);
            } else {
                categoryModel.addElement(newCategory);
            }
            
            // Select the newly created category
            categoryCombo.setSelectedItem(newCategory);
            
            JOptionPane.showMessageDialog(this, 
                "Category \"" + categoryName + "\" created successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    public boolean isProductAdded() {
        return productAdded;
    }
}