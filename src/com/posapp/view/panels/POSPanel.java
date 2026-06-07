package com.posapp.view.panels;

import com.posapp.AppContext;
import com.posapp.model.Category;
import com.posapp.model.Product;
import com.posapp.model.Sale;
import com.posapp.util.CurrencyUtil;
import com.posapp.util.SwingWorkerUtil;
import com.posapp.view.components.CartTableModel;
import com.posapp.view.dialogs.PaymentDialog;
import com.posapp.view.dialogs.ReceiptDialog;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

public class POSPanel extends JPanel {
    
    private final AppContext context;
    
    private JTextField searchField;
    private JPanel categoryButtonPanel;
    private JList<Product> productList;
    private DefaultListModel<Product> productListModel;
    private java.util.List<Product> currentProducts;
    
    private JTable cartTable;
    private CartTableModel cartTableModel;
    private JButton increaseBtn;
    private JButton decreaseBtn;
    private JButton removeBtn;
    private JButton clearCartBtn;
    
    // ===== MENU DETAIL PANEL: Product Details & Options =====
    private JLabel productNameLabel;
    private JComboBox<String> sugarComboBox;
    private JComboBox<String> iceComboBox;
    private JComboBox<String> sizeComboBox;
    
    private JLabel subtotalLabel;
    private JLabel taxLabel;
    private JLabel totalLabel;
    private JLabel itemCountLabel;
    private JButton cashButton;
    private JButton cardButton;
    private JButton voidButton;

    private static final Color CAFE_BROWN = new Color(101, 67, 33);
    private static final Color CAFE_CREAM = new Color(255, 248, 231);
    private static final Color CAFE_GREEN = new Color(76, 175, 80);
    private static final Color CAFE_RED = new Color(211, 47, 47);
    private static final Color CAFE_BLUE = new Color(33, 150, 243);
    private static final Font BOLD12 = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font BOLD14 = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font BOLD16 = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font PLAIN12 = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font PLAIN14 = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font PLAIN16 = new Font("Segoe UI", Font.PLAIN, 16);
    
    public POSPanel(AppContext context) {
        this.context = context;
        this.currentProducts = new java.util.ArrayList<>();
        
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);
        
        JPanel leftPanel = createLeftPanel();
        JPanel middlePanel = createMiddlePanel();
        JPanel detailPanel = createMenuDetailPanel();
        JPanel rightPanel = createRightPanel();
        
        // Create 4-column layout: 30% | 25% | 30% | 15%
        // Start from right: Detail (30%) | Payment (15%)
        JSplitPane detailPaymentSplitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT, detailPanel, rightPanel);
        detailPaymentSplitPane.setDividerLocation(0.8);  // 30/45 ratio
        detailPaymentSplitPane.setResizeWeight(0.8);
        
        // Middle (25%) 
        JSplitPane cartDetailPaymentSplitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT, middlePanel, detailPaymentSplitPane);
        cartDetailPaymentSplitPane.setDividerLocation(0.2);  // 25/70 ratio
        cartDetailPaymentSplitPane.setResizeWeight(0.2);
        
        // Left (30%) 
        JSplitPane mainSplitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT, leftPanel, cartDetailPaymentSplitPane);
        mainSplitPane.setDividerLocation(0.3);
        mainSplitPane.setResizeWeight(0.3);
        
        add(mainSplitPane, BorderLayout.CENTER);
        
        refreshProductList();
    }
    
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(CAFE_BROWN, 1),
            "Menu",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            BOLD14,
            CAFE_BROWN
        ));
        
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBackground(Color.WHITE);
        
        searchField = new JTextField();
        searchField.setFont(PLAIN14);
        searchField.setPreferredSize(new Dimension(200, 35));
        searchField.putClientProperty("JTextField.placeholderText", "Search drinks...");
        
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String keyword = searchField.getText().trim();
                if (keyword.isEmpty()) {
                    loadAllProducts();
                } else {
                    searchProducts(keyword);
                }
            }
        });
        
        searchPanel.add(searchField, BorderLayout.CENTER);
        
        // ===== CATEGORY BUTTONS =====
        categoryButtonPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        categoryButtonPanel.setBackground(Color.WHITE);
        loadCategoryButtons();
        
        JPanel searchAndCategories = new JPanel(new BorderLayout(5, 5));
        searchAndCategories.setBackground(Color.WHITE);
        searchAndCategories.add(searchPanel, BorderLayout.NORTH);
        searchAndCategories.add(categoryButtonPanel, BorderLayout.CENTER);
        
        panel.add(searchAndCategories, BorderLayout.NORTH);
        
        productListModel = new DefaultListModel<>();
        productList = new JList<>(productListModel);
        productList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        productList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productList.setBackground(CAFE_CREAM);
        
        // Double-click to add to cart
        productList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    addSelectedProductToCart();
                }
            }
        });
        
        // Single click to update menu detail panel
        productList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateMenuDetailPanel();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(productList);
        scrollPane.setPreferredSize(new Dimension(250, 400));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // ===== ADD TO CART BUTTON =====
        JButton addToCartBtn = new JButton("Add to Cart");
        addToCartBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addToCartBtn.setBackground(CAFE_GREEN);
        addToCartBtn.setForeground(Color.WHITE);
        addToCartBtn.setFocusPainted(false);
        addToCartBtn.addActionListener(e -> addSelectedProductToCart());
        
        panel.add(addToCartBtn, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private class ProductListCellRenderer extends JPanel implements ListCellRenderer<Product> {
        private final JLabel iconLabel = new JLabel();
        private final JLabel textLabel = new JLabel();

        ProductListCellRenderer() {
            setLayout(new BorderLayout(8, 8));
            setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            textLabel.setVerticalAlignment(SwingConstants.CENTER);
            textLabel.setOpaque(false);
            add(iconLabel, BorderLayout.WEST);
            add(textLabel, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends Product> list,
                Product product,
                int index,
                boolean isSelected,
                boolean cellHasFocus) {

            if (product != null) {
                String text = String.format("<html><b>%s</b><br>%s</html>",
                        product.getName(),
                        CurrencyUtil.format(product.getPrice()));
                textLabel.setText(text);
                ImageIcon icon = loadProductIcon(product);
                if (icon != null) {
                    iconLabel.setIcon(icon);
                    iconLabel.setText("");
                } else {
                    iconLabel.setIcon(null);
                    iconLabel.setText("🖼");
                }
            } else {
                textLabel.setText("");
                iconLabel.setIcon(null);
                iconLabel.setText("");
            }

            if (isSelected) {
                setBackground(CAFE_BROWN);
                textLabel.setForeground(Color.WHITE);
                iconLabel.setForeground(Color.WHITE);
            } else {
                setBackground(Color.WHITE);
                textLabel.setForeground(Color.BLACK);
                iconLabel.setForeground(Color.DARK_GRAY);
            }
            setOpaque(true);
            return this;
        }

        private ImageIcon loadProductIcon(Product product) {
            String imagePath = product.getImagePath();
            if (imagePath == null || imagePath.trim().isEmpty()) {
                return null;
            }
            java.io.File imageFile = new java.io.File(imagePath);
            if (!imageFile.exists()) {
                return null;
            }
            ImageIcon icon = new ImageIcon(imagePath);
            Image scaled = icon.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        }
    }
    
    private class ProductListCellRenderer extends JPanel implements ListCellRenderer<Product> {
        private final JLabel iconLabel = new JLabel();
        private final JLabel textLabel = new JLabel();

        ProductListCellRenderer() {
            setLayout(new BorderLayout(8, 8));
            setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            textLabel.setVerticalAlignment(SwingConstants.CENTER);
            textLabel.setOpaque(false);
            add(iconLabel, BorderLayout.WEST);
            add(textLabel, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends Product> list,
                Product product,
                int index,
                boolean isSelected,
                boolean cellHasFocus) {

            if (product != null) {
                String text = String.format("<html><b>%s</b><br>%s</html>",
                        product.getName(),
                        CurrencyUtil.format(product.getPrice()));
                textLabel.setText(text);
                ImageIcon icon = loadProductIcon(product);
                if (icon != null) {
                    iconLabel.setIcon(icon);
                    iconLabel.setText("");
                } else {
                    iconLabel.setIcon(null);
                    iconLabel.setText("🖼");
                }
            } else {
                textLabel.setText("");
                iconLabel.setIcon(null);
                iconLabel.setText("");
            }

            if (isSelected) {
                setBackground(CAFE_BROWN);
                textLabel.setForeground(Color.WHITE);
                iconLabel.setForeground(Color.WHITE);
            } else {
                setBackground(Color.WHITE);
                textLabel.setForeground(Color.BLACK);
                iconLabel.setForeground(Color.DARK_GRAY);
            }
            setOpaque(true);
            return this;
        }

        private ImageIcon loadProductIcon(Product product) {
            String imagePath = product.getImagePath();
            if (imagePath == null || imagePath.trim().isEmpty()) {
                return null;
            }
            java.io.File imageFile = new java.io.File(imagePath);
            if (!imageFile.exists()) {
                return null;
            }
            ImageIcon icon = new ImageIcon(imagePath);
            Image scaled = icon.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        }
    }
    
    private void addCategoryButton(JPanel panel, String text, Color color, int categoryId) {
        JButton button = new JButton(text);
        button.setFont(PLAIN12);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.addActionListener(e -> loadProductsByCategory(categoryId));
        panel.add(button);
    }

    private void loadCategoryButtons() {
        List<Category> categories = context.getCategoryDAO().findAll();
        categoryButtonPanel.removeAll();

        if (categories.isEmpty()) {
            addCategoryButton(categoryButtonPanel, "🧊 Cold Drinks", CAFE_BLUE, 1);
            addCategoryButton(categoryButtonPanel, "☕ Hot Drinks", CAFE_RED, 2);
            addCategoryButton(categoryButtonPanel, "🍧 Frappe", new Color(156, 39, 176), 3);
            addCategoryButton(categoryButtonPanel, "🥤 Soda", CAFE_GREEN, 4);
        } else {
            for (int i = 0; i < categories.size(); i++) {
                Category category = categories.get(i);
                addCategoryButton(categoryButtonPanel,
                        category.getName(),
                        getCategoryColor(i),
                        category.getId());
            }
        }

        categoryButtonPanel.revalidate();
        categoryButtonPanel.repaint();
    }

    private Color getCategoryColor(int index) {
        Color[] colors = {
            CAFE_BLUE,
            CAFE_RED,
            new Color(156, 39, 176),
            CAFE_GREEN,
            new Color(255, 152, 0),
            new Color(63, 81, 181),
            new Color(233, 30, 99),
            new Color(0, 150, 136)
        };
        return colors[index % colors.length];
    }
    
    private JPanel createMiddlePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(CAFE_BROWN, 1),
            "Current Order",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            BOLD14,
            CAFE_BROWN
        ));
        
        cartTableModel = new CartTableModel(context.getSalesController().getCurrentSale());
        cartTable = new JTable(cartTableModel);
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cartTable.setRowHeight(30);
        cartTable.getTableHeader().setFont(BOLD12);
        cartTable.getTableHeader().setBackground(CAFE_BROWN);
        cartTable.getTableHeader().setForeground(Color.WHITE);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(50);
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        cartTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        
        JScrollPane scrollPane = new JScrollPane(cartTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        controlPanel.setBackground(Color.WHITE);
        
        increaseBtn = new JButton("+");
        increaseBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        increaseBtn.setToolTipText("Increase quantity");
        increaseBtn.addActionListener(e -> adjustQuantity(1));
        
        decreaseBtn = new JButton("-");
        decreaseBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        decreaseBtn.setToolTipText("Decrease quantity");
        decreaseBtn.addActionListener(e -> adjustQuantity(-1));
        
        removeBtn = new JButton("Remove");
        removeBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        removeBtn.setBackground(CAFE_RED);
        removeBtn.setForeground(Color.WHITE);
        removeBtn.addActionListener(e -> removeSelectedItem());
        
        clearCartBtn = new JButton("🗑️ Clear All");
        clearCartBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        clearCartBtn.setBackground(Color.DARK_GRAY);
        clearCartBtn.setForeground(Color.WHITE);
        clearCartBtn.addActionListener(e -> clearCart());
        
        controlPanel.add(increaseBtn);
        controlPanel.add(decreaseBtn);
        controlPanel.add(removeBtn);
        controlPanel.add(editSugarBtn);
        controlPanel.add(clearCartBtn);
        
        panel.add(controlPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(CAFE_BROWN, 1),
            "Payment",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            BOLD14,
            CAFE_BROWN
        ));
        
        JPanel totalsPanel = new JPanel(new GridBagLayout());
        totalsPanel.setBackground(Color.WHITE);
        totalsPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel itemsTitleLabel = new JLabel("Items:");
        itemsTitleLabel.setFont(PLAIN14);
        itemsTitleLabel.setForeground(Color.GRAY);
        
        itemCountLabel = new JLabel("0");
        itemCountLabel.setFont(BOLD14);
        itemCountLabel.setForeground(Color.GRAY);
        
        JLabel subtotalTitleLabel = new JLabel("Subtotal:");
        subtotalTitleLabel.setFont(PLAIN16);
        
        subtotalLabel = new JLabel("$0.00");
        subtotalLabel.setFont(BOLD16);
        
        JLabel taxTitleLabel = new JLabel("Tax (10%):");
        taxTitleLabel.setFont(PLAIN16);
        
        taxLabel = new JLabel("$0.00");
        taxLabel.setFont(BOLD16);
        
        JSeparator separator = new JSeparator();
        
        JLabel totalTitleLabel = new JLabel("TOTAL:");
        totalTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalTitleLabel.setForeground(CAFE_BROWN);
        
        totalLabel = new JLabel("$0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        totalLabel.setForeground(CAFE_BROWN);
        
        gbc.gridy = 0;
        totalsPanel.add(itemsTitleLabel, gbc);
        gbc.gridx = 1;
        totalsPanel.add(itemCountLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        totalsPanel.add(subtotalTitleLabel, gbc);
        gbc.gridx = 1;
        totalsPanel.add(subtotalLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        totalsPanel.add(taxTitleLabel, gbc);
        gbc.gridx = 1;
        totalsPanel.add(taxLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        totalsPanel.add(separator, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 1;
        totalsPanel.add(totalTitleLabel, gbc);
        gbc.gridx = 1;
        totalsPanel.add(totalLabel, gbc);
        
        panel.add(totalsPanel, BorderLayout.NORTH);
        
        JPanel checkoutPanel = new JPanel(new GridLayout(3, 1, 5, 10));
        checkoutPanel.setBackground(Color.WHITE);
        checkoutPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 20, 15));
        
        cashButton = new JButton("Pay with Cash");
        cashButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        cashButton.setBackground(CAFE_GREEN);
        cashButton.setForeground(Color.WHITE);
        cashButton.setFocusPainted(false);
        cashButton.setPreferredSize(new Dimension(200, 50));
        cashButton.addActionListener(e -> checkoutCash());
        
        cardButton = new JButton("Pay with Card");
        cardButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        cardButton.setBackground(CAFE_BLUE);
        cardButton.setForeground(Color.WHITE);
        cardButton.setFocusPainted(false);
        cardButton.setPreferredSize(new Dimension(200, 50));
        cardButton.addActionListener(e -> checkoutCard());
        
        voidButton = new JButton("Cancel Sale");
        voidButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        voidButton.setBackground(Color.LIGHT_GRAY);
        voidButton.setForeground(Color.BLACK);
        voidButton.setFocusPainted(false);
        voidButton.addActionListener(e -> clearCart());
        
        checkoutPanel.add(cashButton);
        checkoutPanel.add(cardButton);
        checkoutPanel.add(voidButton);
        
        panel.add(checkoutPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Creates the MENU DETAIL PANEL: Shows details about selected products.
     */
    private JPanel createMenuDetailPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(CAFE_BROWN, 1),
            "Product Details",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            BOLD14,
            CAFE_BROWN
        ));
        
        // ===== CONTENT PANEL =====
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        
        // ===== PRODUCT NAME =====
        gbc.gridwidth = 2;
        productNameLabel = new JLabel("Select a product");
        productNameLabel.setFont(BOLD16);
        productNameLabel.setHorizontalAlignment(JLabel.CENTER);
        productNameLabel.setForeground(CAFE_BROWN);
        
        gbc.gridy = 0;
        contentPanel.add(productNameLabel, gbc);
        
        // ===== SEPARATOR =====
        JSeparator separator1 = new JSeparator();
        gbc.gridy = 1;
        contentPanel.add(separator1, gbc);
        
        // ===== SUGAR OPTION =====
        gbc.gridwidth = 1;
        JLabel sugarLabel = new JLabel("Sugar Level:");
        sugarLabel.setFont(BOLD12);
        gbc.gridy = 2;
        gbc.gridx = 0;
        contentPanel.add(sugarLabel, gbc);
        
        sugarComboBox = new JComboBox<>(new String[]{"25%", "50%", "75%", "100%"});
        sugarComboBox.setFont(PLAIN12);
        sugarComboBox.setSelectedIndex(3); // Default to 100%
        gbc.gridx = 1;
        contentPanel.add(sugarComboBox, gbc);
        
        // ===== ICE OPTION =====
        JLabel iceLabel = new JLabel("Ice Level:");
        iceLabel.setFont(BOLD12);
        gbc.gridy = 3;
        gbc.gridx = 0;
        contentPanel.add(iceLabel, gbc);
        
        iceComboBox = new JComboBox<>(new String[]{"None", "Less", "Normal"});
        iceComboBox.setFont(PLAIN12);
        iceComboBox.setSelectedIndex(2); // Default to Normal
        gbc.gridx = 1;
        contentPanel.add(iceComboBox, gbc);
        
        // ===== SIZE OPTION =====
        JLabel sizeLabel = new JLabel("Size:");
        sizeLabel.setFont(BOLD12);
        gbc.gridy = 4;
        gbc.gridx = 0;
        contentPanel.add(sizeLabel, gbc);
        
        sizeComboBox = new JComboBox<>(new String[]{"S", "M", "L", "XL"});
        sizeComboBox.setFont(PLAIN12);
        sizeComboBox.setSelectedIndex(1); // Default to M
        gbc.gridx = 1;
        contentPanel.add(sizeComboBox, gbc);
        
        // ===== SEPARATOR =====
        JSeparator separator2 = new JSeparator();
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        contentPanel.add(separator2, gbc);
        
        // ===== ADD TO CART WITH OPTIONS BUTTON =====
        JButton addWithOptionsBtn = new JButton("Add to Cart");
        addWithOptionsBtn.setFont(BOLD12);
        addWithOptionsBtn.setBackground(CAFE_GREEN);
        addWithOptionsBtn.setForeground(Color.WHITE);
        addWithOptionsBtn.setFocusPainted(false);
        addWithOptionsBtn.addActionListener(e -> addSelectedProductToCart(true));
        addWithOptionsBtn.setPreferredSize(new Dimension(150, 35));
        
        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        contentPanel.add(addWithOptionsBtn, gbc);
        
        // Add content panel to scroll pane
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Updates the menu detail panel when a product is selected.
     */
    private void updateMenuDetailPanel() {
        int selectedIndex = productList.getSelectedIndex();
        
        if (selectedIndex < 0) {
            // No product selected - show placeholder
            productNameLabel.setText("Select a product");
            sugarComboBox.setSelectedIndex(3);
            iceComboBox.setSelectedIndex(2);
            sizeComboBox.setSelectedIndex(1);
            return;
        }
        
        Product selectedProduct = currentProducts.get(selectedIndex);
        
        // Update product name
        productNameLabel.setText(selectedProduct.getName());
        
        // Reset options to defaults
        sugarComboBox.setSelectedIndex(3); // 100%
        iceComboBox.setSelectedIndex(2);   // Normal
        sizeComboBox.setSelectedIndex(1);  // M
    }
    
    private void refreshProductList() {
        loadAllProducts();
    }
    
    private void loadAllProducts() {
        SwingWorkerUtil.execute(
            () -> context.getInventoryController().getActiveProducts(),
            products -> {
                currentProducts = products;
                updateProductListModel(products);
            },
            error -> showError("Failed to load products: " + error.getMessage())
        );
    }
    
    private void searchProducts(String keyword) {
        SwingWorkerUtil.execute(
            () -> context.getInventoryController().searchProducts(keyword),
            products -> {
                currentProducts = products;
                updateProductListModel(products);
            },
            error -> showError("Search failed: " + error.getMessage())
        );
    }
    
    private void loadProductsByCategory(int categoryId) {
        SwingWorkerUtil.execute(
            () -> context.getInventoryController().getProductsByCategory(categoryId),
            products -> {
                currentProducts = products;
                updateProductListModel(products);
            },
            error -> showError("Failed to load category: " + error.getMessage())
        );
    }
    
    private void updateProductListModel(java.util.List<Product> products) {
        productListModel.clear();
        for (Product product : products) {
            productListModel.addElement(product);
        }
    }
    
    private void addSelectedProductToCart() {
        addSelectedProductToCart(false);
    }

    private void addSelectedProductToCart(boolean useSizeOption) {
        int selectedIndex = productList.getSelectedIndex();
        if (selectedIndex < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a drink first!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Product selectedProduct = productList.getSelectedValue();
        String sugarLevel = promptSugarLevel();
        if (sugarLevel == null) {
            return; // User cancelled sugar selection
        }
        
        try {
            context.getSalesController().addToCart(selectedProduct, sugarLevel);
            refreshCartDisplay();
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Stock Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void adjustQuantity(int delta) {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select an item in the cart first!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            if (delta > 0) {
                context.getSalesController().increaseQuantity(selectedRow);
            } else {
                context.getSalesController().decreaseQuantity(selectedRow);
            }
            refreshCartDisplay();
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Stock Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void removeSelectedItem() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select an item to remove!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        context.getSalesController().removeFromCart(selectedRow);
        refreshCartDisplay();
    }
    
    private void editSelectedItemSugar() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select an item in the cart first!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Sale currentSale = context.getSalesController().getCurrentSale();
        if (currentSale == null || selectedRow >= currentSale.getItems().size()) {
            return;
        }
        
        String currentSugar = currentSale.getItems().get(selectedRow).getSugarLevel();
        String sugarLevel = promptSugarLevel(currentSugar);
        if (sugarLevel == null) {
            return;
        }
        
        context.getSalesController().updateItemSugarLevel(selectedRow, sugarLevel);
        refreshCartDisplay();
    }
    
    private String promptSugarLevel() {
        return promptSugarLevel("100");
    }
    
    private String promptSugarLevel(String currentSugar) {
        String[] options = {"0", "25", "50", "75", "100"};
        String sugarLevel = (String) JOptionPane.showInputDialog(
            this,
            "Select sugar level for this drink:",
            "Sugar Level",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            currentSugar != null ? currentSugar : "100"
        );
        if (sugarLevel == null) {
            return null;
        }
        return sugarLevel;
    }
    
    private void editSelectedItemSugar() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select an item in the cart first!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Sale currentSale = context.getSalesController().getCurrentSale();
        if (currentSale == null || selectedRow >= currentSale.getItems().size()) {
            return;
        }
        
        String currentSugar = currentSale.getItems().get(selectedRow).getSugarLevel();
        String sugarLevel = promptSugarLevel(currentSugar);
        if (sugarLevel == null) {
            return;
        }
        
        context.getSalesController().updateItemSugarLevel(selectedRow, sugarLevel);
        refreshCartDisplay();
    }
    
    private String promptSugarLevel() {
        return promptSugarLevel("100");
    }
    
    private String promptSugarLevel(String currentSugar) {
        String[] options = {"0", "25", "50", "75", "100"};
        String sugarLevel = (String) JOptionPane.showInputDialog(
            this,
            "Select sugar level for this drink:",
            "Sugar Level",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            currentSugar != null ? currentSugar : "100"
        );
        if (sugarLevel == null) {
            return null;
        }
        return sugarLevel;
    }
    
    private void clearCart() {
        if (context.getSalesController().isCartEmpty()) {
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to clear the cart?",
            "Clear Cart",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            context.getSalesController().clearCart();
            refreshCartDisplay();
        }
    }
    
    private void checkoutCash() {
        if (context.getSalesController().isCartEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Cart is empty! Add items before checkout.",
                "Empty Cart",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        BigDecimal total = context.getSalesController().getTotal();
        
        PaymentDialog paymentDialog = new PaymentDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            "Cash Payment",
            total,
            true
        );
        paymentDialog.setVisible(true);
        
        if (paymentDialog.isPaymentConfirmed()) {
            BigDecimal amountPaid = paymentDialog.getAmountPaid();
            
            try {
                Sale completedSale = context.getSalesController().checkoutCash(amountPaid);
                
                ReceiptDialog receiptDialog = new ReceiptDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(this),
                    completedSale
                );
                receiptDialog.setVisible(true);
                
                refreshCartDisplay();
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Checkout failed: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void checkoutCard() {
        if (context.getSalesController().isCartEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Cart is empty! Add items before checkout.",
                "Empty Cart",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        BigDecimal total = context.getSalesController().getTotal();
        
        PaymentDialog paymentDialog = new PaymentDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            "Card Payment",
            total,
            false
        );
        paymentDialog.setVisible(true);
        
        if (paymentDialog.isPaymentConfirmed()) {
            String cardLast4 = paymentDialog.getCardLast4Digits();
            
            try {
                Sale completedSale = context.getSalesController().checkoutCard(cardLast4);
                
                ReceiptDialog receiptDialog = new ReceiptDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(this),
                    completedSale
                );
                receiptDialog.setVisible(true);
                
                refreshCartDisplay();
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Checkout failed: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void refreshCartDisplay() {
        Sale currentSale = context.getSalesController().getCurrentSale();
        
        cartTableModel.setSale(currentSale);
        cartTableModel.fireTableDataChanged();
        
        subtotalLabel.setText(CurrencyUtil.format(currentSale.getSubtotal()));
        taxLabel.setText(CurrencyUtil.format(currentSale.getTax()));
        totalLabel.setText(CurrencyUtil.format(currentSale.getTotal()));
        itemCountLabel.setText(String.valueOf(currentSale.getItemCount()));
        
        boolean hasItems = !currentSale.isEmpty();
        cashButton.setEnabled(hasItems);
        cardButton.setEnabled(hasItems);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    private class ProductListCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JPanel panel = new JPanel(new BorderLayout(10, 0));
            panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            
            if (isSelected) {
                panel.setBackground(list.getSelectionBackground());
                panel.setForeground(list.getSelectionForeground());
            } else {
                panel.setBackground(list.getBackground());
                panel.setForeground(list.getForeground());
            }
            
            // Parse the display string to extract name and price
            String displayStr = value.toString();
            String[] parts = displayStr.split("  -  ");
            String name = parts.length > 0 ? parts[0] : displayStr;
            String price = parts.length > 1 ? parts[1] : "";
            
            // Left-aligned product name
            JLabel nameLabel = new JLabel(name);
            nameLabel.setFont(PLAIN14);
            nameLabel.setForeground(panel.getForeground());
            
            // Right-aligned price
            JLabel priceLabel = new JLabel(price);
            priceLabel.setFont(BOLD12);
            priceLabel.setForeground(panel.getForeground());
            
            panel.add(nameLabel, BorderLayout.WEST);
            panel.add(priceLabel, BorderLayout.EAST);
            
            return panel;
        }
    }
}