package com.posapp.view.dialogs;

import com.posapp.AppContext;
import com.posapp.model.Category;
import com.posapp.model.Product;
import java.awt.*;
import java.math.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class EditProductDialog extends JDialog {
    
    private final AppContext context;
    private final Product product;
    private boolean productUpdated = false;
    private List<Category> categories = new ArrayList<>();
    
    private JTextField nameField;
    private JTextField priceField;
    private JTextField costField;
    private JTextField stockField;
    private JTextField imagePathField;
    private JLabel imagePreviewLabel;
    private JComboBox<String> categoryCombo;
    private String selectedImagePath;
    
    private static final Color CAFE_BROWN = new Color(101, 67, 33);
    private static final Color CAFE_GREEN = new Color(76, 175, 80);
    
    //Constructor
    public EditProductDialog(JFrame parent, AppContext context, Product product) {
        super(parent, "Edit Product - " + product.getName(), true);
        this.context = context;
        this.product = product;
        loadCategories();
        
        initComponents();
        loadProductData();
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }
    
    //UI Initialization
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));
        mainPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Edit Product", JLabel.CENTER);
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
        priceField = new JTextField(10);
        priceField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(priceField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Cost ($):"), gbc);
        gbc.gridx = 1;
        costField = new JTextField(10);
        costField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(costField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Stock:"), gbc);
        gbc.gridx = 1;
        stockField = new JTextField(10);
        stockField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(stockField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createLabel("Image:"), gbc);
        gbc.gridx = 1;
        JPanel imagePanel = new JPanel(new BorderLayout(5, 0));
        imagePanel.setBackground(Color.WHITE);
        imagePathField = new JTextField();
        imagePathField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        imagePathField.setEditable(false);
        JButton browseButton = new JButton("Browse...");
        browseButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        browseButton.addActionListener(e -> chooseImage());
        imagePanel.add(imagePathField, BorderLayout.CENTER);
        imagePanel.add(browseButton, BorderLayout.EAST);

        JPanel imageWrapper = new JPanel(new BorderLayout(5, 5));
        imageWrapper.setBackground(Color.WHITE);
        imageWrapper.add(imagePanel, BorderLayout.NORTH);

        imagePreviewLabel = new JLabel("No image selected", JLabel.CENTER);
        imagePreviewLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        imagePreviewLabel.setForeground(CAFE_BROWN.darker());
        imagePreviewLabel.setBorder(BorderFactory.createLineBorder(CAFE_BROWN, 1));
        imagePreviewLabel.setPreferredSize(new Dimension(200, 100));
        imageWrapper.add(imagePreviewLabel, BorderLayout.CENTER);

        formPanel.add(imageWrapper, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(createLabel("Category:"), gbc);
        gbc.gridx = 1;
        categoryCombo = new JComboBox<>(getCategoryNames());
        categoryCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        categoryCombo.setEnabled(!categories.isEmpty());
        formPanel.add(categoryCombo, gbc);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton saveButton = new JButton("Update Product");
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
    
    //Helper methods
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(CAFE_BROWN);
        return label;
    }
    
    //Data loading and saving
    private void loadProductData() {
        nameField.setText(product.getName());
        priceField.setText(product.getPrice().toString());
        costField.setText(product.getCost() != null ? product.getCost().toString() : "0.00");
        stockField.setText(String.valueOf(product.getStock()));
        imagePathField.setText(product.getImagePath() != null ? product.getImagePath() : "");
        selectedImagePath = product.getImagePath();
        updateImagePreview(selectedImagePath);
        
        if (product.getCategoryId() != null) {
            for (int i = 0; i < categories.size(); i++) {
                if (product.getCategoryId().equals(categories.get(i).getId())) {
                    categoryCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }
    
    //Validation and saving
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
            product.setImagePath(imagePathField.getText().trim().isEmpty() ? null : imagePathField.getText().trim());

            Integer categoryId = getSelectedCategoryId();
            if (categoryId != null) {
                product.setCategoryId(categoryId);
            }
            
            context.getInventoryController().updateProduct(product);
            productUpdated = true;
            dispose();
            
        } catch (NumberFormatException e) {
            showError("Please enter valid numbers!");
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    //Category loading and image handling
    private void loadCategories() {
        categories = context.getCategoryDAO().findAll();
    }

    //Utility methods
    private String[] getCategoryNames() {
        if (categories.isEmpty()) {
            return new String[]{"No categories configured"};
        }
        return categories.stream()
                .map(c -> c.getId() + " - " + c.getName())
                .toArray(String[]::new);
    }

    //Image selection and preview
    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select product image");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Image files", "png", "jpg", "jpeg", "gif"));

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedImagePath = chooser.getSelectedFile().getAbsolutePath();
            imagePathField.setText(selectedImagePath);
            updateImagePreview(selectedImagePath);
        }
    }

    //Image preview update
    private void updateImagePreview(String path) {
        if (path == null || path.trim().isEmpty()) {
            imagePreviewLabel.setText("No image selected");
            imagePreviewLabel.setIcon(null);
            return;
        }

        java.io.File imageFile = new java.io.File(path);
        if (!imageFile.exists()) {
            imagePreviewLabel.setText("Image not found");
            imagePreviewLabel.setIcon(null);
            return;
        }

        try {
            ImageIcon icon = new ImageIcon(path);
            Image scaled = icon.getImage().getScaledInstance(180, 90, Image.SCALE_SMOOTH);
            imagePreviewLabel.setIcon(new ImageIcon(scaled));
            imagePreviewLabel.setText("");
        } catch (Exception e) {
            imagePreviewLabel.setText("Invalid image file");
            imagePreviewLabel.setIcon(null);
        }
    }

    //Helper method to get selected category ID
    private Integer getSelectedCategoryId() {
        if (categories.isEmpty()) {
            return null;
        }
        int selectedIndex = categoryCombo.getSelectedIndex();
        if (selectedIndex < 0 || selectedIndex >= categories.size()) {
            return null;
        }
        return categories.get(selectedIndex).getId();
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    public boolean isProductUpdated() {
        return productUpdated;
    }
}