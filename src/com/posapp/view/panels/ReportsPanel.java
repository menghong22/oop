package com.posapp.view.panels;

import com.posapp.AppContext;
import com.posapp.model.Sale;
import com.posapp.util.CurrencyUtil;
import com.posapp.util.SwingWorkerUtil;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

/**
 * Reports Panel - Sales analytics and reporting.
 * 
 * @author POS Team
 */
public class ReportsPanel extends JPanel {
    
    private final AppContext context;
    
    // Summary cards
    private JLabel todaySalesLabel;
    private JLabel todayTransactionsLabel;
    private JLabel todayAverageLabel;
    private JLabel inventoryValueLabel;
    
    // Recent sales table
    private JTable recentSalesTable;
    private javax.swing.table.DefaultTableModel salesTableModel;
    
    // Popular products table
    private JTable popularTable;
    private javax.swing.table.DefaultTableModel popularTableModel;
    
    private static final Color CAFE_BROWN = new Color(101, 67, 33);
    private static final Color CAFE_GREEN = new Color(76, 175, 80);
    private static final Color CAFE_BLUE = new Color(33, 150, 243);
    private static final Color CAFE_ORANGE = new Color(255, 152, 0);
    
    public ReportsPanel(AppContext context) {
        this.context = context;
        
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setBackground(Color.WHITE);
        
        add(createHeader(), BorderLayout.NORTH);
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            createTopSection(), createBottomSection());
        splitPane.setDividerLocation(300);
        splitPane.setResizeWeight(0.5);
        add(splitPane, BorderLayout.CENTER);
        
        refreshReports();
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("📊 Sales Reports & Analytics");
<<<<<<< HEAD
        titleLabel.setFont(new Font("Work Sans", Font.BOLD, 20));
=======
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        titleLabel.setForeground(CAFE_BROWN);
        header.add(titleLabel, BorderLayout.WEST);
        
        JButton refreshButton = new JButton("🔄 Refresh");
<<<<<<< HEAD
        refreshButton.setFont(new Font("Work Sans", Font.PLAIN, 13));
=======
        refreshButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        refreshButton.addActionListener(e -> refreshReports());
        header.add(refreshButton, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createTopSection() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        todaySalesLabel = createSummaryCard(panel, "Today's Sales", "$0.00", CAFE_GREEN);
        todayTransactionsLabel = createSummaryCard(panel, "Transactions", "0", CAFE_BLUE);
        todayAverageLabel = createSummaryCard(panel, "Avg. Sale", "$0.00", CAFE_ORANGE);
        inventoryValueLabel = createSummaryCard(panel, "Inventory Value", "$0.00", CAFE_BROWN);
        
        return panel;
    }
    
    private JLabel createSummaryCard(JPanel parent, String title, String value, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setForeground(Color.WHITE);
<<<<<<< HEAD
        titleLabel.setFont(new Font("Work Sans", Font.PLAIN, 12));
        
        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Work Sans", Font.BOLD, 22));
=======
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        
        card.add(titleLabel);
        card.add(valueLabel);
        parent.add(card);
        
        return valueLabel;
    }
    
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
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(CAFE_BROWN, 1),
            "Recent Transactions",
            TitledBorder.LEFT, TitledBorder.TOP,
<<<<<<< HEAD
            new Font("Work Sans", Font.BOLD, 13), CAFE_BROWN));
=======
            new Font("Segoe UI", Font.BOLD, 13), CAFE_BROWN));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        
        String[] columns = {"Invoice", "Time", "Items", "Total", "Payment"};
        salesTableModel = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        recentSalesTable = new JTable(salesTableModel);
<<<<<<< HEAD
        recentSalesTable.setFont(new Font("Work Sans", Font.PLAIN, 12));
        recentSalesTable.setRowHeight(25);
        recentSalesTable.getTableHeader().setFont(new Font("Work Sans", Font.BOLD, 11));
=======
        recentSalesTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        recentSalesTable.setRowHeight(25);
        recentSalesTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        
        JScrollPane scrollPane = new JScrollPane(recentSalesTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createPopularProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(CAFE_BROWN, 1),
            "Popular Products",
            TitledBorder.LEFT, TitledBorder.TOP,
<<<<<<< HEAD
            new Font("Work Sans", Font.BOLD, 13), CAFE_BROWN));
=======
            new Font("Segoe UI", Font.BOLD, 13), CAFE_BROWN));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        
        String[] columns = {"Rank", "Product", "Qty Sold", "Revenue"};
        popularTableModel = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        popularTable = new JTable(popularTableModel);
<<<<<<< HEAD
        popularTable.setFont(new Font("Work Sans", Font.PLAIN, 12));
        popularTable.setRowHeight(25);
        popularTable.getTableHeader().setFont(new Font("Work Sans", Font.BOLD, 11));
=======
        popularTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        popularTable.setRowHeight(25);
        popularTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        
        JScrollPane scrollPane = new JScrollPane(popularTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void refreshReports() {
        loadSummaryData();
        loadRecentSales();
        loadPopularProducts();
    }
    
    private void loadSummaryData() {
        SwingWorkerUtil.execute(
            () -> {
                java.util.Map<String, Object> summary = new java.util.HashMap<>();
                summary.put("todayTotal", context.getReportController().getTodayTotal());
                summary.put("todayCount", context.getReportController().getTodayTransactionCount());
                summary.put("todayAvg", context.getReportController().getTodayAverageSale());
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
                for (Map<String, Object> product : products) {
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
<<<<<<< HEAD
}
=======
}
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
