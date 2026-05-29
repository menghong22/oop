package com.posapp;

import com.posapp.view.LoginDialog;
import com.posapp.view.MainFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    
    public static void main(String[] args) {
        setupLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            startApplication();
        });
    }
    
    private static void setupLookAndFeel() {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            System.out.println("FlatLaf look and feel applied");
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                System.out.println("FlatLaf not found, using system look and feel");
            } catch (Exception ex) {
                System.err.println("Could not set look and feel: " + ex.getMessage());
            }
        }
    }
    
    private static void startApplication() {
        try {
            System.out.println("Cafe POS System v1.0");
            
            AppContext context = new AppContext();
            
            boolean loggedIn = showLogin(context);
            
            if (loggedIn) {
                System.out.println("Login successful!");
                
                MainFrame mainFrame = new MainFrame(context);
                mainFrame.setVisible(true);
                
                mainFrame.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosed(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
            } else {
                System.out.println("Application closed - user cancelled login");
                System.exit(0);
            }
            
        } catch (Exception e) {
            System.err.println("FATAL ERROR: " + e.getMessage());
            e.printStackTrace();
            
            JOptionPane.showMessageDialog(
                null,
                "Failed to start application:\n" + e.getMessage() +
                "\n\nPlease check:\n" +
                "1. Database environment variables (DB_URL, DB_USER, DB_PASS)\n" +
                "2. Internet connection (for Supabase)\n" +
                "3. lib/ folder contains all JAR files",
                "Startup Error",
                JOptionPane.ERROR_MESSAGE
            );
            
            System.exit(1);
        }
    }
    
    private static boolean showLogin(AppContext context) {
        LoginDialog loginDialog = new LoginDialog(null, context);
        loginDialog.setVisible(true);
        
        if (loginDialog.isLoginSuccessful()) {
            System.out.println("Login successful!");
            System.out.println("User: " + loginDialog.getLoggedInUser().getDisplayName());
            return true;
        }
        
        return false;
    }
} 