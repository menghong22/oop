package com.posapp.view;

import com.posapp.AppContext;
import com.posapp.view.panels.InventoryPanel;
import com.posapp.view.panels.POSPanel;
import com.posapp.view.panels.ReportsPanel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

public class MainFrame extends JFrame {
    
    private final AppContext context;
    private POSPanel posPanel;
    private InventoryPanel inventoryPanel;
    private ReportsPanel reportsPanel;
    private JTabbedPane tabbedPane;
    private JLabel userLabel;
    private JLabel roleLabel;
    private JLabel dateLabel;
    private JLabel timeLabel;
    private Timer clockTimer;
    
    private static final Color CAFE_BROWN = new Color(101, 67, 33);
    private static final Color CAFE_CREAM = new Color(255, 248, 231);
    
    // Constructor
    public MainFrame(AppContext context) {
        this.context = context;
        setTitle("Cafe POS System - " + context.getCurrentUserName());
        initComponents();
        setSize(1200, 800);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        try {
            setIconImage(new ImageIcon(getClass().getResource("/icons/logo.png")).getImage());
        } catch (Exception e) {
            System.err.println("Logo not found: " + e.getMessage());
        }
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleLogout();
            }
        });
    }
    
    // UI Initialization
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        setJMenuBar(createMenuBar());
        
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(CAFE_CREAM);
        tabbedPane.setForeground(CAFE_BROWN);
        
        posPanel = new POSPanel(context);
        inventoryPanel = new InventoryPanel(context);
        reportsPanel = new ReportsPanel(context);
        
        ImageIcon posIcon = loadIcon("/icons/pos.png");
        ImageIcon inventoryIcon = loadIcon("/icons/inventory.png");
        ImageIcon reportsIcon = loadIcon("/icons/reports.png");

        tabbedPane.addTab("POS", posIcon, posPanel);
        tabbedPane.addTab("Inventory", inventoryIcon, inventoryPanel);
        tabbedPane.addTab("Reports", reportsIcon, reportsPanel);
        
        if (!context.isAdmin()) {
            tabbedPane.removeTabAt(2);
            tabbedPane.removeTabAt(1);
        }
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        JPanel statusBar = createStatusBar();
        mainPanel.add(statusBar, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }
    
    // Menu bar creation
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("App");
        fileMenu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> handleLogout());
        fileMenu.add(logoutItem);
        
        fileMenu.addSeparator();
        
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        
        menuBar.add(fileMenu);
        
        JMenu viewMenu = new JMenu("View");
        viewMenu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        JMenuItem posTabItem = new JMenuItem("POS Screen");
        posTabItem.addActionListener(e -> tabbedPane.setSelectedIndex(0));
        viewMenu.add(posTabItem);
        
        if (context.isAdmin()) {
            JMenuItem inventoryTabItem = new JMenuItem("Inventory Management");
            inventoryTabItem.addActionListener(e -> tabbedPane.setSelectedIndex(1));
            viewMenu.add(inventoryTabItem);
            
            JMenuItem reportsTabItem = new JMenuItem("Sales Reports");
            reportsTabItem.addActionListener(e -> tabbedPane.setSelectedIndex(2));
            viewMenu.add(reportsTabItem);
        }
        
        menuBar.add(viewMenu);
        
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        
        menuBar.add(helpMenu);
        
        return menuBar;
    }
    
    // Status bar creation
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        statusBar.setBackground(CAFE_BROWN);
        
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setBackground(CAFE_BROWN);
        
        ImageIcon userIcon = loadIcon("/icons/user.png");
        if (userIcon != null) {
            userLabel = new JLabel(context.getCurrentUserName(), userIcon, JLabel.LEFT);
            userLabel.setIconTextGap(6);
        } else {
            userLabel = new JLabel(context.getCurrentUserName());
        }
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        ImageIcon roleIcon = loadIcon("/icons/role.png");
        String roleText = context.isAdmin() ? "Administrator" : "Cashier";
        if (roleIcon != null) {
            roleLabel = new JLabel(roleText, roleIcon, JLabel.LEFT);
            roleLabel.setIconTextGap(6);
        } else {
            roleLabel = new JLabel(roleText);
        }
        roleLabel.setForeground(Color.WHITE);
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        leftPanel.add(userLabel);
        leftPanel.add(roleLabel);
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setBackground(CAFE_BROWN);

        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss");

        LocalDateTime now = LocalDateTime.now();

        ImageIcon dateIcon = loadIcon("/icons/calendar.png");
        if (dateIcon != null) {
            dateLabel = new JLabel(now.format(dateFmt), dateIcon, JLabel.LEFT);
            dateLabel.setIconTextGap(6);
            dateLabel.setHorizontalTextPosition(SwingConstants.RIGHT);
        } else {
            dateLabel = new JLabel(now.format(dateFmt));
        }
        dateLabel.setForeground(Color.WHITE);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        ImageIcon timeIcon = loadIcon("/icons/clock.png");
        if (timeIcon != null) {
            timeLabel = new JLabel(now.format(timeFmt), timeIcon, JLabel.LEFT);
            timeLabel.setIconTextGap(6);
            timeLabel.setHorizontalTextPosition(SwingConstants.RIGHT);
        } else {
            timeLabel = new JLabel(now.format(timeFmt));
        }
        timeLabel.setForeground(Color.WHITE);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        clockTimer = new Timer(1000, e -> {
            LocalDateTime t = LocalDateTime.now();
            dateLabel.setText(t.format(dateFmt));
            timeLabel.setText(t.format(timeFmt));
        });
        clockTimer.setInitialDelay(0);
        clockTimer.start();

        rightPanel.add(dateLabel);
        rightPanel.add(timeLabel);
        
        statusBar.add(leftPanel, BorderLayout.WEST);
        statusBar.add(rightPanel, BorderLayout.EAST);
        
        return statusBar;
    }
    
    // Logout handling
    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Logout Confirmation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            context.getAuthController().logout();
            if (clockTimer != null) {
                clockTimer.stop();
            }
            dispose();
            
            LoginDialog loginDialog = new LoginDialog(null, context);
            loginDialog.setVisible(true);
            
            if (loginDialog.isLoginSuccessful()) {
                SwingUtilities.invokeLater(() -> {
                    MainFrame newFrame = new MainFrame(context);
                    newFrame.setVisible(true);
                });
            } else {
                System.exit(0);
            }
        }
    }
    
    // About dialog
    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this, """
                                            Cafe POS System v1.0
                                            
                                            A complete Point of Sale system
                                            for coffee shops and cafes.
                                            
                                            Built with:
                                              Java Swing (UI)
                                              PostgreSQL (Database)
                                              Supabase (Cloud Hosting)
                                            
                                            Team Leader: Chin Menghong
                                            Backend: Ouk Puthirith
                                            Frontend: Eang Mengly
                                            
                                            (c) 2026 - All Rights Reserved""",
            "About Cafe POS System",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    // Utility method to load icons
    private ImageIcon loadIcon(String resourcePath) {
        try {
            java.net.URL url = getClass().getResource(resourcePath);
            if (url != null) {
                Image img = new ImageIcon(url).getImage()
                        .getScaledInstance(20, 20, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            } else {
                System.err.println("Icon resource not found: " + resourcePath);
            }
        } catch (Exception e) {
            System.err.println("Icon error: " + e.getMessage());
        }
        return null;
    }
}