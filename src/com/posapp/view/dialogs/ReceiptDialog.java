package com.posapp.view.dialogs;

import com.posapp.model.Sale;
import com.posapp.model.SaleItem;
import com.posapp.util.CurrencyUtil;
import com.posapp.util.ReceiptPrinterUtil;
import com.posapp.util.ReceiptPrinterUtil.ReceiptData;
import com.posapp.util.ReceiptPrinterUtil.ReceiptLineItem;
<<<<<<< HEAD
=======

import javax.swing.*;
import javax.swing.border.EmptyBorder;
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
<<<<<<< HEAD
import javax.swing.*;
import javax.swing.border.EmptyBorder;
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4

/**
 * Receipt Dialog - Displays receipt after a completed sale.
 * 
 * WHY THIS EXISTS:
 * After every sale, the customer (and barista) need to see:
 * - What was purchased
 * - How much was paid
 * - The change (for cash payments)
 * 
 * This dialog shows a nicely formatted receipt and offers
 * a "Print" button to send it to the thermal printer.
 * 
 * @author POS Team
 */
public class ReceiptDialog extends JDialog {
    
    private final Sale sale;
    
    private static final Color CAFE_BROWN = new Color(101, 67, 33);
    private static final Color CAFE_CREAM = new Color(255, 248, 231);
    
    /**
     * Constructor.
     * 
     * @param parent The parent frame
     * @param sale The completed sale to display
     */
    public ReceiptDialog(JFrame parent, Sale sale) {
        super(parent, "🧾 Receipt - " + sale.getInvoiceNumber(), true);
        this.sale = sale;
        
        initComponents();
        
        setSize(420, 600);
        setLocationRelativeTo(parent);
        setResizable(false);
    }
    
    /**
     * Builds the receipt display.
     */
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));
        
        // ===== HEADER =====
        JPanel headerPanel = new JPanel(new GridLayout(4, 1));
        headerPanel.setBackground(Color.WHITE);
        
        JLabel cafeLabel = new JLabel("☕ SIEM REAP CAFÉ", JLabel.CENTER);
<<<<<<< HEAD
        cafeLabel.setFont(new Font("Work Sans", Font.BOLD, 18));
        cafeLabel.setForeground(CAFE_BROWN);
        
        JLabel addressLabel = new JLabel("123 Main Street, Siem Reap", JLabel.CENTER);
        addressLabel.setFont(new Font("Work Sans", Font.PLAIN, 11));
        addressLabel.setForeground(Color.GRAY);
        
        JLabel invoiceLabel = new JLabel("Invoice: " + sale.getInvoiceNumber(), JLabel.CENTER);
        invoiceLabel.setFont(new Font("Work Sans", Font.BOLD, 14));
=======
        cafeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        cafeLabel.setForeground(CAFE_BROWN);
        
        JLabel addressLabel = new JLabel("123 Main Street, Siem Reap", JLabel.CENTER);
        addressLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        addressLabel.setForeground(Color.GRAY);
        
        JLabel invoiceLabel = new JLabel("Invoice: " + sale.getInvoiceNumber(), JLabel.CENTER);
        invoiceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        JLabel dateLabel = new JLabel(sdf.format(sale.getSaleTime() != null ? 
            sale.getSaleTime() : new Date()), JLabel.CENTER);
<<<<<<< HEAD
        dateLabel.setFont(new Font("Work Sans", Font.PLAIN, 11));
=======
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        dateLabel.setForeground(Color.GRAY);
        
        headerPanel.add(cafeLabel);
        headerPanel.add(addressLabel);
        headerPanel.add(invoiceLabel);
        headerPanel.add(dateLabel);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // ===== ITEMS LIST =====
        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(Color.WHITE);
        itemsPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Color.LIGHT_GRAY));
        
        // Column header
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setBackground(Color.WHITE);
        headerRow.add(new JLabel("Item"), BorderLayout.WEST);
        JPanel rightHeader = new JPanel(new GridLayout(1, 3));
        rightHeader.setBackground(Color.WHITE);
        rightHeader.add(new JLabel("Qty", JLabel.CENTER));
        rightHeader.add(new JLabel("Price", JLabel.CENTER));
        rightHeader.add(new JLabel("Total", JLabel.RIGHT));
        headerRow.add(rightHeader, BorderLayout.EAST);
        itemsPanel.add(headerRow);
        
        itemsPanel.add(Box.createVerticalStrut(5));
        
        // Each item
        for (SaleItem item : sale.getItems()) {
            JPanel itemRow = new JPanel(new BorderLayout());
            itemRow.setBackground(Color.WHITE);
            
            JLabel nameLabel = new JLabel(item.getProductName());
<<<<<<< HEAD
            nameLabel.setFont(new Font("Work Sans", Font.PLAIN, 13));
=======
            nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            
            JPanel itemDetails = new JPanel(new GridLayout(1, 3));
            itemDetails.setBackground(Color.WHITE);
            itemDetails.add(new JLabel(String.valueOf(item.getQuantity()), JLabel.CENTER));
            itemDetails.add(new JLabel(CurrencyUtil.format(item.getUnitPrice()), JLabel.CENTER));
            itemDetails.add(new JLabel(CurrencyUtil.format(item.getTotalPrice()), JLabel.RIGHT));
            
            itemRow.add(nameLabel, BorderLayout.WEST);
            itemRow.add(itemDetails, BorderLayout.EAST);
            itemsPanel.add(itemRow);
            itemsPanel.add(Box.createVerticalStrut(3));
        }
        
        JScrollPane scrollPane = new JScrollPane(itemsPanel);
        scrollPane.setPreferredSize(new Dimension(350, 200));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // ===== TOTALS =====
        JPanel totalsPanel = new JPanel(new GridBagLayout());
        totalsPanel.setBackground(Color.WHITE);
        totalsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(3, 5, 3, 5);
        
        addTotalRow(totalsPanel, gbc, 0, "Subtotal:", sale.getSubtotal(), false);
        addTotalRow(totalsPanel, gbc, 1, "Tax (10%):", sale.getTax(), false);
        addTotalRow(totalsPanel, gbc, 2, "TOTAL:", sale.getTotal(), true);
        
        // Payment info
        gbc.gridy = 3;
        gbc.gridx = 0;
        JLabel paymentLabel = new JLabel("Payment:");
<<<<<<< HEAD
        paymentLabel.setFont(new Font("Work Sans", Font.PLAIN, 13));
=======
        paymentLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        totalsPanel.add(paymentLabel, gbc);
        
        gbc.gridx = 1;
        JLabel paymentValue = new JLabel(sale.getPaymentMethod().toUpperCase());
<<<<<<< HEAD
        paymentValue.setFont(new Font("Work Sans", Font.PLAIN, 13));
=======
        paymentValue.setFont(new Font("Segoe UI", Font.PLAIN, 13));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        totalsPanel.add(paymentValue, gbc);
        
        if ("cash".equalsIgnoreCase(sale.getPaymentMethod())) {
            addTotalRow(totalsPanel, gbc, 4, "Received:", sale.getAmountPaid(), false);
            addTotalRow(totalsPanel, gbc, 5, "Change:", sale.getChange(), false);
        }
        
        mainPanel.add(totalsPanel, BorderLayout.SOUTH);
        
        // ===== BUTTONS =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton printButton = new JButton("🖨️ Print Receipt");
<<<<<<< HEAD
        printButton.setFont(new Font("Work Sans", Font.BOLD, 14));
=======
        printButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        printButton.setBackground(CAFE_BROWN);
        printButton.setForeground(Color.WHITE);
        printButton.setFocusPainted(false);
        printButton.addActionListener(e -> printReceipt());
        
        JButton closeButton = new JButton("✅ Close");
<<<<<<< HEAD
        closeButton.setFont(new Font("Work Sans", Font.PLAIN, 14));
=======
        closeButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(printButton);
        buttonPanel.add(closeButton);
        
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);
        
        setContentPane(mainPanel);
    }
    
    /**
     * Helper to add a total row to the totals panel.
     */
    private void addTotalRow(JPanel panel, GridBagConstraints gbc, int row, 
                            String label, java.math.BigDecimal value, boolean isBold) {
        gbc.gridy = row;
        gbc.gridx = 0;
        JLabel labelComp = new JLabel(label);
<<<<<<< HEAD
        labelComp.setFont(new Font("Work Sans", isBold ? Font.BOLD : Font.PLAIN, isBold ? 16 : 13));
=======
        labelComp.setFont(new Font("Segoe UI", isBold ? Font.BOLD : Font.PLAIN, isBold ? 16 : 13));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        panel.add(labelComp, gbc);
        
        gbc.gridx = 1;
        JLabel valueComp = new JLabel(CurrencyUtil.format(value));
<<<<<<< HEAD
        valueComp.setFont(new Font("Work Sans", isBold ? Font.BOLD : Font.PLAIN, isBold ? 16 : 13));
=======
        valueComp.setFont(new Font("Segoe UI", isBold ? Font.BOLD : Font.PLAIN, isBold ? 16 : 13));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        valueComp.setHorizontalAlignment(JLabel.RIGHT);
        if (isBold) {
            valueComp.setForeground(CAFE_BROWN);
        }
        panel.add(valueComp, gbc);
    }
    
    /**
     * Prints the receipt to the thermal printer.
     */
    private void printReceipt() {
        try {
            // Build receipt data
            List<ReceiptLineItem> items = new ArrayList<>();
            for (SaleItem item : sale.getItems()) {
                items.add(new ReceiptLineItem(
                    item.getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getTotalPrice()
                ));
            }
            
            ReceiptData data = new ReceiptData.Builder()
                .invoiceNumber(sale.getInvoiceNumber())
                .cashierName(sale.getCashierName())
                .paymentMethod(sale.getPaymentMethod())
                .subtotal(sale.getSubtotal())
                .tax(sale.getTax())
                .total(sale.getTotal())
                .amountPaid(sale.getAmountPaid())
                .change(sale.getChange())
                .items(items)
                .build();
            
            String receiptText = ReceiptPrinterUtil.formatReceipt(data);
            
            // Print in background
            new Thread(() -> {
                boolean success = ReceiptPrinterUtil.print(receiptText);
                if (success) {
                    SwingUtilities.invokeLater(() -> 
                        JOptionPane.showMessageDialog(this, 
                            "Receipt printed successfully!", 
                            "Print", JOptionPane.INFORMATION_MESSAGE));
                } else {
                    SwingUtilities.invokeLater(() -> 
                        JOptionPane.showMessageDialog(this,
                            "Failed to print. Check printer connection.",
                            "Print Error", JOptionPane.ERROR_MESSAGE));
                }
            }).start();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error printing: " + e.getMessage(),
                "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}