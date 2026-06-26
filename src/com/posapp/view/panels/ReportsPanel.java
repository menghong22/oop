package com.posapp.view.panels;

import com.posapp.AppContext;
import com.posapp.model.Sale;
import com.posapp.util.CurrencyUtil;
import com.posapp.util.ExcelExportService;
import com.posapp.util.SwingWorkerUtil;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ReportsPanel extends JPanel {

    private final AppContext context;
    private final ExcelExportService exportService;

    // Summary labels
    private JLabel todaySalesLabel;
    private JLabel todayTransactionsLabel;
    private JLabel todayAverageLabel;
    private JLabel inventoryValueLabel;

    // Tables
    private JTable recentSalesTable;
    private javax.swing.table.DefaultTableModel salesTableModel;
    private JTable popularTable;
    private javax.swing.table.DefaultTableModel popularTableModel;

    // Export toolbar widgets
    private JComboBox<String> periodCombo;
    private JSpinner yearSpinner;
    private JComboBox<String> monthCombo;
    private JSpinner dateFromSpinner;
    private JSpinner dateToSpinner;
    private JPanel dynamicExportControls;
    private CardLayout exportCardLayout;

    // Colors
    private static final Color CAFE_BROWN  = new Color(101,  67,  33);
    private static final Color CAFE_GREEN  = new Color( 76, 175,  80);
    private static final Color CAFE_BLUE   = new Color( 33, 150, 243);
    private static final Color CAFE_ORANGE = new Color(255, 152,   0);

    private static final String[] MONTHS = {
        "January","February","March","April","May","June",
        "July","August","September","October","November","December"
    };

    // ── Constructor ────────────────────────────────────────────────────────────

    public ReportsPanel(AppContext context) {
        this.context = context;
        this.exportService = new ExcelExportService(context);

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);

        add(createHeaderPanel(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            createTopSection(), createBottomSection());
        split.setDividerLocation(300);
        split.setResizeWeight(0.5);
        add(split, BorderLayout.CENTER);

        refreshReports();
    }

    // ── Header + export toolbar ───────────────────────────────────────────────

    private JPanel createHeaderPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 8));
        wrapper.setBackground(Color.WHITE);
        wrapper.add(createHeader(),       BorderLayout.NORTH);
        wrapper.add(createExportToolbar(), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Sales Reports & Analytics");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(CAFE_BROWN);
        header.add(titleLabel, BorderLayout.WEST);

        JButton refreshButton = new JButton("⟳  Refresh");
        refreshButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        refreshButton.addActionListener(e -> refreshReports());
        header.add(refreshButton, BorderLayout.EAST);

        return header;
    }

    /**
     * The export toolbar: [Period ▾] [dynamic date controls] [Export to Excel ▸]
     */
    private JPanel createExportToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBackground(new Color(248, 244, 240));
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 190, 170), 1),
            new EmptyBorder(6, 10, 6, 10)));

        // Label
        JLabel lbl = new JLabel("Export:");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(CAFE_BROWN);
        toolbar.add(lbl);

        // Period selector
        periodCombo = new JComboBox<>(new String[]{"Daily", "Monthly", "Yearly", "Custom Range"});
        periodCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        periodCombo.setPreferredSize(new Dimension(130, 28));
        toolbar.add(periodCombo);

        // Dynamic controls area (CardLayout)
        exportCardLayout = new CardLayout();
        dynamicExportControls = new JPanel(exportCardLayout);
        dynamicExportControls.setOpaque(false);

        dynamicExportControls.add(buildDailyCard(),   "Daily");
        dynamicExportControls.add(buildMonthlyCard(), "Monthly");
        dynamicExportControls.add(buildYearlyCard(),  "Yearly");
        dynamicExportControls.add(buildCustomCard(),  "Custom Range");

        toolbar.add(dynamicExportControls);

        // Export button
        JButton exportBtn = new JButton("⬇  Export to Excel");
        exportBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        exportBtn.setBackground(CAFE_GREEN);
        exportBtn.setForeground(Color.WHITE);
        exportBtn.setOpaque(true);
        exportBtn.setBorderPainted(false);
        exportBtn.setFocusPainted(false);
        exportBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        exportBtn.setPreferredSize(new Dimension(160, 30));
        exportBtn.addActionListener(e -> handleExport());
        toolbar.add(exportBtn);

        // Wire period combo → CardLayout
        periodCombo.addActionListener(e ->
            exportCardLayout.show(dynamicExportControls,
                (String) periodCombo.getSelectedItem()));

        return toolbar;
    }

    // ── Export card builders ──────────────────────────────────────────────────

    /** Single date spinner for Daily. */
    private JPanel buildDailyCard() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        p.add(new JLabel("Date:"));
        SpinnerDateModel model = new SpinnerDateModel(new Date(), null, new Date(), Calendar.DAY_OF_MONTH);
        dateFromSpinner = new JSpinner(model);
        dateFromSpinner.setEditor(new JSpinner.DateEditor(dateFromSpinner, "yyyy-MM-dd"));
        dateFromSpinner.setPreferredSize(new Dimension(120, 28));
        p.add(dateFromSpinner);
        return p;
    }

    /** Month + year selectors for Monthly. */
    private JPanel buildMonthlyCard() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        monthCombo = new JComboBox<>(MONTHS);
        monthCombo.setSelectedIndex(Calendar.getInstance().get(Calendar.MONTH));
        monthCombo.setPreferredSize(new Dimension(120, 28));
        p.add(new JLabel("Month:")); p.add(monthCombo);

        yearSpinner = buildYearSpinner();
        p.add(new JLabel("Year:")); p.add(yearSpinner);
        return p;
    }

    /** Just a year spinner for Yearly. */
    private JPanel buildYearlyCard() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        p.add(new JLabel("Year:"));
        p.add(buildYearSpinner());      // second independent spinner
        return p;
    }

    /** Two date spinners for Custom Range. */
    private JPanel buildCustomCard() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);

        SpinnerDateModel fromModel = new SpinnerDateModel(new Date(), null, new Date(), Calendar.DAY_OF_MONTH);
        dateFromSpinner = new JSpinner(fromModel);
        dateFromSpinner.setEditor(new JSpinner.DateEditor(dateFromSpinner, "yyyy-MM-dd"));
        dateFromSpinner.setPreferredSize(new Dimension(120, 28));

        SpinnerDateModel toModel = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        dateToSpinner = new JSpinner(toModel);
        dateToSpinner.setEditor(new JSpinner.DateEditor(dateToSpinner, "yyyy-MM-dd"));
        dateToSpinner.setPreferredSize(new Dimension(120, 28));

        p.add(new JLabel("From:")); p.add(dateFromSpinner);
        p.add(new JLabel("To:"));   p.add(dateToSpinner);
        return p;
    }

    private JSpinner buildYearSpinner() {
        int thisYear = Calendar.getInstance().get(Calendar.YEAR);
        SpinnerNumberModel m = new SpinnerNumberModel(thisYear, 2000, thisYear + 5, 1);
        JSpinner s = new JSpinner(m);
        s.setEditor(new JSpinner.NumberEditor(s, "#"));
        s.setPreferredSize(new Dimension(80, 28));
        // keep reference for Yearly card
        if (yearSpinner == null) yearSpinner = s;
        return s;
    }

    // ── Export handler ────────────────────────────────────────────────────────

    private void handleExport() {
        String period = (String) periodCombo.getSelectedItem();

        // Build a suggested filename
        String suggestedName = buildFileName(period);

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Excel Report");
        chooser.setSelectedFile(new File(suggestedName));
        chooser.setFileFilter(new FileNameExtensionFilter("Excel Workbook (*.xlsx)", "xlsx"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        String path = chooser.getSelectedFile().getAbsolutePath();
        if (!path.toLowerCase().endsWith(".xlsx")) path += ".xlsx";
        final String finalPath = path;

        // Disable UI while exporting
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingWorkerUtil.execute(
            () -> {
                switch (period) {
                    case "Daily" -> {
                        java.time.LocalDate date = toLocalDate(
                            ((SpinnerDateModel) dateFromSpinner.getModel()).getDate());
                        exportService.exportDaily(date, finalPath);
                    }
                    case "Monthly" -> {
                        int year  = (int) yearSpinner.getValue();
                        int month = monthCombo.getSelectedIndex() + 1;
                        exportService.exportMonthly(year, month, finalPath);
                    }
                    case "Yearly" -> {
                        int year = (int) yearSpinner.getValue();
                        exportService.exportYearly(year, finalPath);
                    }
                    case "Custom Range" -> {
                        java.time.LocalDate from = toLocalDate(
                            ((SpinnerDateModel) dateFromSpinner.getModel()).getDate());
                        java.time.LocalDate to = toLocalDate(
                            ((SpinnerDateModel) dateToSpinner.getModel()).getDate());
                        if (from.isAfter(to)) {
                            throw new IllegalArgumentException("'From' date must be before 'To' date.");
                        }
                        exportService.exportCustomRange(from, to, finalPath);
                    }
                }
                return finalPath;
            },
            savedPath -> {
                setCursor(Cursor.getDefaultCursor());
                int choice = JOptionPane.showConfirmDialog(this,
                    "Report exported successfully!\n" + savedPath + "\n\nOpen file now?",
                    "Export Complete", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
                if (choice == JOptionPane.YES_OPTION) {
                    try { Desktop.getDesktop().open(new File(savedPath)); }
                    catch (Exception ex) { /* silently ignore if desktop open unsupported */ }
                }
            },
            error -> {
                setCursor(Cursor.getDefaultCursor());
                JOptionPane.showMessageDialog(this,
                    "Export failed:\n" + error.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        );
    }

    private static java.time.LocalDate toLocalDate(java.util.Date date) {
        return date.toInstant()
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate();
    }

    private String buildFileName(String period) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        return switch (period) {
            case "Daily"   -> "DailyReport_"   + sdf.format(new Date()) + ".xlsx";
            case "Monthly" -> "MonthlyReport_" + yearSpinner.getValue()
                               + String.format("%02d", monthCombo.getSelectedIndex() + 1) + ".xlsx";
            case "Yearly"  -> "YearlyReport_"  + yearSpinner.getValue() + ".xlsx";
            default        -> "SalesReport_"   + sdf.format(new Date()) + ".xlsx";
        };
    }

    // ── Summary cards ─────────────────────────────────────────────────────────

    private JPanel createTopSection() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        todaySalesLabel        = createSummaryCard(panel, "Today's Sales",    "$0.00", CAFE_GREEN);
        todayTransactionsLabel = createSummaryCard(panel, "Transactions",     "0",     CAFE_BLUE);
        todayAverageLabel      = createSummaryCard(panel, "Avg. Sale",        "$0.00", CAFE_ORANGE);
        inventoryValueLabel    = createSummaryCard(panel, "Inventory Value",  "$0.00", CAFE_BROWN);

        return panel;
    }

    private JLabel createSummaryCard(JPanel parent, String title, String value, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

        card.add(titleLabel);
        card.add(valueLabel);
        parent.add(card);
        return valueLabel;
    }

    // ── Tables ────────────────────────────────────────────────────────────────

    private JPanel createBottomSection() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.add(createRecentSalesPanel());
        panel.add(createPopularProductsPanel());
        return panel;
    }

    private JPanel createRecentSalesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(titledBorder("Recent Transactions"));

        String[] columns = {"Invoice", "Time", "Items", "Total", "Payment"};
        salesTableModel = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        recentSalesTable = styledTable(salesTableModel);
        panel.add(new JScrollPane(recentSalesTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPopularProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(titledBorder("Popular Products"));

        String[] columns = {"Rank", "Product", "Qty Sold", "Revenue"};
        popularTableModel = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        popularTable = styledTable(popularTableModel);
        panel.add(new JScrollPane(popularTable), BorderLayout.CENTER);
        return panel;
    }

    private Border titledBorder(String title) {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(CAFE_BROWN, 1), title,
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 13), CAFE_BROWN);
    }

    private JTable styledTable(javax.swing.table.DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        return table;
    }

    // ── Data loading ──────────────────────────────────────────────────────────

    private void refreshReports() {
        loadSummaryData();
        loadRecentSales();
        loadPopularProducts();
    }

    private void loadSummaryData() {
        SwingWorkerUtil.execute(
            () -> {
                java.util.Map<String, Object> summary = new java.util.HashMap<>();
                summary.put("todayTotal",  context.getReportController().getTodayTotal());
                summary.put("todayCount",  context.getReportController().getTodayTransactionCount());
                summary.put("todayAvg",    context.getReportController().getTodayAverageSale());
                summary.put("inventoryValue", context.getReportController().getInventoryValue());
                return summary;
            },
            summary -> {
                todaySalesLabel.setText(CurrencyUtil.format(
                    (java.math.BigDecimal) summary.get("todayTotal")));
                todayTransactionsLabel.setText(String.valueOf(summary.get("todayCount")));
                todayAverageLabel.setText(CurrencyUtil.format(
                    (java.math.BigDecimal) summary.get("todayAvg")));
                inventoryValueLabel.setText(CurrencyUtil.format(
                    (java.math.BigDecimal) summary.get("inventoryValue")));
            },
            error -> System.err.println("Failed to load summary: " + error.getMessage())
        );
    }

    private void loadRecentSales() {
        SwingWorkerUtil.execute(
            () -> context.getReportController().getRecentSales(20),
            sales -> {
                salesTableModel.setRowCount(0);
                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
                for (Sale sale : sales) {
                    salesTableModel.addRow(new Object[]{
                        sale.getInvoiceNumber(),
                        sale.getSaleTime() != null ? sdf.format(sale.getSaleTime()) : "",
                        sale.getItemCount(),
                        CurrencyUtil.format(sale.getTotal()),
                        sale.getPaymentMethod().toUpperCase()
                    });
                }
            },
            error -> System.err.println("Failed to load sales: " + error.getMessage())
        );
    }

    private void loadPopularProducts() {
        SwingWorkerUtil.execute(
            () -> context.getReportController().getPopularProducts(10),
            products -> {
                popularTableModel.setRowCount(0);
                int rank = 1;
                for (java.util.Map<String, Object> product : products) {
                    popularTableModel.addRow(new Object[]{
                        rank++,
                        product.get("product_name"),
                        product.get("total_quantity"),
                        CurrencyUtil.format((java.math.BigDecimal) product.get("total_revenue"))
                    });
                }
            },
            error -> System.err.println("Failed to load popular products: " + error.getMessage())
        );
    }
}