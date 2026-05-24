package com.posapp;

<<<<<<< HEAD
import com.posapp.controller.AuthController.AuthException;
import com.posapp.model.User;
import com.posapp.util.SwingWorkerUtil;
import com.posapp.view.LoginDialog;
import com.posapp.view.MainFrame;

=======
import com.posapp.view.LoginDialog;
import com.posapp.view.MainFrame;
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main entry point for the Café POS System.
 * 
 * WHY THIS EXISTS:
 * Every Java application needs a main() method to start.
 * This is the VERY FIRST code that runs when you launch the app.
 * 
 * STARTUP SEQUENCE:
 * 1. Set the look and feel (FlatLaf - modern design)
 * 2. Create AppContext (wires all DAOs and Controllers)
 * 3. Show LoginDialog
 * 4. If login successful → Show MainFrame (the main POS window)
 * 5. If login fails → Show error, allow retry or exit
 * 6. When MainFrame closes → Exit application
 * 
 * WHY SwingUtilities.invokeLater()?
 * ALL Swing code MUST run on the Event Dispatch Thread (EDT).
 * invokeLater() ensures the UI is created on the correct thread.
 * Creating Swing components on the wrong thread causes
 * mysterious bugs that are hard to debug.
 * 
 * HOW TO RUN:
 * java -cp "bin;lib/*" com.posapp.Main
 * 
 * Or use the run scripts:
 * Windows: run.bat
 * Mac/Linux: ./run.sh
 * 
 * @author Chin Menghong - Team Leader
 */
public class Main {
    
    /**
     * APPLICATION ENTRY POINT.
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        
        // ===== STEP 1: Set Look and Feel =====
        // This makes the app look modern instead of like Windows 95
        setupLookAndFeel();
        
        // ===== STEP 2: Launch the UI on the Event Dispatch Thread =====
        // This is REQUIRED for all Swing applications
        SwingUtilities.invokeLater(() -> {
            startApplication();
        });
    }
    
    /**
     * Sets up the modern FlatLaf look and feel.
     * 
     * WHY FlatLaf?
     * - Looks modern and professional (unlike default Swing)
     * - Supports dark mode and light mode
     * - Consistent across Windows, Mac, and Linux
     * - Free and open source
     */
    private static void setupLookAndFeel() {
        try {
            // Try to set FlatLaf Light theme
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            System.out.println("🎨 FlatLaf look and feel applied");
        } catch (Exception e) {
            try {
                // Fall back to system look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                System.out.println("⚠️ FlatLaf not found, using system look and feel");
            } catch (Exception ex) {
                System.err.println("❌ Could not set look and feel: " + ex.getMessage());
                // Continue with default - app will work but look basic
            }
        }
    }
    
    /**
     * Starts the application after the EDT is ready.
     * 
     * FLOW:
     * 1. Create AppContext (database connection, controllers)
     * 2. Show login dialog
     * 3. On success → Show main POS window
     * 4. On failure → Show error, exit
     */
    private static void startApplication() {
        try {
            // ===== Create the application context =====
            // This connects to the database and creates all controllers
            System.out.println("☕ Café POS System v1.0");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            
            AppContext context = new AppContext();
            
            // ===== Show Login Dialog =====
            // The login dialog handles authentication
            // It will keep showing until login succeeds or user cancels
            boolean loggedIn = showLogin(context);
            
            if (loggedIn) {
                System.out.println("✅ Login successful!");
                
                // Create and show the main window
                MainFrame mainFrame = new MainFrame(context);
                mainFrame.setVisible(true);
                
                // When main frame closes, exit the application
                mainFrame.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosed(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
            } else {
                // ===== Login Cancelled or Failed =====
                System.out.println("👋 Application closed - user cancelled login");
                System.exit(0);
            }
            
        } catch (Exception e) {
            // ===== Critical Error =====
            System.err.println("❌ FATAL ERROR: " + e.getMessage());
            e.printStackTrace();
            
            // Show error dialog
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
    
    /**
     * Shows the login dialog and handles authentication.
     * 
     * This method will be replaced when we create the actual LoginDialog.java
     * For now, it provides a basic login mechanism for testing.
     * 
     * @param context The application context
     * @return true if login successful, false if cancelled
     */
        private static boolean showLogin(AppContext context) {
        // Create and show the actual LoginDialog
        LoginDialog loginDialog = new LoginDialog(null, context);
        loginDialog.setVisible(true);
        
        if (loginDialog.isLoginSuccessful()) {
            System.out.println("✅ Login successful!");
            System.out.println("👤 User: " + loginDialog.getLoggedInUser().getDisplayName());
            return true;
        }
        
        return false;
    }
}