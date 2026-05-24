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
 * Dialog for editing an existing product.
 * 
 * @author POS Team
 */
public class EditProductDialog extends JDialog {
    
    private final AppContext context;
    private final Product product;
    private boolean productUpdated = false;
    
    private JTextField nameField;
    private JTextField priceField;
    private JTextField costField;
    private JTextField stockField;
    private JComboBox<String> categoryCombo;
    
    private static final Color CAFE_BROWN = new Color(101, 67, 33);
    private static final Color CAFE_GREEN = new Color(76, 175, 80);
    
    public EditProductDialog(JFrame parent, AppContext context, Product product) {
        super(parent, "Edit Product - " + product.getName(), true);
        this.context = context;
        this.product = product;
        
        initComponents();
        loadProductData();
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));
        mainPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("✏️ Edit Product", JLabel.CENTER);
<<<<<<< HEAD
        titleLabel.setFont(new Font("Work Sans", Font.BOLD, 18));
=======
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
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
<<<<<<< HEAD
        nameField.setFont(new Font("Work Sans", Font.PLAIN, 14));
=======
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        formPanel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createLabel("Price ($):"), gbc);
        gbc.gridx = 1;
        priceField = new JTextField(10);
<<<<<<< HEAD
        priceField.setFont(new Font("Work Sans", Font.PLAIN, 14));
=======
        priceField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        formPanel.add(priceField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Cost ($):"), gbc);
        gbc.gridx = 1;
        costField = new JTextField(10);
<<<<<<< HEAD
        costField.setFont(new Font("Work Sans", Font.PLAIN, 14));
=======
        costField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        formPanel.add(costField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Stock:"), gbc);
        gbc.gridx = 1;
        stockField = new JTextField(10);
<<<<<<< HEAD
        stockField.setFont(new Font("Work Sans", Font.PLAIN, 14));
=======
        stockField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        formPanel.add(stockField, gbc);
        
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
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton saveButton = new JButton("💾 Update Product");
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
    
    private void loadProductData() {
        nameField.setText(product.getName());
        priceField.setText(product.getPrice().toString());
        costField.setText(product.getCost() != null ? product.getCost().toString() : "0.00");
        stockField.setText(String.valueOf(product.getStock()));
        
        if (product.getCategoryId() != null && product.getCategoryId() >= 1 && 
            product.getCategoryId() <= 4) {
            categoryCombo.setSelectedIndex(product.getCategoryId() - 1);
        }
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
            
            product.setName(name);
            product.setPrice(price);
            product.setCost(new BigDecimal(costField.getText().trim()));
            product.setStock(Integer.parseInt(stockField.getText().trim()));
            product.setCategoryId(categoryCombo.getSelectedIndex() + 1);
            
            context.getInventoryController().updateProduct(product);
            productUpdated = true;
            dispose();
            
        } catch (NumberFormatException e) {
            showError("Please enter valid numbers!");
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    public boolean isProductUpdated() {
        return productUpdated;
    }
}