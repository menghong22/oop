package com.posapp.view.dialogs;

import com.posapp.AppContext;
import com.posapp.model.Product;
<<<<<<< HEAD
import java.awt.*;
import java.math.BigDecimal;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
=======
import com.posapp.util.CurrencyUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4

/**
 * Dialog for adding a new product to the menu.
 * 
 * @author POS Team
 */
public class AddProductDialog extends JDialog {
    
    private final AppContext context;
    private boolean productAdded = false;
    
    // Form fields
    private JTextField nameField;
    private JTextField priceField;
    private JTextField costField;
    private JTextField stockField;
    private JComboBox<String> categoryCombo;
    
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
        
        // Title
        JLabel titleLabel = new JLabel("➕ Add New Product", JLabel.CENTER);
<<<<<<< HEAD
        titleLabel.setFont(new Font("Work Sans", Font.BOLD, 18));
=======
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        titleLabel.setForeground(CAFE_BROWN);
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);
        
        // Name
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createLabel("Product Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
<<<<<<< HEAD
        nameField.setFont(new Font("Work Sans", Font.PLAIN, 14));
=======
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        formPanel.add(nameField, gbc);
        
        // Price
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createLabel("Price ($):"), gbc);
        gbc.gridx = 1;
        priceField = new JTextField("0.00", 10);
<<<<<<< HEAD
        priceField.setFont(new Font("Work Sans", Font.PLAIN, 14));
=======
        priceField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        formPanel.add(priceField, gbc);
        
        // Cost
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Cost ($):"), gbc);
        gbc.gridx = 1;
        costField = new JTextField("0.00", 10);
<<<<<<< HEAD
        costField.setFont(new Font("Work Sans", Font.PLAIN, 14));
=======
        costField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        formPanel.add(costField, gbc);
        
        // Stock
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Initial Stock:"), gbc);
        gbc.gridx = 1;
        stockField = new JTextField("0", 10);
<<<<<<< HEAD
        stockField.setFont(new Font("Work Sans", Font.PLAIN, 14));
=======
        stockField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        formPanel.add(stockField, gbc);
        
        // Category
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createLabel("Category:"), gbc);
        gbc.gridx = 1;
        categoryCombo = new JComboBox<>(new String[]{
            "1 - Cold Drinks", "2 - Hot Drinks", "3 - Frappe", "4 - Soda"
        });
<<<<<<< HEAD
        categoryCombo.setFont(new Font("Work Sans", Font.PLAIN, 14));
=======
        categoryCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        formPanel.add(categoryCombo, gbc);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton saveButton = new JButton("💾 Save Product");
<<<<<<< HEAD
        saveButton.setFont(new Font("Work Sans", Font.BOLD, 14));
=======
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        saveButton.setBackground(CAFE_GREEN);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(e -> saveProduct());
        
        JButton cancelButton = new JButton("❌ Cancel");
<<<<<<< HEAD
        cancelButton.setFont(new Font("Work Sans", Font.PLAIN, 14));
=======
        cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
<<<<<<< HEAD
        label.setFont(new Font("Work Sans", Font.BOLD, 13));
=======
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        label.setForeground(CAFE_BROWN);
        return label;
    }
    
    private void saveProduct() {
        try {
            // Validate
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
            
            int categoryId = categoryCombo.getSelectedIndex() + 1;
            
            // Create product
            Product product = new Product(name, price, stock, categoryId);
            product.setCost(cost);
            
            // Save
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
    
    public boolean isProductAdded() {
        return productAdded;
    }
}