package com.posapp.view.panels;

import com.posapp.AppContext;
import com.posapp.model.Product;
import com.posapp.model.Sale;
import com.posapp.util.CurrencyUtil;
import com.posapp.util.SwingWorkerUtil;
import com.posapp.view.components.CartTableModel;
import com.posapp.view.components.NumberPad;
import com.posapp.view.dialogs.PaymentDialog;
import com.posapp.view.dialogs.ReceiptDialog;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

/**
 * POS Panel - The main order-taking screen.
 * 
 * WHY THIS EXISTS:
 * This is where the magic happens. Baristas use this screen to:
 * - Search for drinks (by name or category)
 * - Add drinks to the cart
 * - Adjust quantities (+/- buttons)
 * - See running totals (subtotal, tax, total)
 * - Process payment (cash or card)
 * - Complete the sale
 * 
 * LAYOUT (3 columns):
 * ┌─────────────┬──────────────┬─────────────┐
 * │  LEFT (30%) │ MIDDLE (40%) │ RIGHT (30%) │
 * │             │              │             │
 * │ Search Bar  │  Cart Table  │  Totals     │
 * │ Categories  │  (items in   │  Subtotal   │
 * │ Drink List  │   cart)      │  Tax        │
 * │             │              │  Total      │
 * │             │              │             │
 * │             │  Qty +/-     │  [Checkout] │
 * │             │  Remove Btn  │             │
 * └─────────────┴──────────────┴─────────────┘
 * 
 * @author Eang Mengly - Frontend Developer
 */
public class POSPanel extends JPanel {
    
    private final AppContext context;
    
    // ===== LEFT PANEL: Product Selection =====
    private JTextField searchField;
    private JPanel categoryButtonPanel;
    private JList<String> productList;
    private DefaultListModel<String> productListModel;
    private java.util.List<Product> currentProducts;  // Stores actual Product objects
    
    // ===== MIDDLE PANEL: Cart =====
    private JTable cartTable;
    private CartTableModel cartTableModel;
    private JButton increaseBtn;
    private JButton decreaseBtn;
    private JButton removeBtn;
    private JButton clearCartBtn;
    
    // ===== MENU DETAIL PANEL: Product Details & Options =====
    private JLabel productImageLabel;
    private JLabel productNameLabel;
    private JComboBox<String> sugarComboBox;
    private JComboBox<String> iceComboBox;
    private JComboBox<String> sizeComboBox;
    
    // ===== RIGHT PANEL: Totals & Checkout =====
    private JLabel subtotalLabel;
    private JLabel taxLabel;
    private JLabel totalLabel;
    private JLabel itemCountLabel;
    private JButton cashButton;
    private JButton cardButton;
    private JButton voidButton;
    
    // ===== Number Pad (optional on-screen keypad) =====
    private NumberPad numberPad;
    
    // Café colors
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
    
    /**
     * Constructor - Builds the complete POS screen.
     */
    public POSPanel(AppContext context) {
        this.context = context;
        this.currentProducts = new java.util.ArrayList<>();
        
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);
        
        // Build the three main sections
        JPanel leftPanel = createLeftPanel();      // Product search & selection
        JPanel middlePanel = createMiddlePanel();   // Cart table
        JPanel rightPanel = createRightPanel();     // Totals & checkout
        
        // Create the menu detail panel
        JPanel menuDetailPanel = createMenuDetailPanel();
        
        // Split middle and menu detail (20% and 40% respectively)
        JSplitPane middleSplitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT, middlePanel, menuDetailPanel);
        middleSplitPane.setResizeWeight(1.0/3.0);  // 1/3 for middle (20%), 2/3 for menu detail (40%)
        
        // Split (middle+detail) with right panel (60% and 10% respectively)
        JSplitPane rightSideSplitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT, middleSplitPane, rightPanel);
        rightSideSplitPane.setResizeWeight(6.0/7.0);  // 6/7 for middle+detail, 1/7 for right (10%)
        
        // Assemble the main layout
        JSplitPane mainSplitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightSideSplitPane);
        mainSplitPane.setDividerLocation(280);
        mainSplitPane.setResizeWeight(0.3);
        
        add(mainSplitPane, BorderLayout.CENTER);
        
        // Load products on startup
        refreshProductList();
    }
    
    /**
     * Creates the LEFT PANEL: Search bar, categories, and product list.
     */
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(CAFE_BROWN, 1),
            "☕ Menu",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            BOLD14,
            CAFE_BROWN
        ));
        
        // ===== SEARCH BAR =====
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBackground(Color.WHITE);
        
        searchField = new JTextField();
        searchField.setFont(PLAIN14);
        searchField.setPreferredSize(new Dimension(200, 35));
        searchField.putClientProperty("JTextField.placeholderText", "🔍 Search drinks...");
        
        // Real-time search as user types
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
        
        // Category buttons with café-themed colors
        addCategoryButton(categoryButtonPanel, "🧊 Cold Drinks", new Color(33, 150, 243), 1);
        addCategoryButton(categoryButtonPanel, "☕ Hot Drinks", new Color(211, 47, 47), 2);
        addCategoryButton(categoryButtonPanel, "🍧 Frappe", new Color(156, 39, 176), 3);
        addCategoryButton(categoryButtonPanel, "🥤 Soda", new Color(76, 175, 80), 4);
        
        JPanel searchAndCategories = new JPanel(new BorderLayout(5, 5));
        searchAndCategories.setBackground(Color.WHITE);
        searchAndCategories.add(searchPanel, BorderLayout.NORTH);
        searchAndCategories.add(categoryButtonPanel, BorderLayout.CENTER);
        
        panel.add(searchAndCategories, BorderLayout.NORTH);
        
        // ===== PRODUCT LIST =====
        productListModel = new DefaultListModel<>();
        productList = new JList<>(productListModel);
        productList.setFont(PLAIN14);
        productList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productList.setBackground(CAFE_CREAM);
        
        // Double-click to add to cart, single click to show details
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
        JButton addToCartBtn = new JButton("➕ Add to Cart");
        addToCartBtn.setFont(BOLD14);
        addToCartBtn.setBackground(CAFE_GREEN);
        addToCartBtn.setForeground(Color.WHITE);
        addToCartBtn.setFocusPainted(false);
        addToCartBtn.addActionListener(e -> addSelectedProductToCart());
        
        panel.add(addToCartBtn, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Creates a category filter button.
     */
    private void addCategoryButton(JPanel panel, String text, Color color, int categoryId) {
        JButton button = new JButton(text);
        button.setFont(PLAIN12);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.addActionListener(e -> loadProductsByCategory(categoryId));
        panel.add(button);
    }
    
    /**
     * Creates the MIDDLE PANEL: Cart table with item management.
     */
    private JPanel createMiddlePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(CAFE_BROWN, 1),
            "🛒 Current Order",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            BOLD14,
            CAFE_BROWN
        ));
        
        // ===== CART TABLE =====
        cartTableModel = new CartTableModel(context.getSalesController().getCurrentSale());
        cartTable = new JTable(cartTableModel);
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cartTable.setRowHeight(30);
        cartTable.getTableHeader().setFont(BOLD12);
        cartTable.getTableHeader().setBackground(CAFE_BROWN);
        cartTable.getTableHeader().setForeground(Color.WHITE);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Column widths
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(200); // Product Name
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(50);  // Qty
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // Unit Price
        cartTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Total
        
        JScrollPane scrollPane = new JScrollPane(cartTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // ===== ITEM CONTROL BUTTONS =====
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        controlPanel.setBackground(Color.WHITE);
        
        increaseBtn = new JButton("➕");
        increaseBtn.setFont(BOLD14);
        increaseBtn.setToolTipText("Increase quantity");
        increaseBtn.addActionListener(e -> adjustQuantity(1));
        
        decreaseBtn = new JButton("➖");
        decreaseBtn.setFont(BOLD14);
        decreaseBtn.setToolTipText("Decrease quantity");
        decreaseBtn.addActionListener(e -> adjustQuantity(-1));
        
        removeBtn = new JButton("🗑️ Remove");
        removeBtn.setFont(PLAIN12);
        removeBtn.setBackground(CAFE_RED);
        removeBtn.setForeground(Color.WHITE);
        removeBtn.addActionListener(e -> removeSelectedItem());
        
        clearCartBtn = new JButton("🗑️ Clear All");
        clearCartBtn.setFont(PLAIN12);
        clearCartBtn.setBackground(Color.DARK_GRAY);
        clearCartBtn.setForeground(Color.WHITE);
        clearCartBtn.addActionListener(e -> clearCart());
        
        controlPanel.add(increaseBtn);
        controlPanel.add(decreaseBtn);
        controlPanel.add(removeBtn);
        controlPanel.add(clearCartBtn);
        
        panel.add(controlPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Creates the RIGHT PANEL: Totals and checkout buttons.
     */
    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(CAFE_BROWN, 1),
            "💰 Payment",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            BOLD14,
            CAFE_BROWN
        ));
        
        // ===== TOTALS DISPLAY =====
        JPanel totalsPanel = new JPanel(new GridBagLayout());
        totalsPanel.setBackground(Color.WHITE);
        totalsPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Item count
        JLabel itemsTitleLabel = new JLabel("Items:");
        itemsTitleLabel.setFont(PLAIN14);
        itemsTitleLabel.setForeground(Color.GRAY);
        
        itemCountLabel = new JLabel("0");
        itemCountLabel.setFont(BOLD14);
        itemCountLabel.setForeground(Color.GRAY);
        
        // Subtotal
        JLabel subtotalTitleLabel = new JLabel("Subtotal:");
        subtotalTitleLabel.setFont(PLAIN16);
        
        subtotalLabel = new JLabel("$0.00");
        subtotalLabel.setFont(BOLD16);
        
        // Tax
        JLabel taxTitleLabel = new JLabel("Tax (10%):");
        taxTitleLabel.setFont(PLAIN16);
        
        taxLabel = new JLabel("$0.00");
        taxLabel.setFont(BOLD16);
        
        // Separator
        JSeparator separator = new JSeparator();
        
        // Total
        JLabel totalTitleLabel = new JLabel("TOTAL:");
        totalTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalTitleLabel.setForeground(CAFE_BROWN);
        
        totalLabel = new JLabel("$0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        totalLabel.setForeground(CAFE_BROWN);
        
        // Add to panel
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
        
        // ===== CHECKOUT BUTTONS =====
        JPanel checkoutPanel = new JPanel(new GridLayout(3, 1, 5, 10));
        checkoutPanel.setBackground(Color.WHITE);
        checkoutPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 20, 15));
        
        cashButton = new JButton("💵 Pay with Cash");
        cashButton.setFont(BOLD16);
        cashButton.setBackground(CAFE_GREEN);
        cashButton.setForeground(Color.WHITE);
        cashButton.setFocusPainted(false);
        cashButton.setPreferredSize(new Dimension(200, 50));
        cashButton.addActionListener(e -> checkoutCash());
        
        cardButton = new JButton("💳 Pay with Card");
        cardButton.setFont(BOLD16);
        cardButton.setBackground(CAFE_BLUE);
        cardButton.setForeground(Color.WHITE);
        cardButton.setFocusPainted(false);
        cardButton.setPreferredSize(new Dimension(200, 50));
        cardButton.addActionListener(e -> checkoutCard());
        
        voidButton = new JButton("🚫 Cancel Sale");
        voidButton.setFont(PLAIN14);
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
            "📋 Product Details",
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
        
        // ===== PRODUCT IMAGE =====
        productImageLabel = new JLabel("📸");
        productImageLabel.setFont(new Font("Segoe UI", Font.BOLD, 80));
        productImageLabel.setHorizontalAlignment(JLabel.CENTER);
        productImageLabel.setBackground(CAFE_CREAM);
        productImageLabel.setOpaque(true);
        productImageLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
        productImageLabel.setPreferredSize(new Dimension(150, 150));
        
        gbc.gridwidth = 2;
        gbc.gridy = 0;
        contentPanel.add(productImageLabel, gbc);
        
        // ===== PRODUCT NAME =====
        productNameLabel = new JLabel("Select a product");
        productNameLabel.setFont(BOLD16);
        productNameLabel.setHorizontalAlignment(JLabel.CENTER);
        productNameLabel.setForeground(CAFE_BROWN);
        
        gbc.gridy = 1;
        contentPanel.add(productNameLabel, gbc);
        
        // ===== SEPARATOR =====
        JSeparator separator1 = new JSeparator();
        gbc.gridy = 2;
        contentPanel.add(separator1, gbc);
        
        // ===== SUGAR OPTION =====
        gbc.gridwidth = 1;
        JLabel sugarLabel = new JLabel("Sugar Level:");
        sugarLabel.setFont(BOLD12);
        gbc.gridy = 3;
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
        gbc.gridy = 4;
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
        gbc.gridy = 5;
        gbc.gridx = 0;
        contentPanel.add(sizeLabel, gbc);
        
        sizeComboBox = new JComboBox<>(new String[]{"S", "M", "L", "XL"});
        sizeComboBox.setFont(PLAIN12);
        sizeComboBox.setSelectedIndex(1); // Default to M
        gbc.gridx = 1;
        contentPanel.add(sizeComboBox, gbc);
        
        // ===== SEPARATOR =====
        JSeparator separator2 = new JSeparator();
        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        contentPanel.add(separator2, gbc);
        
        // ===== ADD TO CART WITH OPTIONS BUTTON =====
        JButton addWithOptionsBtn = new JButton("➕ Add to Cart");
        addWithOptionsBtn.setFont(BOLD12);
        addWithOptionsBtn.setBackground(CAFE_GREEN);
        addWithOptionsBtn.setForeground(Color.WHITE);
        addWithOptionsBtn.setFocusPainted(false);
        addWithOptionsBtn.addActionListener(e -> addSelectedProductToCart());
        
        gbc.gridy = 7;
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
            productImageLabel.setText("📸");
            productNameLabel.setText("Select a product");
            sugarComboBox.setSelectedIndex(3);
            iceComboBox.setSelectedIndex(2);
            sizeComboBox.setSelectedIndex(1);
            return;
        }
        
        Product selectedProduct = currentProducts.get(selectedIndex);
        
        // Update product name
        productNameLabel.setText(selectedProduct.getName());
        
        // Update product image (placeholder with emoji based on category)
        String emoji = getProductEmoji(selectedProduct.getName());
        productImageLabel.setText(emoji);
        
        // Reset options to defaults
        sugarComboBox.setSelectedIndex(3); // 100%
        iceComboBox.setSelectedIndex(2);   // Normal
        sizeComboBox.setSelectedIndex(1);  // M
    }
    
    /**
     * Returns an emoji based on the product name for visual representation.
     */
    private String getProductEmoji(String productName) {
        String lower = productName.toLowerCase();
        
        if (lower.contains("cold") || lower.contains("iced")) {
            return "🧊";
        } else if (lower.contains("frappe") || lower.contains("blended")) {
            return "🍧";
        } else if (lower.contains("hot") || lower.contains("coffee") || lower.contains("tea")) {
            return "☕";
        } else if (lower.contains("soda") || lower.contains("cola")) {
            return "🥤";
        } else {
            return "🍹";
        }
    }
    
    // ===== PRODUCT LOADING METHODS =====
    
    /**
     * Refreshes the product list from the database.
     */
    private void refreshProductList() {
        loadAllProducts();
    }
    
    /**
     * Loads ALL active products.
     */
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
    
    /**
     * Searches products by name.
     */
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
    
    /**
     * Loads products by category.
     */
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
    
    /**
     * Updates the JList model with product names.
     */
    private void updateProductListModel(java.util.List<Product> products) {
        productListModel.clear();
        for (Product product : products) {
            String display = product.getName() + "  —  " + CurrencyUtil.format(product.getPrice());
            productListModel.addElement(display);
        }
    }
    
    // ===== CART OPERATIONS =====
    
    /**
     * Adds the selected product to the cart.
     */
    private void addSelectedProductToCart() {
        int selectedIndex = productList.getSelectedIndex();
        if (selectedIndex < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a drink first!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Product selectedProduct = currentProducts.get(selectedIndex);
        
        try {
            context.getSalesController().addToCart(selectedProduct);
            refreshCartDisplay();
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Stock Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Adjusts the quantity of the selected cart item.
     */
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
    
    /**
     * Removes the selected item from the cart.
     */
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
    
    /**
     * Clears the entire cart.
     */
    private void clearCart() {
        if (context.getSalesController().isCartEmpty()) {
            return; // Nothing to clear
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
    
    // ===== CHECKOUT OPERATIONS =====
    
    /**
     * Processes a cash payment.
     */
    private void checkoutCash() {
        if (context.getSalesController().isCartEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Cart is empty! Add items before checkout.",
                "Empty Cart",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        BigDecimal total = context.getSalesController().getTotal();
        
        // Show payment dialog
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
                // Process the sale
                Sale completedSale = context.getSalesController().checkoutCash(amountPaid);
                
                // Show receipt
                ReceiptDialog receiptDialog = new ReceiptDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(this),
                    completedSale
                );
                receiptDialog.setVisible(true);
                
                // Refresh cart (should be empty now)
                refreshCartDisplay();
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Checkout failed: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Processes a card payment.
     */
    private void checkoutCard() {
        if (context.getSalesController().isCartEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Cart is empty! Add items before checkout.",
                "Empty Cart",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        BigDecimal total = context.getSalesController().getTotal();
        
        // Show card payment dialog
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
    
    // ===== DISPLAY UPDATES =====
    
    /**
     * Refreshes the cart table and totals display.
     */
    private void refreshCartDisplay() {
        Sale currentSale = context.getSalesController().getCurrentSale();
        
        // Update cart table
        cartTableModel.setSale(currentSale);
        cartTableModel.fireTableDataChanged();
        
        // Update totals
        subtotalLabel.setText(CurrencyUtil.format(currentSale.getSubtotal()));
        taxLabel.setText(CurrencyUtil.format(currentSale.getTax()));
        totalLabel.setText(CurrencyUtil.format(currentSale.getTotal()));
        itemCountLabel.setText(String.valueOf(currentSale.getItemCount()));
        
        // Enable/disable checkout buttons based on cart state
        boolean hasItems = !currentSale.isEmpty();
        cashButton.setEnabled(hasItems);
        cardButton.setEnabled(hasItems);
    }
    
    /**
     * Shows an error message.
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}