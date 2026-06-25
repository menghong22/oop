package com.posapp.view.dialogs;

import com.posapp.model.Sale;
import com.posapp.model.SaleItem;
import com.posapp.util.CurrencyUtil;
import java.awt.*;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ReceiptDialog extends JDialog {

    private final Sale sale;

    private static final Color CAFE_BROWN = new Color(101, 67, 33);
    private static final Color CAFE_GRAY = new Color(120, 120, 120);
    private static final Color LIGHT_GRAY = new Color(230, 230, 230);

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_ITEM = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_ITEM_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TOTAL_LABEL = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_TOTAL_VALUE = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_THANKS = new Font("Segoe UI", Font.ITALIC, 14);

    private static final int RECEIPT_WIDTH = 380;

    public ReceiptDialog(JFrame parent, Sale sale) {
        super(parent, "Receipt - " + sale.getInvoiceNumber(), true);
        this.sale = sale;

        initComponents();
        setSize(450, 650);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        // ===== HEADER =====
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setAlignmentX(CENTER_ALIGNMENT);

        addCenteredLabel(headerPanel, "☕ SIEM REAP CAFÉ", FONT_TITLE, CAFE_BROWN);
        headerPanel.add(Box.createVerticalStrut(2));
        addCenteredLabel(headerPanel, "123 Main Street, Siem Reap", FONT_SUBTITLE, CAFE_GRAY);
        headerPanel.add(Box.createVerticalStrut(10));

        addCenteredLabel(headerPanel, "Invoice: " + sale.getInvoiceNumber(), FONT_ITEM_BOLD, CAFE_BROWN);
        headerPanel.add(Box.createVerticalStrut(2));

        String dateStr = "";
        if (sale.getSaleTime() != null) {
            dateStr = sale.getSaleTime().toLocalDateTime()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        }
        addCenteredLabel(headerPanel, dateStr, FONT_SUBTITLE, CAFE_GRAY);
        headerPanel.add(Box.createVerticalStrut(2));

        String cashier = sale.getCashierName() != null ? sale.getCashierName() : "Staff";
        addCenteredLabel(headerPanel, "Cashier: " + cashier, FONT_LABEL, Color.BLACK);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // ===== ITEMS PANEL =====
        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(Color.WHITE);
        itemsPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, LIGHT_GRAY));
        itemsPanel.setMaximumSize(new Dimension(RECEIPT_WIDTH, Integer.MAX_VALUE));

        itemsPanel.add(Box.createVerticalStrut(8));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setBackground(Color.WHITE);
        headerRow.setMaximumSize(new Dimension(RECEIPT_WIDTH, 20));
        headerRow.add(createLabel("Item", FONT_SUBTITLE, CAFE_GRAY), BorderLayout.WEST);
        JPanel rightLabels = new JPanel(new GridLayout(1, 3));
        rightLabels.setBackground(Color.WHITE);
        rightLabels.add(createLabel("Qty", FONT_SUBTITLE, CAFE_GRAY, SwingConstants.CENTER));
        rightLabels.add(createLabel("Price", FONT_SUBTITLE, CAFE_GRAY, SwingConstants.CENTER));
        rightLabels.add(createLabel("Total", FONT_SUBTITLE, CAFE_GRAY, SwingConstants.RIGHT));
        headerRow.add(rightLabels, BorderLayout.EAST);
        itemsPanel.add(headerRow);
        itemsPanel.add(Box.createVerticalStrut(5));
        itemsPanel.add(createThinSeparator());
        itemsPanel.add(Box.createVerticalStrut(5));

        for (SaleItem item : sale.getItems()) {
            JPanel itemRow = new JPanel(new BorderLayout());
            itemRow.setBackground(Color.WHITE);
            itemRow.setMaximumSize(new Dimension(RECEIPT_WIDTH, 22));

            StringBuilder nameBuilder = new StringBuilder(item.getProductName());
            if (item.getSize() != null && !item.getSize().equals("M")) {
                nameBuilder.append(" (").append(item.getSize()).append(")");
            }
            if (item.getSugarLevel() != null && !item.getSugarLevel().equals("100")) {
                nameBuilder.append(" [").append(item.getSugarLevel()).append("%]");
            }
            if (item.getIceLevel() != null && !item.getIceLevel().equals("Normal")) {
                nameBuilder.append(" ").append(item.getIceLevel());
            }

            itemRow.add(createLabel(nameBuilder.toString(), FONT_ITEM, Color.BLACK), BorderLayout.WEST);

            JPanel itemDetails = new JPanel(new GridLayout(1, 3));
            itemDetails.setBackground(Color.WHITE);
            itemDetails.add(createLabel(String.valueOf(item.getQuantity()), FONT_ITEM, Color.BLACK, SwingConstants.CENTER));
            itemDetails.add(createLabel(CurrencyUtil.format(item.getUnitPrice()), FONT_ITEM, Color.BLACK, SwingConstants.CENTER));
            itemDetails.add(createLabel(CurrencyUtil.format(item.getTotalPrice()), FONT_ITEM, Color.BLACK, SwingConstants.RIGHT));
            itemRow.add(itemDetails, BorderLayout.EAST);

            itemsPanel.add(itemRow);
            itemsPanel.add(Box.createVerticalStrut(3));
        }

        itemsPanel.add(Box.createVerticalStrut(5));
        itemsPanel.add(createThinSeparator());

        JScrollPane scrollPane = new JScrollPane(itemsPanel);
        scrollPane.setPreferredSize(new Dimension(RECEIPT_WIDTH, 200));
        scrollPane.setBorder(null);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // ===== TOTALS PANEL =====
        JPanel totalsPanel = new JPanel();
        totalsPanel.setLayout(new BoxLayout(totalsPanel, BoxLayout.Y_AXIS));
        totalsPanel.setBackground(Color.WHITE);
        totalsPanel.setBorder(new EmptyBorder(10, 0, 10, 0));
        totalsPanel.setMaximumSize(new Dimension(RECEIPT_WIDTH, Integer.MAX_VALUE));

        addTotalRow(totalsPanel, "Subtotal:", CurrencyUtil.format(sale.getSubtotal()), false);
        addTotalRow(totalsPanel, "Tax (10%):", CurrencyUtil.format(sale.getTax()), false);
        totalsPanel.add(Box.createVerticalStrut(5));
        totalsPanel.add(createThinSeparator());
        totalsPanel.add(Box.createVerticalStrut(5));
        addTotalRow(totalsPanel, "TOTAL:", CurrencyUtil.format(sale.getTotal()), true);

        totalsPanel.add(Box.createVerticalStrut(10));
        totalsPanel.add(createThinSeparator());
        totalsPanel.add(Box.createVerticalStrut(8));

        String paymentMethod = sale.getPaymentMethod() != null ? sale.getPaymentMethod() : "cash";
        String paymentDisplay = paymentMethod.equalsIgnoreCase("card")
                ? "Payment: CARD " + (sale.getPaymentReference() != null ? sale.getPaymentReference() : "")
                : "Payment: CASH";
        addCenteredLabel(totalsPanel, paymentDisplay, FONT_ITEM_BOLD, Color.BLACK);
        totalsPanel.add(Box.createVerticalStrut(4));

        if ("cash".equalsIgnoreCase(paymentMethod)) {
            if (sale.getAmountPaid() != null && sale.getAmountPaid().compareTo(sale.getTotal()) > 0) {
                addTotalRow(totalsPanel, "Received:", CurrencyUtil.format(sale.getAmountPaid()), false);
                addTotalRow(totalsPanel, "Change:", CurrencyUtil.format(sale.getChange()), false);
            }
        }

        totalsPanel.add(Box.createVerticalStrut(10));
        totalsPanel.add(createThinSeparator());
        totalsPanel.add(Box.createVerticalStrut(8));
        addCenteredLabel(totalsPanel, "Thank you! Please come again ☕", FONT_THANKS, CAFE_BROWN);

        mainPanel.add(totalsPanel, BorderLayout.SOUTH);

        // ===== BUTTONS =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        JButton printButton = new JButton("🖨️ Print");
        printButton.setFont(FONT_BUTTON);
        printButton.setBackground(CAFE_BROWN);
        printButton.setForeground(Color.WHITE);
        printButton.setFocusPainted(false);
        printButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        printButton.addActionListener(e -> printReceipt());

        JButton closeButton = new JButton("Close");
        closeButton.setFont(FONT_BUTTON);
        closeButton.setForeground(CAFE_BROWN);
        closeButton.setBackground(Color.WHITE);
        closeButton.setBorder(BorderFactory.createLineBorder(CAFE_BROWN, 1));
        closeButton.setFocusPainted(false);
        closeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(printButton);
        buttonPanel.add(closeButton);
        mainPanel.add(buttonPanel, BorderLayout.PAGE_END);

        setContentPane(mainPanel);
    }

    /**
     * Generates the receipt text content
     */
    private String generateReceiptText() {
        StringBuilder sb = new StringBuilder();
        sb.append("    SIEM REAP CAFE    \n");
        sb.append(" 123 Main Street, Siem Reap \n");
        sb.append("==============================\n");
        sb.append("Invoice: ").append(sale.getInvoiceNumber()).append("\n");

        String dateStr = "";
        if (sale.getSaleTime() != null) {
            dateStr = sale.getSaleTime().toLocalDateTime()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        }
        sb.append("Date: ").append(dateStr).append("\n");

        String cashier = sale.getCashierName() != null ? sale.getCashierName() : "Staff";
        sb.append("Cashier: ").append(cashier).append("\n");
        sb.append("==============================\n");
        sb.append(String.format("%-14s %2s %5s %7s\n", "Item", "Qty", "Price", "Total"));
        sb.append("------------------------------\n");

        for (SaleItem item : sale.getItems()) {
            String name = item.getProductName();
            if (name.length() > 12) name = name.substring(0, 11) + ".";
            sb.append(String.format("%-14s %2d %5s %7s\n",
                    name,
                    item.getQuantity(),
                    CurrencyUtil.format(item.getUnitPrice()),
                    CurrencyUtil.format(item.getTotalPrice())));
        }

        sb.append("------------------------------\n");
        sb.append(String.format("%-14s %14s\n", "Subtotal:", CurrencyUtil.format(sale.getSubtotal())));
        sb.append(String.format("%-14s %14s\n", "Tax (10%):", CurrencyUtil.format(sale.getTax())));
        sb.append("------------------------------\n");
        sb.append(String.format("%-14s %14s\n", "TOTAL:", CurrencyUtil.format(sale.getTotal())));
        sb.append("==============================\n");

        String paymentDisplay = sale.getPaymentMethod() != null && sale.getPaymentMethod().equalsIgnoreCase("card")
                ? "CARD " + (sale.getPaymentReference() != null ? sale.getPaymentReference() : "")
                : "CASH";
        sb.append("Payment: ").append(paymentDisplay).append("\n");

        if ("cash".equalsIgnoreCase(sale.getPaymentMethod())
                && sale.getAmountPaid() != null
                && sale.getAmountPaid().compareTo(sale.getTotal()) > 0) {
            sb.append(String.format("%-14s %14s\n", "Received:", CurrencyUtil.format(sale.getAmountPaid())));
            sb.append(String.format("%-14s %14s\n", "Change:", CurrencyUtil.format(sale.getChange())));
        }

        sb.append("==============================\n");
        sb.append("  Thank you! Please come again  \n");

        return sb.toString();
    }

    // ===== PRINTING =====
    private void printReceipt() {
        final String receiptText = generateReceiptText();

        new Thread(() -> {
            try {
                // First, save the receipt with invoice number as filename
                saveReceiptToFile(receiptText);
                
                PrinterJob job = PrinterJob.getPrinterJob();
                job.setJobName(sale.getInvoiceNumber());
                
                java.awt.print.PageFormat pf = job.defaultPage();
                java.awt.print.Paper paper = pf.getPaper();
                paper.setImageableArea(
                    0,
                    0,
                    paper.getWidth(),
                    paper.getHeight() 
                );
                pf.setPaper(paper);

                job.setPrintable((graphics, pageFormat, pageIndex) -> {
                    if (pageIndex > 0) return java.awt.print.Printable.NO_SUCH_PAGE;

                    Graphics2D g2d = (Graphics2D) graphics;
                    g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2d.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 8));
                    g2d.setColor(Color.BLACK);

                    int x = (int) pageFormat.getImageableX();
                    int y = (int) pageFormat.getImageableY();
                    int lineHeight = g2d.getFontMetrics().getHeight();

                    String[] lines = receiptText.split("\n");
                    for (String line : lines) {
                        g2d.drawString(line, x, y);
                        y += lineHeight;
                    }

                    return java.awt.print.Printable.PAGE_EXISTS;
                }, pf);

                // Show print dialog
                boolean doPrint = job.printDialog();
                if (doPrint) {
                    job.print();
                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(ReceiptDialog.this,
                                    "Receipt printed successfully!\nFile saved as: " + getReceiptFileName(),
                                    "Print", JOptionPane.INFORMATION_MESSAGE));
                } else {
                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(ReceiptDialog.this,
                                    "Receipt saved as: " + getReceiptFileName() + "\n(Print cancelled)",
                                    "Save", JOptionPane.INFORMATION_MESSAGE));
                }
            } catch (PrinterException e) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(ReceiptDialog.this,
                                "Print failed: " + e.getMessage(),
                                "Print Error", JOptionPane.ERROR_MESSAGE));
            }
        }).start();
    }

    // ===== HELPER METHODS =====

    private void addCenteredLabel(JPanel panel, String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        label.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(label);
    }

    private JLabel createLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private JLabel createLabel(String text, Font font, Color color, int alignment) {
        JLabel label = new JLabel(text, alignment);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private void addTotalRow(JPanel panel, String label, String value, boolean isBold) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);
        row.setMaximumSize(new Dimension(RECEIPT_WIDTH, isBold ? 28 : 22));

        JLabel labelComp = new JLabel(label);
        labelComp.setFont(isBold ? FONT_TOTAL_LABEL : FONT_ITEM);
        labelComp.setForeground(isBold ? CAFE_BROWN : Color.BLACK);

        JLabel valueComp = new JLabel(value);
        valueComp.setFont(isBold ? FONT_TOTAL_VALUE : FONT_ITEM);
        valueComp.setForeground(isBold ? CAFE_BROWN : Color.BLACK);
        valueComp.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(labelComp, BorderLayout.WEST);
        row.add(valueComp, BorderLayout.EAST);
        panel.add(row);
    }

    private JSeparator createThinSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(LIGHT_GRAY);
        sep.setMaximumSize(new Dimension(RECEIPT_WIDTH, 1));
        return sep;
    }

    /**
     * Generates the filename for the receipt with invoice number
     * @return Filename with invoice number and .txt extension
     */
    private String getReceiptFileName() {
        String invoiceNumber = sale.getInvoiceNumber() != null ? sale.getInvoiceNumber() : "receipt";
        // Sanitize the invoice number to be filesystem safe
        String sanitized = invoiceNumber.replaceAll("[^a-zA-Z0-9_.-]", "_");
        // Return with .txt extension
        return sanitized + ".txt";
    }

    /**
     * Determines the save location for the receipt
     * @return Path where the receipt should be saved
     */
    private Path determineSaveLocation() {
        // Try D: drive first
        Path dDrive = Paths.get("D:/");
        if (Files.exists(dDrive) && Files.isWritable(dDrive)) {
            return dDrive;
        }
        
        // Fallback to Desktop
        String userHome = System.getProperty("user.home");
        Path desktop = Paths.get(userHome, "Desktop");
        if (Files.exists(desktop) && Files.isWritable(desktop)) {
            return desktop;
        }
        
        // Ultimate fallback to user's home directory
        return Paths.get(userHome);
    }

    /**
     * Saves the receipt text to a file with invoice number as filename
     * @param receiptText The receipt content to save
     */
    private void saveReceiptToFile(String receiptText) {
        try {
            // Determine the save location
            final Path savePath = determineSaveLocation();
            
            // Create the full file path with invoice number as filename
            final Path receiptFile = savePath.resolve(getReceiptFileName());
            
            // Write the receipt text to the file
            Files.writeString(receiptFile, receiptText,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
            
            // Debug output
            System.out.println("Receipt saved to: " + receiptFile.toString());
            System.out.println("Invoice number as filename: " + sale.getInvoiceNumber());
            
        } catch (IOException ex) {
            System.err.println("Failed to save receipt: " + ex.getMessage());
            ex.printStackTrace();
            SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(ReceiptDialog.this,
                            "Failed to save receipt: " + ex.getMessage(),
                            "Save Error", JOptionPane.ERROR_MESSAGE));
        }
    }
}