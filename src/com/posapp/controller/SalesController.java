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

public class SalesController {
    
    private final ProductDAO productDAO;
    private final SaleDAO saleDAO;
    private final AuthController authController;
    private Sale currentSale;
    
    public SalesController(ProductDAO productDAO, SaleDAO saleDAO, 
                          AuthController authController) {
        this.productDAO = productDAO;
        this.saleDAO = saleDAO;
        this.authController = authController;
        this.currentSale = createNewSale();
    }
    
    private Sale createNewSale() {
        User currentUser = authController.getCurrentUser();
        Sale sale = new Sale();
        if (currentUser != null && currentUser.getId() != null) {
            sale.setUserId(currentUser.getId());
            sale.setCashierName(currentUser.getDisplayName());
        } else {
            // Fallback: use user ID 1 (admin) and lookup from database
            sale.setUserId(1);
            sale.setCashierName("Staff");
        }
        return sale;
    }
    
    public void addToCart(Product product, int quantity) {
        addToCart(product, quantity, "100", "M", "Normal");
    }
    
    public void addToCart(Product product, String sugarLevel) {
        addToCart(product, 1, sugarLevel, "M", "Normal");
    }
    
    public void addToCart(Product product, int quantity, String sugarLevel) {
        addToCart(product, quantity, sugarLevel, "M", "Normal");
    }
    
    public void addToCart(Product product, int quantity, String sugarLevel, String size, String iceLevel) {
        // Safety check: Is there enough stock?
        if (product.getStock() < quantity) {
            throw new IllegalStateException(
                "Not enough stock for " + product.getName() + 
                ". Available: " + product.getStock());
        }
        
        String normalizedSugar = sugarLevel != null && !sugarLevel.trim().isEmpty() ? sugarLevel.trim() : "100";
        String normalizedSize = size != null && !size.trim().isEmpty() ? size : "M";
        String normalizedIce = iceLevel != null && !iceLevel.trim().isEmpty() ? iceLevel : "Normal";
        
        // Check if this product with same sugar level, size, and ice level already exists in the cart
        boolean found = false;
        for (SaleItem item : currentSale.getItems()) {
            if (item.getProductId().equals(product.getId()) &&
                item.getSugarLevel().equals(normalizedSugar) &&
                item.getSize().equals(normalizedSize) &&
                item.getIceLevel().equals(normalizedIce)) {
                item.setQuantity(item.getQuantity() + quantity);
                found = true;
                System.out.println("🛒 Updated cart: " + product.getName() + 
                    " (" + normalizedSugar + "% sugar, " + normalizedSize + ", " + normalizedIce + " ice) ×" + item.getQuantity());
                break;
            }
        }
        
        if (!found) {
            SaleItem newItem = new SaleItem(product, quantity, normalizedSugar);
            newItem.setSize(normalizedSize);
            newItem.setIceLevel(normalizedIce);
            currentSale.addItem(newItem);
            System.out.println("🛒 Added to cart: " + product.getName() + 
                " (" + normalizedSugar + "% sugar, " + normalizedSize + ", " + normalizedIce + " ice) ×" + quantity + " @ $" + product.getPrice());
        }
        
        currentSale.calculateTotals();
    }
    
    @Deprecated
    public void addToCartOld(Product product, int quantity, String sugarLevel) {
        // Deprecated: Use addToCart(Product, int, String, String, String) instead with size and ice level
        addToCart(product, quantity, sugarLevel, "M", "Normal");
    }
    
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
    
    public void removeFromCart(int index) {
        if (index >= 0 && index < currentSale.getItems().size()) {
            currentSale.removeItem(index);
        }
    }
    
    public void increaseQuantity(int index) {
        if (index >= 0 && index < currentSale.getItems().size()) {
            SaleItem item = currentSale.getItems().get(index);
            Product product = productDAO.findById(item.getProductId()).orElse(null);
            if (product != null && product.getStock() < item.getQuantity() + 1) {
                throw new IllegalStateException(
                    "Not enough stock! Only " + product.getStock() + " available.");
            }
            item.incrementQuantity();
            currentSale.calculateTotals();
        }
    }
    
    public void decreaseQuantity(int index) {
        if (index >= 0 && index < currentSale.getItems().size()) {
            SaleItem item = currentSale.getItems().get(index);
            if (item.getQuantity() <= 1) {
                removeFromCart(index);
            } else {
                item.decrementQuantity();
                currentSale.calculateTotals();
            }
        }
    }
    
    public void clearCart() {
        currentSale.clearItems();
    }
    
    public Sale checkoutCash(BigDecimal amountPaid) {
        if (currentSale.isEmpty()) {
            throw new IllegalStateException("Cart is empty! Add items before checkout.");
        }
        
        currentSale.setPaymentMethod("cash");
        currentSale.setAmountPaid(amountPaid);
        
        BigDecimal total = currentSale.getTotal();
        
        if (amountPaid.compareTo(total) < 0) {
            throw new IllegalStateException(
                "Insufficient payment! Total is " + CurrencyUtil.format(total) + 
                ", but received " + CurrencyUtil.format(amountPaid));
        }
        
        Sale completedSale = saleDAO.save(currentSale);
        printReceipt(completedSale);
        currentSale = createNewSale();
        
        return completedSale;
    }
    
    public Sale checkoutCard(String cardLast4Digits) {
        if (currentSale.isEmpty()) {
            throw new IllegalStateException("Cart is empty! Add items before checkout.");
        }
        
        BigDecimal total = currentSale.getTotal();
        
        currentSale.setPaymentMethod("card");
        currentSale.setPaymentReference("****" + cardLast4Digits);
        currentSale.setAmountPaid(total);
        
        Sale completedSale = saleDAO.save(currentSale);
        printReceipt(completedSale);
        currentSale = createNewSale();
        
        return completedSale;
    }
    
    private void printReceipt(Sale sale) {
        try {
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
            
            String receiptText = ReceiptPrinterUtil.formatReceipt(receiptData);
            
            new Thread(() -> {
                boolean printed = ReceiptPrinterUtil.print(receiptText);
                if (!printed) {
                    System.err.println("Failed to print receipt. Please check printer connection.");
                }
            }).start();
            
        } catch (Exception e) {
            System.err.println("Error printing receipt: " + e.getMessage());
        }
    }
    
    public Sale getCurrentSale() {
        return currentSale;
    }
    
    public BigDecimal getSubtotal() {
        return currentSale.getSubtotal();
    }
    
    public BigDecimal getTax() {
        return currentSale.getTax();
    }
    
    public BigDecimal getTotal() {
        return currentSale.getTotal();
    }
    
    public int getItemCount() {
        return currentSale.getItemCount();
    }
    
    public boolean isCartEmpty() {
        return currentSale.isEmpty();
    }
}