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

/**
 * Utility class for printing receipts to a thermal printer.
 * 
 * WHY THIS EXISTS:
 * A real café POS system MUST print paper receipts. This utility
 * handles all the Java printing logic so the rest of the application
 * just calls ReceiptPrinterUtil.print(receiptText) and it works.
 * 
 * SUPPORTED PRINTERS:
 * - Any printer installed on the system (USB, Network, Bluetooth)
 * - Tested with: Epson TM-T20, Xprinter XP-58, generic 58mm thermal printers
 * 
 * PAPER SIZE:
 * - 58mm thermal paper (standard for cafés): 58mm wide, variable height
 * - 80mm thermal paper (restaurant style): 80mm wide, variable height
 * 
 * HOW TO TEST WITHOUT A PRINTER:
 * - Install a virtual PDF printer (like Microsoft Print to PDF)
 * - The receipt will "print" to a PDF file for testing
 * 
 * @author Chin Menghong - Team Leader
 */
public class ReceiptPrinterUtil {
    
    // Café information (customize these!)
    private static final String CAFE_NAME = "☕ SIEM REAP CAFÉ";
    private static final String CAFE_ADDRESS = "123 Main Street, Siem Reap";
    private static final String CAFE_PHONE = "Tel: 012-345-678";
    private static final String CAFE_FOOTER = "Thank You! Please Come Again ☺";
    
    // Paper width in characters (for 58mm thermal paper at 12 chars/inch)
    // Adjust this if your printer uses 80mm paper
    private static final int PAPER_WIDTH_CHARS = 32;
    
    // Date format for receipts
    private static final SimpleDateFormat DATE_FORMAT = 
            new SimpleDateFormat("dd MMM yyyy");
    private static final SimpleDateFormat TIME_FORMAT = 
            new SimpleDateFormat("HH:mm:ss");
    
    /**
     * Represents a complete receipt ready to print.
     * Built using the Builder pattern for clean construction.
     */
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
        
        // Private constructor - use Builder to create
        private ReceiptData() {}
        
        // Getters
        public String getInvoiceNumber() { return invoiceNumber; }
        public String getCashierName() { return cashierName; }
        public String getPaymentMethod() { return paymentMethod; }
        public BigDecimal getSubtotal() { return subtotal; }
        public BigDecimal getTax() { return tax; }
        public BigDecimal getTotal() { return total; }
        public BigDecimal getAmountPaid() { return amountPaid; }
        public BigDecimal getChange() { return change; }
        public List<ReceiptLineItem> getItems() { return items; }
        
        /**
         * Builder class for constructing ReceiptData step by step.
         * This prevents missing fields and makes code more readable.
         */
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
    
    /**
     * Represents one line item on the receipt.
     * Simple data container.
     */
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
    
    /**
     * Formats receipt data into the text that will be printed.
     * Uses monospace-friendly formatting for proper alignment.
     * 
     * WHY TEXT INSTEAD OF GRAPHICS?
     * Thermal printers work best with plain text. Graphics printing
     * is slower and requires printer-specific drivers. Plain text
     * works with virtually every thermal printer ever made.
     * 
     * @param data The receipt data to format
     * @return Formatted receipt string ready for printing
     */
    public static String formatReceipt(ReceiptData data) {
        StringBuilder sb = new StringBuilder();
        String line = repeatChar("─", PAPER_WIDTH_CHARS);
        String thinLine = repeatChar("·", PAPER_WIDTH_CHARS);
        
        // ===== HEADER =====
        sb.append("\n\n");  // Feed paper out a bit
        sb.append(centerText(CAFE_NAME)).append("\n");
        sb.append(centerText(CAFE_ADDRESS)).append("\n");
        sb.append(centerText(CAFE_PHONE)).append("\n");
        sb.append(line).append("\n");
        
        // ===== SALE INFO =====
        Date now = new Date();
        sb.append("Date: ").append(DATE_FORMAT.format(now)).append("\n");
        sb.append("Time: ").append(TIME_FORMAT.format(now)).append("\n");
        sb.append(String.format("%-15s %s", "Invoice:", data.getInvoiceNumber())).append("\n");
        sb.append(String.format("%-15s %s", "Cashier:", data.getCashierName())).append("\n");
        sb.append(line).append("\n");
        
        // ===== ITEMS =====
        // Column headers
        sb.append(String.format("%-16s %3s %8s", "ITEM", "QTY", "PRICE")).append("\n");
        sb.append(thinLine).append("\n");
        
        // Each item
        for (ReceiptLineItem item : data.getItems()) {
            String name = truncate(item.getProductName(), 16);
            String qty = String.valueOf(item.getQuantity());
            String total = CurrencyUtil.formatPlain(item.getTotalPrice());
            
            sb.append(String.format("%-16s %3s %8s", name, qty, total)).append("\n");

            if (item.getSugarLevel() != null && !item.getSugarLevel().equals("100")) {
                String sugarText = "  " + item.getSugarLevel() + "% sugar";
                sb.append(truncate(sugarText, PAPER_WIDTH_CHARS)).append("\n");
            }
            
            // If quantity > 1, show unit price on next line
            if (item.getQuantity() > 1) {
                sb.append(String.format("  (%s × %s)", 
                    item.getQuantity(), 
                    CurrencyUtil.formatPlain(item.getUnitPrice()))).append("\n");
            }
        }
        
        // ===== TOTALS =====
        sb.append(line).append("\n");
        sb.append(String.format("%-20s %11s", "SUBTOTAL:", 
            CurrencyUtil.formatPlain(data.getSubtotal()))).append("\n");
        sb.append(String.format("%-20s %11s", "TAX (10%):", 
            CurrencyUtil.formatPlain(data.getTax()))).append("\n");
        sb.append(String.format("%-20s %11s", "TOTAL:", 
            CurrencyUtil.formatPlain(data.getTotal()))).append("\n");
        sb.append(thinLine).append("\n");
        
        // ===== PAYMENT =====
        sb.append(String.format("%-20s %11s", "PAYMENT:", 
            data.getPaymentMethod().toUpperCase())).append("\n");
        sb.append(String.format("%-20s %11s", "AMOUNT PAID:", 
            CurrencyUtil.formatPlain(data.getAmountPaid()))).append("\n");
        sb.append(String.format("%-20s %11s", "CHANGE:", 
            CurrencyUtil.formatPlain(data.getChange()))).append("\n");
        
        // ===== FOOTER =====
        sb.append(line).append("\n");
        sb.append(centerText(CAFE_FOOTER)).append("\n");
        sb.append("\n\n\n\n");  // Feed paper out for easy tear-off
        
        return sb.toString();
    }
    
    /**
     * Prints a receipt to the default thermal printer.
     * This is the MAIN method you'll call after checkout.
     * 
     * It first tries to find a thermal printer automatically.
     * If none found, it uses the system default printer.
     * 
     * @param receiptText The formatted receipt text
     * @return true if sent to printer successfully, false otherwise
     */
    public static boolean print(String receiptText) {
        return print(receiptText, null); // null = use default/auto-detected printer
    }
    
    /**
     * Prints a receipt to a specific named printer.
     * 
     * @param receiptText The formatted receipt text
     * @param printerName The name of the printer (e.g., "XP-58", "EPSON TM-T20")
     *                    Use null to auto-detect
     * @return true if sent to printer successfully, false otherwise
     */
    public static boolean print(String receiptText, String printerName) {
        try {
            PrintService printer = findPrinter(printerName);
            
            if (printer == null) {
                System.err.println("❌ No printer found! " +
                    "Please connect a printer and try again.");
                return false;
            }
            
            System.out.println("🖨️ Printing to: " + printer.getName());
            
            // Create a PrinterJob
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPrintService(printer);
            
            // Set the content to print (the receipt text)
            job.setPrintable(new ReceiptPrintable(receiptText));
            
            // Configure print attributes for thermal paper
            PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
            attributes.add(new Copies(1));
            // Note: MediaSize for 58mm paper if supported by printer
            
            // Print! (no dialog - prints immediately)
            job.print(attributes);
            
            System.out.println("✅ Receipt printed successfully!");
            return true;
            
        } catch (PrinterException e) {
            System.err.println("❌ Print error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Finds the best printer to use.
     * Priority:
     * 1. Named printer (if specified)
     * 2. Printer with "thermal", "receipt", "pos", or "58" in name
     * 3. System default printer
     * 4. Any available printer
     * 
     * @param printerName Specific printer name, or null for auto-detect
     * @return PrintService to use, or null if none available
     */
    private static PrintService findPrinter(String printerName) {
        PrintService[] printers = PrintServiceLookup.lookupPrintServices(null, null);
        
        if (printers.length == 0) {
            return null;
        }
        
        // If a specific printer name was provided, find it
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
        
        // Auto-detect: look for thermal/receipt/POS printers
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
        
        // Fall back to default printer
        PrintService defaultPrinter = PrintServiceLookup.lookupDefaultPrintService();
        if (defaultPrinter != null) {
            System.out.println("🖨️ Using default printer: " + defaultPrinter.getName());
            return defaultPrinter;
        }
        
        // Last resort: just use the first available printer
        System.out.println("🖨️ Using first available printer: " + printers[0].getName());
        return printers[0];
    }
    
    /**
     * Lists all available printers on the system.
     * Useful for debugging and for printer selection UI.
     * 
     * @return Array of printer names
     */
    public static String[] listAvailablePrinters() {
        PrintService[] printers = PrintServiceLookup.lookupPrintServices(null, null);
        String[] names = new String[printers.length];
        for (int i = 0; i < printers.length; i++) {
            names[i] = printers[i].getName();
        }
        return names;
    }
    
    /**
     * Checks if any printer is available.
     * 
     * @return true if at least one printer is connected
     */
    public static boolean isPrinterAvailable() {
        return PrintServiceLookup.lookupPrintServices(null, null).length > 0;
    }
    
    /**
     * Helper: Centers text within the paper width.
     */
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
    
    /**
     * Helper: Repeats a character n times (for drawing lines).
     */
    private static String repeatChar(String ch, int times) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < times; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }
    
    /**
     * Helper: Truncates text to fit within a column width.
     */
    private static String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 1) + "…";
    }
    
    // Need to import BigDecimal
    private static java.math.BigDecimal BigDecimal(double val) {
        return java.math.BigDecimal.valueOf(val);
    }
}

/**
 * Internal class that handles the actual printing via Java's Printable interface.
 * This renders the receipt text onto the printer's graphics context.
 */
class ReceiptPrintable implements Printable {
    
    private final String receiptText;
    private static final Font RECEIPT_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 9);
    
    public ReceiptPrintable(String receiptText) {
        this.receiptText = receiptText;
    }
    
    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) 
            throws PrinterException {
        
        // Only print one page (pageIndex 0)
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }
        
        Graphics2D g2d = (Graphics2D) graphics;
        g2d.setFont(RECEIPT_FONT);
        
        // Start position (with small margin)
        int x = 10;
        int y = 10;
        int lineHeight = g2d.getFontMetrics().getHeight();
        
        // Print each line of the receipt
        String[] lines = receiptText.split("\n");
        for (String line : lines) {
            g2d.drawString(line, x, y);
            y += lineHeight;
        }
        
        return PAGE_EXISTS;
    }
}