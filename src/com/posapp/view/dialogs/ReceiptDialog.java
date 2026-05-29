package com.posapp.view.dialogs;

import com.posapp.model.Sale;
import com.posapp.model.SaleItem;
import com.posapp.util.CurrencyUtil;
import com.posapp.util.ReceiptPrinterUtil;
import com.posapp.util.ReceiptPrinterUtil.ReceiptData;
import com.posapp.util.ReceiptPrinterUtil.ReceiptLineItem;
import java.awt.*;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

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
    private String receiptText;
    
    private static final Color CAFE_BROWN = new Color(101, 67, 33);
    
    public ReceiptDialog(JFrame parent, Sale sale) {
        super(parent, "Receipt - " + sale.getInvoiceNumber(), true);
        this.sale = sale;
        
        initComponents();
        buildReceiptText();
        setSize(420, 600);
        setLocationRelativeTo(parent);
        setResizable(false);
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));
        
        JPanel headerPanel = new JPanel(new GridLayout(4, 1));
        headerPanel.setBackground(Color.WHITE);
        
        JLabel cafeLabel = new JLabel("SIEM REAP CAFE", JLabel.CENTER);
        cafeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        cafeLabel.setForeground(CAFE_BROWN);
        
        JLabel addressLabel = new JLabel("123 Main Street, Siem Reap", JLabel.CENTER);
        addressLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        addressLabel.setForeground(Color.GRAY);
        
        JLabel invoiceLabel = new JLabel("Invoice: " + sale.getInvoiceNumber(), JLabel.CENTER);
        invoiceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        JLabel dateLabel = new JLabel(sdf.format(sale.getSaleTime() != null ? 
            sale.getSaleTime() : new Date()), JLabel.CENTER);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dateLabel.setForeground(Color.GRAY);
        
        headerPanel.add(cafeLabel);
        headerPanel.add(addressLabel);
        headerPanel.add(invoiceLabel);
        headerPanel.add(dateLabel);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(Color.WHITE);
        itemsPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Color.LIGHT_GRAY));
        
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
        
        for (SaleItem item : sale.getItems()) {
            JPanel itemRow = new JPanel(new BorderLayout());
            itemRow.setBackground(Color.WHITE);
            
            JLabel nameLabel = new JLabel(item.getProductName());
            nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            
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
        
        JPanel totalsPanel = new JPanel(new GridBagLayout());
        totalsPanel.setBackground(Color.WHITE);
        totalsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(3, 5, 3, 5);
        
        addTotalRow(totalsPanel, gbc, 0, "Subtotal:", sale.getSubtotal(), false);
        addTotalRow(totalsPanel, gbc, 1, "Tax (10%):", sale.getTax(), false);
        addTotalRow(totalsPanel, gbc, 2, "TOTAL:", sale.getTotal(), true);
        
        gbc.gridy = 3;
        gbc.gridx = 0;
        JLabel paymentLabel = new JLabel("Payment:");
        paymentLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        totalsPanel.add(paymentLabel, gbc);
        
        gbc.gridx = 1;
        JLabel paymentValue = new JLabel(sale.getPaymentMethod().toUpperCase());
        paymentValue.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        totalsPanel.add(paymentValue, gbc);
        
        if ("cash".equalsIgnoreCase(sale.getPaymentMethod())) {
            addTotalRow(totalsPanel, gbc, 4, "Received:", sale.getAmountPaid(), false);
            addTotalRow(totalsPanel, gbc, 5, "Change:", sale.getChange(), false);
        }
        
        mainPanel.add(totalsPanel, BorderLayout.SOUTH);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton printButton = new JButton("Print Receipt");
        printButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        printButton.setBackground(CAFE_BROWN);
        printButton.setForeground(Color.WHITE);
        printButton.setFocusPainted(false);
        printButton.addActionListener(e -> printReceiptToPDF());
        
        JButton thermalButton = new JButton("Print to Thermal Printer");
        thermalButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        thermalButton.addActionListener(e -> printToThermalPrinter());
        
        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(printButton);
        buttonPanel.add(thermalButton);
        buttonPanel.add(closeButton);
        
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);
        
        setContentPane(mainPanel);
    }
    
    private void buildReceiptText() {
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
        
        this.receiptText = ReceiptPrinterUtil.formatReceipt(data);
    }
    
    private void printReceiptToPDF() {
        new Thread(() -> {
            try {
                PrinterJob job = PrinterJob.getPrinterJob();
                job.setPrintable(new ReceiptPrintable(receiptText));
                
                boolean doPrint = job.printDialog();
                if (doPrint) {
                    job.print();
                    SwingUtilities.invokeLater(() -> 
                        JOptionPane.showMessageDialog(this, 
                            "Receipt sent to printer!\nTip: Select 'Save as PDF' to save a digital copy.", 
                            "Print", JOptionPane.INFORMATION_MESSAGE));
                }
            } catch (PrinterException e) {
                SwingUtilities.invokeLater(() -> 
                    JOptionPane.showMessageDialog(this,
                        "Print failed: " + e.getMessage(),
                        "Print Error", JOptionPane.ERROR_MESSAGE));
            }
        }).start();
    }
    
    private void printToThermalPrinter() {
        new Thread(() -> {
            if (!ReceiptPrinterUtil.isPrinterAvailable()) {
                SwingUtilities.invokeLater(() -> 
                    JOptionPane.showMessageDialog(this,
                        "No printer found! Please connect a printer and try again.",
                        "No Printer", JOptionPane.WARNING_MESSAGE));
                return;
            }
            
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
    }
    
    private void addTotalRow(JPanel panel, GridBagConstraints gbc, int row, 
                            String label, java.math.BigDecimal value, boolean isBold) {
        gbc.gridy = row;
        gbc.gridx = 0;
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Segoe UI", isBold ? Font.BOLD : Font.PLAIN, isBold ? 16 : 13));
        panel.add(labelComp, gbc);
        
        gbc.gridx = 1;
        JLabel valueComp = new JLabel(CurrencyUtil.format(value));
        valueComp.setFont(new Font("Segoe UI", isBold ? Font.BOLD : Font.PLAIN, isBold ? 16 : 13));
        valueComp.setHorizontalAlignment(JLabel.RIGHT);
        if (isBold) {
            valueComp.setForeground(CAFE_BROWN);
        }
        panel.add(valueComp, gbc);
    }
}

class ReceiptPrintable implements java.awt.print.Printable {
    private final String receiptText;
    private static final Font RECEIPT_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 9);
    
    public ReceiptPrintable(String receiptText) {
        this.receiptText = receiptText;
    }
    
    @Override
    public int print(Graphics graphics, java.awt.print.PageFormat pageFormat, int pageIndex) 
            throws PrinterException {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }
        
        Graphics2D g2d = (Graphics2D) graphics;
        g2d.setFont(RECEIPT_FONT);
        
        int x = 10;
        int y = 10;
        int lineHeight = g2d.getFontMetrics().getHeight();
        
        String[] lines = receiptText.split("\n");
        for (String line : lines) {
            g2d.drawString(line, x, y);
            y += lineHeight;
        }
        
        return PAGE_EXISTS;
    }
}