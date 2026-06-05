package com.posapp.controller;

import com.posapp.dao.ProductDAO;
import com.posapp.dao.SaleDAO;
import com.posapp.model.Product;
import com.posapp.model.Sale;
import com.posapp.model.SaleItem;
import com.posapp.model.User;
import com.posapp.util.CurrencyUtil;
import com.posapp.util.ReceiptPrinterUtil;
import com.posapp.util.ReceiptPrinterUtil.ReceiptData;
import com.posapp.util.ReceiptPrinterUtil.ReceiptLineItem;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for sales operations (cart, checkout, payment).
 * 
 * WHY THIS EXISTS:
 * This is the CORE of the POS system. Every customer transaction flows
 * through this controller. It manages:
 * 
 * 1. THE CART: Adding/removing items, changing quantities
 * 2. THE CALCULATION: Subtotal, tax, total
 * 3. THE CHECKOUT: Payment processing, receipt generation
 * 4. THE SALE: Saving to database, updating stock, printing receipt
 * 
 * STATE MANAGEMENT:
 * This controller maintains the "current sale" (the cart).
 * There is only ONE active cart at a time.
 * When a sale is completed, a new empty cart is created.
 * 
 * FLOW OF A SALE:
 * 1. Customer orders → Barista searches product → addToCart()
 * 2. Cart updates → subtotal/tax/total recalculated automatically
 * 3. Customer pays → checkout() called with payment method
 * 4. Sale saved to database → stock updated (by DB trigger)
 * 5. Receipt printed → new empty cart created
 * 
 * @author Chin Menghong - Team Leader
 */
public class SalesController {
    
    private final ProductDAO productDAO;
    private final SaleDAO saleDAO;
    private final AuthController authController;
    
    // The current sale (cart) being built
    private Sale currentSale;
    
    /**
     * Constructor with dependency injection.
     * 
     * @param productDAO For looking up product prices and stock
     * @param saleDAO For saving completed sales
     * @param authController To know who's logged in (the cashier)
     */
    public SalesController(ProductDAO productDAO, SaleDAO saleDAO, 
                          AuthController authController) {
        this.productDAO = productDAO;
        this.saleDAO = saleDAO;
        this.authController = authController;
        this.currentSale = createNewSale();
    }
    
    /**
     * Creates a new empty sale (cart).
     * Called when the system starts and after each completed sale.
     */
    private Sale createNewSale() {
        User currentUser = authController.getCurrentUser();
        Sale sale = new Sale();
        if (currentUser != null) {
            sale.setUserId(currentUser.getId());
            sale.setCashierName(currentUser.getDisplayName());
        }
        return sale;
    }
    
    /**
     * Adds a product to the current cart.
     * 
     * THIS IS THE MOST-USED METHOD IN THE POS SYSTEM.
     * Called every time a barista adds a drink to an order.
     * 
     * LOGIC:
     * - If the product is ALREADY in the cart, increase its quantity
     * - If the product is NEW to the cart, add it as a new line item
     * - Recalculate totals after adding
     * 
     * @param product The product to add
     * @param quantity How many to add (default: 1)
     * @throws IllegalStateException if product is out of stock
     */
    public void addToCart(Product product, int quantity) {
        addToCart(product, quantity, "100");
    }
    
    public void addToCart(Product product, String sugarLevel) {
        addToCart(product, 1, sugarLevel);
    }
    
    public void addToCart(Product product, int quantity, String sugarLevel) {
        // Safety check: Is there enough stock?
        if (product.getStock() < quantity) {
            throw new IllegalStateException(
                "Not enough stock for " + product.getName() + 
                ". Available: " + product.getStock());
        }
        
        String normalizedSugar = sugarLevel != null && !sugarLevel.trim().isEmpty() ? sugarLevel.trim() : "100";
        
        // Check if this product and sugar level already exists in the cart
        boolean found = false;
        for (SaleItem item : currentSale.getItems()) {
            if (item.getProductId().equals(product.getId()) &&
                item.getSugarLevel().equals(normalizedSugar)) {
                item.setQuantity(item.getQuantity() + quantity);
                found = true;
                System.out.println("🛒 Updated cart: " + product.getName() + 
                    " (" + normalizedSugar + "% sugar) ×" + item.getQuantity());
                break;
            }
        }
        
        if (!found) {
            // New product / sugar combination - add as new line item
            SaleItem newItem = new SaleItem(product, quantity, normalizedSugar);
            currentSale.addItem(newItem);
            System.out.println("🛒 Added to cart: " + product.getName() + 
                " (" + normalizedSugar + "% sugar) ×" + quantity + " @ $" + product.getPrice());
        }
        
        // Recalculate totals
        currentSale.calculateTotals();
    }
    
    /**
     * Adds a single unit of a product to the cart.
     * Convenience method for the "Add to Cart" button.
     * 
     * @param product The product to add
     */
    public void addToCart(Product product) {
        addToCart(product, 1);
    }
    
    public void updateItemSugarLevel(int index, String sugarLevel) {
        if (index < 0 || index >= currentSale.getItems().size()) {
            return;
        }
        SaleItem item = currentSale.getItems().get(index);
        String normalizedSugar = sugarLevel != null && !sugarLevel.trim().isEmpty() ? sugarLevel.trim() : "100";
        if (item.getSugarLevel().equals(normalizedSugar)) {
            return;
        }
        
        SaleItem duplicate = null;
        for (SaleItem other : currentSale.getItems()) {
            if (other != item &&
                other.getProductId().equals(item.getProductId()) &&
                other.getSugarLevel().equals(normalizedSugar)) {
                duplicate = other;
                break;
            }
        }
        
        if (duplicate != null) {
            duplicate.setQuantity(duplicate.getQuantity() + item.getQuantity());
            currentSale.removeItem(index);
            System.out.println("🍬 Merged sugar level change into existing item: " + item.getProductName() +
                " (" + normalizedSugar + "% sugar)");
        } else {
            item.setSugarLevel(normalizedSugar);
            System.out.println("🍬 Updated sugar level: " + item.getProductName() +
                " → " + normalizedSugar + "%");
        }
        currentSale.calculateTotals();
    }
    
    /**
     * Removes an item from the cart by its index.
     * 
     * @param index The position of the item in the cart list
     */
    public void removeFromCart(int index) {
        if (index >= 0 && index < currentSale.getItems().size()) {
            SaleItem removed = currentSale.getItems().get(index);
            currentSale.removeItem(index);
            System.out.println("🗑️ Removed from cart: " + removed.getProductName());
        }
    }
    
    /**
     * Increases the quantity of a cart item by 1.
     * 
     * @param index The position of the item in the cart list
     * @throws IllegalStateException if not enough stock
     */
    public void increaseQuantity(int index) {
        if (index >= 0 && index < currentSale.getItems().size()) {
            SaleItem item = currentSale.getItems().get(index);
            
            // Check stock before increasing
            Product product = productDAO.findById(item.getProductId()).orElse(null);
            if (product != null && product.getStock() < item.getQuantity() + 1) {
                throw new IllegalStateException(
                    "Not enough stock! Only " + product.getStock() + " available.");
            }
            
            item.incrementQuantity();
            currentSale.calculateTotals();
            System.out.println("➕ Increased: " + item.getProductName() + 
                " ×" + item.getQuantity());
        }
    }
    
    /**
     * Decreases the quantity of a cart item by 1.
     * If quantity becomes 0, the item is removed.
     * 
     * @param index The position of the item in the cart list
     */
    public void decreaseQuantity(int index) {
        if (index >= 0 && index < currentSale.getItems().size()) {
            SaleItem item = currentSale.getItems().get(index);
            
            if (item.getQuantity() <= 1) {
                // If only 1 left, remove it entirely
                removeFromCart(index);
            } else {
                item.decrementQuantity();
                currentSale.calculateTotals();
                System.out.println("➖ Decreased: " + item.getProductName() + 
                    " ×" + item.getQuantity());
            }
        }
    }
    
    /**
     * Clears all items from the cart.
     * Used when "Clear Cart" or "Cancel Sale" is clicked.
     */
    public void clearCart() {
        currentSale.clearItems();
        System.out.println("🗑️ Cart cleared");
    }
    
    /**
     * Processes a cash payment and completes the sale.
     * 
     * FLOW:
     * 1. Validate cart is not empty
     * 2. Calculate change
     * 3. Set payment info on the sale
     * 4. Save the sale to database
     * 5. Print receipt
     * 6. Create a new empty cart for the next customer
     * 
     * @param amountPaid How much cash the customer gave
     * @return The completed Sale object
     * @throws IllegalStateException if cart is empty
     */
    public Sale checkoutCash(BigDecimal amountPaid) {
        // Validate: Can't checkout an empty cart
        if (currentSale.isEmpty()) {
            throw new IllegalStateException("Cart is empty! Add items before checkout.");
        }
        
        // Set payment details
        currentSale.setPaymentMethod("cash");
        currentSale.setAmountPaid(amountPaid);
        // Change is auto-calculated in Sale.setAmountPaid()
        
        BigDecimal change = currentSale.getChange();
        BigDecimal total = currentSale.getTotal();
        
        // Validate: Customer must pay enough
        if (amountPaid.compareTo(total) < 0) {
            throw new IllegalStateException(
                "Insufficient payment! Total is " + CurrencyUtil.format(total) + 
                ", but received " + CurrencyUtil.format(amountPaid));
        }
        
        // Save the sale to the database
        Sale completedSale = saleDAO.save(currentSale);
        
        System.out.println("💵 CASH SALE: " + completedSale.getInvoiceNumber() + 
            " | Total: " + CurrencyUtil.format(total) + 
            " | Paid: " + CurrencyUtil.format(amountPaid) + 
            " | Change: " + CurrencyUtil.format(change));
        
        // Print the receipt
        printReceipt(completedSale);
        
        // Reset cart for next customer
        currentSale = createNewSale();
        
        return completedSale;
    }
    
    /**
     * Processes a card payment and completes the sale.
     * 
     * @param cardLast4Digits Last 4 digits of the card (for reference)
     * @return The completed Sale object
     */
    public Sale checkoutCard(String cardLast4Digits) {
        // Validate: Can't checkout an empty cart
        if (currentSale.isEmpty()) {
            throw new IllegalStateException("Cart is empty! Add items before checkout.");
        }
        
        // For card payments, amount paid = total (exact payment)
        BigDecimal total = currentSale.getTotal();
        
        // Set payment details
        currentSale.setPaymentMethod("card");
        currentSale.setPaymentReference("****" + cardLast4Digits);
        currentSale.setAmountPaid(total);
        // Change is 0 for card payments
        
        // Save the sale
        Sale completedSale = saleDAO.save(currentSale);
        
        System.out.println("💳 CARD SALE: " + completedSale.getInvoiceNumber() + 
            " | Total: " + CurrencyUtil.format(total) + 
            " | Card: ****" + cardLast4Digits);
        
        // Print receipt
        printReceipt(completedSale);
        
        // Reset cart
        currentSale = createNewSale();
        
        return completedSale;
    }
    
    /**
     * Prints the receipt for a completed sale.
     * Uses ReceiptPrinterUtil for formatting and hardware communication.
     * 
     * @param sale The completed sale to print a receipt for
     */
    private void printReceipt(Sale sale) {
        try {
            // Build receipt data from the sale
            List<ReceiptLineItem> receiptItems = new ArrayList<>();
            for (SaleItem item : sale.getItems()) {
                receiptItems.add(new ReceiptLineItem(
                    item.getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getTotalPrice(),
                    item.getSugarLevel()
                ));
            }
            
            // Build the complete receipt
            ReceiptData receiptData = new ReceiptData.Builder()
                .invoiceNumber(sale.getInvoiceNumber())
                .cashierName(sale.getCashierName())
                .paymentMethod(sale.getPaymentMethod())
                .subtotal(sale.getSubtotal())
                .tax(sale.getTax())
                .total(sale.getTotal())
                .amountPaid(sale.getAmountPaid())
                .change(sale.getChange())
                .items(receiptItems)
                .build();
            
            // Format the receipt text
            String receiptText = ReceiptPrinterUtil.formatReceipt(receiptData);
            
            // Print to the thermal printer
            // This runs in a background thread to avoid freezing UI
            new Thread(() -> {
                boolean printed = ReceiptPrinterUtil.print(receiptText);
                if (!printed) {
                    System.err.println("⚠️ Failed to print receipt. " +
                        "Please check printer connection.");
                }
            }).start();
            
        } catch (Exception e) {
            System.err.println("Error printing receipt: " + e.getMessage());
            // Don't throw - the sale is already saved. Printing failure
            // shouldn't undo the sale.
        }
    }
    
    /**
     * Gets the current cart (sale in progress).
     * Used by the POSPanel to display cart contents.
     * 
     * @return The current sale/cart
     */
    public Sale getCurrentSale() {
        return currentSale;
    }
    
    /**
     * Gets the subtotal of the current cart.
     * 
     * @return Current subtotal (before tax)
     */
    public BigDecimal getSubtotal() {
        return currentSale.getSubtotal();
    }
    
    /**
     * Gets the tax amount of the current cart.
     * 
     * @return Current tax amount
     */
    public BigDecimal getTax() {
        return currentSale.getTax();
    }
    
    /**
     * Gets the total of the current cart (subtotal + tax).
     * 
     * @return Current total
     */
    public BigDecimal getTotal() {
        return currentSale.getTotal();
    }
    
    /**
     * Gets the number of items in the cart.
     * 
     * @return Total item count
     */
    public int getItemCount() {
        return currentSale.getItemCount();
    }
    
    /**
     * Checks if the cart is empty.
     * 
     * @return true if no items in cart
     */
    public boolean isCartEmpty() {
        return currentSale.isEmpty();
    }
}