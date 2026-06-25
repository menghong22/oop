package com.posapp.util;

import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Copies;

public class ReceiptPrinterUtil {
    
    private static final String CAFE_NAME = "☕ SIEM REAP CAFÉ";
    private static final String CAFE_ADDRESS = "123 Main Street, Siem Reap";
    private static final String CAFE_PHONE = "Tel: 012-345-678";
    private static final String CAFE_FOOTER = "Thank You! Please Come Again ☺";
    
    private static final int PAPER_WIDTH_CHARS = 32;
    
    private static final SimpleDateFormat DATE_FORMAT = 
            new SimpleDateFormat("dd MMM yyyy");
    private static final SimpleDateFormat TIME_FORMAT = 
            new SimpleDateFormat("HH:mm:ss");
    
    public static class ReceiptData {
        private String invoiceNumber;
        private String cashierName;
        private String paymentMethod;
        private BigDecimal subtotal;
        private BigDecimal tax;
        private BigDecimal total;
        private BigDecimal amountPaid;
        private BigDecimal change;
        private List<ReceiptLineItem> items;
        
        private ReceiptData() {}
        
        public String getInvoiceNumber() { return invoiceNumber; }
        public String getCashierName() { return cashierName; }
        public String getPaymentMethod() { return paymentMethod; }
        public BigDecimal getSubtotal() { return subtotal; }
        public BigDecimal getTax() { return tax; }
        public BigDecimal getTotal() { return total; }
        public BigDecimal getAmountPaid() { return amountPaid; }
        public BigDecimal getChange() { return change; }
        public List<ReceiptLineItem> getItems() { return items; }
        
        public static class Builder {
            private ReceiptData receipt = new ReceiptData();
            
            public Builder invoiceNumber(String val) { 
                receipt.invoiceNumber = val; return this; 
            }
            public Builder cashierName(String val) { 
                receipt.cashierName = val; return this; 
            }
            public Builder paymentMethod(String val) { 
                receipt.paymentMethod = val; return this; 
            }
            public Builder subtotal(BigDecimal val) { 
                receipt.subtotal = val; return this; 
            }
            public Builder tax(BigDecimal val) { 
                receipt.tax = val; return this; 
            }
            public Builder total(BigDecimal val) { 
                receipt.total = val; return this; 
            }
            public Builder amountPaid(BigDecimal val) { 
                receipt.amountPaid = val; return this; 
            }
            public Builder change(BigDecimal val) { 
                receipt.change = val; return this; 
            }
            public Builder items(List<ReceiptLineItem> val) { 
                receipt.items = val; return this; 
            }
            public ReceiptData build() { 
                return receipt; 
            }
        }
    }

    // DEPRECATED - This method shows a print dialog which we want to avoid
    // Keep it but don't call it automatically
    @Deprecated
    public static void printWithDialog(String receiptText) {
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPrintable(new ReceiptPrintable(receiptText));
            
            // This shows the print dialog - we want to avoid this
            if (job.printDialog()) {
                System.out.println(receiptText);
                job.print();
                System.out.println("Receipt sent to printer/PDF");
            } else {
                System.out.println("Print cancelled");
            }
        } catch (PrinterException e) {
            System.err.println("Print error: " + e.getMessage());
        }
    }
    
    /**
     * NEW METHOD - Prints without showing any dialog
     * This is the method you should use from ReceiptDialog
     */
    public static boolean printWithoutDialog(String receiptText, String printerName) {
        try {
            PrintService printer = findPrinter(printerName);
            
            if (printer == null) {
                System.err.println("❌ No printer found!");
                return false;
            }
            
            System.out.println("🖨️ Printing to: " + printer.getName());
            
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPrintService(printer);
            job.setPrintable(new ReceiptPrintable(receiptText));
            
            PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
            attributes.add(new Copies(1));
            
            job.print(attributes);
            
            System.out.println("✅ Receipt printed successfully!");
            return true;
            
        } catch (PrinterException e) {
            System.err.println("❌ Print error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Keep existing print method for backward compatibility
    public static boolean print(String receiptText, String printerName) {
        try {
            PrintService printer = findPrinter(printerName);
            
            if (printer == null) {
                System.err.println("❌ No printer found! " +
                    "Please connect a printer and try again.");
                return false;
            }
            
            System.out.println("🖨️ Printing to: " + printer.getName());
            
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPrintService(printer);
            job.setPrintable(new ReceiptPrintable(receiptText));
            
            PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
            attributes.add(new Copies(1));
            
            job.print(attributes);
            
            System.out.println("✅ Receipt printed successfully!");
            return true;
            
        } catch (PrinterException e) {
            System.err.println("❌ Print error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public static class ReceiptLineItem {
        private String productName;
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
        private String sugarLevel;
        
        public ReceiptLineItem(String productName, int quantity, 
                               BigDecimal unitPrice, BigDecimal totalPrice,
                               String sugarLevel) {
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.totalPrice = totalPrice;
            this.sugarLevel = sugarLevel != null && !sugarLevel.trim().isEmpty() ? sugarLevel : "100";
        }
        
        public String getProductName() { return productName; }
        public int getQuantity() { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public BigDecimal getTotalPrice() { return totalPrice; }
        public String getSugarLevel() { return sugarLevel; }
    }
    
    public static String formatReceipt(ReceiptData data) {
        StringBuilder sb = new StringBuilder();
        String line = repeatChar("─", PAPER_WIDTH_CHARS);
        String thinLine = repeatChar("·", PAPER_WIDTH_CHARS);
        
        sb.append("\n\n");
        sb.append(centerText(CAFE_NAME)).append("\n");
        sb.append(centerText(CAFE_ADDRESS)).append("\n");
        sb.append(centerText(CAFE_PHONE)).append("\n");
        sb.append(line).append("\n");
        
        Date now = new Date();
        sb.append("Date: ").append(DATE_FORMAT.format(now)).append("\n");
        sb.append("Time: ").append(TIME_FORMAT.format(now)).append("\n");
        sb.append(String.format("%-15s %s", "Invoice:", data.getInvoiceNumber())).append("\n");
        sb.append(String.format("%-15s %s", "Cashier:", data.getCashierName())).append("\n");
        sb.append(line).append("\n");
        
        sb.append(String.format("%-16s %4s %8s", "ITEM", "QTY", "PRICE")).append("\n");
        sb.append(line).append("\n");
        
        for (ReceiptLineItem item : data.getItems()) {
            String name = truncate(item.getProductName(), 16);
            String qty = String.valueOf(item.getQuantity());
            String total = CurrencyUtil.formatPlain(item.getTotalPrice());
            
            sb.append(String.format("%-16s %4s %8s", name, qty, total)).append("\n");

            if (item.getSugarLevel() != null && !item.getSugarLevel().equals("100")) {
                String sugarText = "  " + item.getSugarLevel() + "% sugar";
                sb.append(truncate(sugarText, PAPER_WIDTH_CHARS)).append("\n");
            }
            
            if (item.getQuantity() > 1) {
                sb.append(String.format("  (%s × %s)", 
                    item.getQuantity(), 
                    CurrencyUtil.formatPlain(item.getUnitPrice()))).append("\n");
            }
        }
        
        sb.append(line).append("\n\n");
        sb.append(String.format("%-20s %11s", "SUBTOTAL:", 
            CurrencyUtil.formatPlain(data.getSubtotal()))).append("\n");
        sb.append(String.format("%-20s %11s", "TAX (10%):", 
            CurrencyUtil.formatPlain(data.getTax()))).append("\n");
        sb.append(String.format("%-20s %11s", "TOTAL:", 
            CurrencyUtil.formatPlain(data.getTotal()))).append("\n");
        sb.append(thinLine).append("\n");
        
        sb.append(String.format("%-20s %11s", "PAYMENT:", 
            data.getPaymentMethod().toUpperCase())).append("\n");
        sb.append(String.format("%-20s %11s", "AMOUNT PAID:", 
            CurrencyUtil.formatPlain(data.getAmountPaid()))).append("\n");
        sb.append(String.format("%-20s %11s", "CHANGE:", 
            CurrencyUtil.formatPlain(data.getChange()))).append("\n");
        
        sb.append(line).append("\n");
        sb.append(centerText(CAFE_FOOTER)).append("\n");
        sb.append("\n\n\n\n");
        
        return sb.toString();
    }
    
    private static PrintService findPrinter(String printerName) {
        PrintService[] printers = PrintServiceLookup.lookupPrintServices(null, null);
        
        if (printers.length == 0) {
            return null;
        }
        
        if (printerName != null && !printerName.trim().isEmpty()) {
            for (PrintService printer : printers) {
                if (printer.getName().toLowerCase()
                        .contains(printerName.toLowerCase())) {
                    return printer;
                }
            }
            System.out.println("⚠️ Specified printer '" + printerName + 
                "' not found. Trying auto-detect...");
        }
        
        String[] thermalKeywords = {"thermal", "receipt", "pos", "tm-t", "xp-", "58", "80"};
        for (PrintService printer : printers) {
            String name = printer.getName().toLowerCase();
            for (String keyword : thermalKeywords) {
                if (name.contains(keyword)) {
                    System.out.println("🖨️ Auto-detected thermal printer: " + 
                        printer.getName());
                    return printer;
                }
            }
        }
        
        PrintService defaultPrinter = PrintServiceLookup.lookupDefaultPrintService();
        if (defaultPrinter != null) {
            System.out.println("🖨️ Using default printer: " + defaultPrinter.getName());
            return defaultPrinter;
        }
        
        System.out.println("🖨️ Using first available printer: " + printers[0].getName());
        return printers[0];
    }
    
    public static String[] listAvailablePrinters() {
        PrintService[] printers = PrintServiceLookup.lookupPrintServices(null, null);
        String[] names = new String[printers.length];
        for (int i = 0; i < printers.length; i++) {
            names[i] = printers[i].getName();
        }
        return names;
    }
    
    public static boolean isPrinterAvailable() {
        return PrintServiceLookup.lookupPrintServices(null, null).length > 0;
    }
    
    private static String centerText(String text) {
        if (text.length() >= PAPER_WIDTH_CHARS) {
            return text;
        }
        int padding = (PAPER_WIDTH_CHARS - text.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < padding; i++) {
            sb.append(" ");
        }
        sb.append(text);
        return sb.toString();
    }
    
    private static String repeatChar(String ch, int times) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < times; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }
    
    private static String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 1) + "…";
    }
    
    private static java.math.BigDecimal BigDecimal(double val) {
        return java.math.BigDecimal.valueOf(val);
    }
}

class ReceiptPrintable implements Printable {
    
    private final String receiptText;
    private static final Font RECEIPT_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 7);
    
    public ReceiptPrintable(String receiptText) {
        this.receiptText = receiptText;
    }
    
    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) 
            throws PrinterException {
        
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }
        
        Graphics2D g2d = (Graphics2D) graphics;
        g2d.setFont(RECEIPT_FONT);
        
        int x = (int) pageFormat.getImageableX() + 5;
        int y = (int) pageFormat.getImageableY() + 10;
        int lineHeight = g2d.getFontMetrics().getHeight();
        
        String[] lines = receiptText.split("\n");
        for (String line : lines) {
            g2d.drawString(line, x, y);
            y += lineHeight;
        }
        
        return PAGE_EXISTS;
    }
}