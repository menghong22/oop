package com.posapp.view;

import com.posapp.AppContext;
import com.posapp.model.User;
import com.posapp.util.SwingWorkerUtil;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.*;

/**
 * Login Dialog - The authentication screen.
 * 
 * WHY THIS EXISTS:
 * This is the GATEKEEPER of the POS system. Before anyone can
 * access the main application, they must authenticate here.
 * 
 * DESIGN PRINCIPLES:
 * - Simple and focused: just username + password + login button
 * - Secure: password field masks input (shows ●●●● instead of text)
 * - Responsive: uses SwingWorkerUtil so login doesn't freeze the UI
 * - User-friendly: shows loading state while authenticating
 * - Keyboard-friendly: Enter key triggers login, Escape clears fields
 * 
 * FLOW:
 * 1. User types username and password
 * 2. User clicks "Login" or presses Enter
 * 3. SwingWorkerUtil calls AuthController.login() in background
 * 4. If success → dialog closes, MainFrame opens
 * 5. If failure → error message shown, user can retry
 * 
 * @author POS Team
 */
public class LoginDialog extends JDialog {
    
    // Reference to the application context (for AuthController)
    private final AppContext context;
    
    // UI Components
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton cancelButton;
    private JLabel statusLabel;
    private JProgressBar loadingBar;
    
    // State
    private boolean loginSuccessful = false;
    private User loggedInUser = null;
    
    // Café branding colors
    private static final Color CAFE_BROWN = new Color(101, 67, 33);    // Dark brown
    private static final Color CAFE_CREAM = new Color(255, 248, 244);  // Warm cream
    private static final Color CAFE_ACCENT = new Color(184, 134, 11);  // Golden accent
    private static final Color INPUT_BACKGROUND = new Color(250, 242, 238);  //text field background
    private static final Color RED_FADED = new Color(255, 218, 214);    //red background for error state
    private static final Color RED_HIGHLIGHT = new Color(186, 26, 26);     //dark red for error text
    private static final Color GRAY_TEXT = new Color(78, 69, 61);     //gray for subtitles and hints
    private static final Font PLAIN12 = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font PLAIN14 = new Font("Segoe UI", Font.PLAIN, 14);
    
    /**
     * Constructor - Creates the login dialog.
     * 
     * @param parent The parent frame (usually null for login)
     * @param context The application context with AuthController
     */
    public LoginDialog(JFrame parent, AppContext context) {
        super(parent, "☕ Café POS System - Login", true); // true = modal (blocks other windows)
        this.context = context;
        
        // Build the UI
        initComponents();
        
        // Configure the dialog
        setResizable(false);
        pack();                       // Size to fit content
        
        // Show icon on windows taskbar during login
        try {
            setIconImage(new ImageIcon(getClass().getResource("/icons/logo.png")).getImage());
        } catch (Exception e) {
            System.err.println("❌ Error setting login icon: " + e.getMessage());
        }

        setLocationRelativeTo(null);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }
    
    /**
     * Creates and arranges all UI components.
     */
    private void initComponents() {
        // ===== MAIN PANEL =====
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        mainPanel.setBackground(CAFE_CREAM);
        
        // ===== HEADER =====
        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setBackground(CAFE_CREAM);
        
        JLabel titleLabel = new JLabel("☕ Café POS System", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(CAFE_BROWN);
        
        JLabel subtitleLabel = new JLabel("Please sign in to continue", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.GRAY);
        
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // ===== FORM PANEL =====
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CAFE_CREAM);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);
        
        // Username label
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Work Sans", Font.BOLD, 14));
        usernameLabel.setForeground(CAFE_BROWN);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(usernameLabel, gbc);
        
        // Username field
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Work Sans", Font.PLAIN, 14));
        usernameField.setPreferredSize(new Dimension(250, 35));
        gbc.gridx = 1; gbc.gridy = 0;
        formPanel.add(usernameField, gbc);
        
        // Password label
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Work Sans", Font.BOLD, 14));
        passwordLabel.setForeground(CAFE_BROWN);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(passwordLabel, gbc);
        
        // Password field
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Work Sans", Font.PLAIN, 14));
        passwordField.setPreferredSize(new Dimension(250, 35));
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(passwordField, gbc);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // ===== BUTTON PANEL =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(CAFE_CREAM);
        
        // Login button
        loginButton = new JButton("🔐 Login");
        loginButton.setFont(new Font("Work Sans", Font.BOLD, 14));
        loginButton.setBackground(CAFE_BROWN);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setPreferredSize(new Dimension(120, 40));
        loginButton.addActionListener(this::handleLogin);
        
        // Cancel button
        cancelButton = new JButton("❌ Cancel");
        cancelButton.setFont(new Font("Work Sans", Font.PLAIN, 14));
        cancelButton.setBackground(Color.LIGHT_GRAY);
        cancelButton.setForeground(Color.BLACK);
        cancelButton.setFocusPainted(false);
        cancelButton.setPreferredSize(new Dimension(120, 40));
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(loginButton);
        buttonPanel.add(cancelButton);
        
        // ===== STATUS PANEL =====
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(CAFE_CREAM);
        
        statusLabel = new JLabel(" ", JLabel.CENTER);
        statusLabel.setFont(new Font("Work Sans", Font.PLAIN, 12));
        statusLabel.setForeground(Color.RED);
        
        loadingBar = new JProgressBar();
        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        
        statusPanel.add(statusLabel, BorderLayout.NORTH);
        statusPanel.add(loadingBar, BorderLayout.SOUTH);
        
        // ===== ASSEMBLE =====
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(CAFE_CREAM);
        southPanel.add(buttonPanel, BorderLayout.NORTH);
        southPanel.add(statusPanel, BorderLayout.SOUTH);
        
        mainPanel.add(southPanel, BorderLayout.SOUTH);
        
        // ===== KEYBOARD SHORTCUTS =====
        // Enter key in password field triggers login
        passwordField.addActionListener(this::handleLogin);
        // Enter key in username field moves to password field
        usernameField.addActionListener(e -> passwordField.requestFocus());
        
        // Escape key clears fields
        KeyStroke escapeKey = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
        mainPanel.registerKeyboardAction(
            e -> { usernameField.setText(""); passwordField.setText(""); },
            escapeKey,
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        
        // Add everything to the dialog
        setContentPane(mainPanel);
        
        // Set focus to username field when dialog opens
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                usernameField.requestFocus();
            }
        });
    }
    
    /**
     * Handles the Login button click (or Enter key press).
     * 
     * FLOW:
     * 1. Validate input (are fields empty?)
     * 2. Show loading state (disable button, show progress bar)
     * 3. Call AuthController.login() in BACKGROUND thread
     * 4. On success → set loginSuccessful = true, close dialog
     * 5. On failure → show error message, re-enable button
     */
    private void handleLogin(ActionEvent e) {
        // Get input values
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        // Validate input
        if (username.isEmpty()) {
            showError("Please enter your username.");
            usernameField.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            showError("Please enter your password.");
            passwordField.requestFocus();
            return;
        }
        
        // Show loading state
        setLoading(true);
        clearError();
        
        // Authenticate in background (don't freeze the UI!)
        SwingWorkerUtil.execute(
            // Background task: call the login method
            () -> context.getAuthController().login(username, password),
            
            // Success: login worked!
            user -> {
                setLoading(false);
                this.loggedInUser = user;
                this.loginSuccessful = true;
                
                System.out.println("✅ Login successful: " + user.getDisplayName());
                dispose(); // Close the login dialog
            },
            
            // Failure: login failed
            error -> {
                setLoading(false);
                showError(error.getMessage());
                passwordField.setText(""); // Clear password for security
                passwordField.requestFocus();
            }
        );
    }
    
    /**
     * Shows the loading state (disables button, shows progress bar).
     */
    private void setLoading(boolean loading) {
        loginButton.setEnabled(!loading);
        cancelButton.setEnabled(!loading);
        usernameField.setEnabled(!loading);
        passwordField.setEnabled(!loading);
        loadingBar.setVisible(loading);
        
        if (loading) {
            loginButton.setText("⏳ Logging in...");
        } else {
            loginButton.setText("🔐 Login");
        }
    }
    
    /**
     * Shows an error message below the form.
     */
    private void showError(String message) {
        statusLabel.setText("⚠️ " + message);
        statusLabel.setForeground(Color.RED);
    }
    
    /**
     * Clears the error message.
     */
    private void clearError() {
        statusLabel.setText(" ");
    }
    
    /**
     * Checks if login was successful.
     * Called by Main.java after the dialog closes.
     * 
     * @return true if user successfully authenticated
     */
    public boolean isLoginSuccessful() {
        return loginSuccessful;
    }
    
    /**
     * Gets the logged-in user.
     * 
     * @return The authenticated User object
     */
    public User getLoggedInUser() {
        return loggedInUser;
    }
}