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
        addToCart(product, product.getName(), quantity);
    }

    public void addToCart(Product product, String displayName, int quantity) {
        if (product.getStock() < quantity) {
            throw new IllegalStateException(
                "Not enough stock for " + product.getName() + 
                ". Available: " + product.getStock());
        }
        
        boolean found = false;
        for (SaleItem item : currentSale.getItems()) {
            if (item.getProductId().equals(product.getId()) &&
                item.getProductName().equals(displayName)) {
                item.setQuantity(item.getQuantity() + quantity);
                found = true;
                break;
            }
        }
        
        if (!found) {
            SaleItem newItem = new SaleItem(product, quantity);
            if (!displayName.equals(product.getName())) {
                newItem.setProductName(displayName);
            }
            currentSale.addItem(newItem);
        }
        
        currentSale.calculateTotals();
    }
    
    public void addToCart(Product product) {
        addToCart(product, 1);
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
                    item.getTotalPrice()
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