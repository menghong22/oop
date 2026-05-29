package com.posapp.view;

import com.posapp.AppContext;
import com.posapp.model.User;
import com.posapp.util.SwingWorkerUtil;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.*;

public class LoginDialog extends JDialog {
    
    private final AppContext context;
    
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton cancelButton;
    private JLabel statusLabel;
    private JProgressBar loadingBar;
    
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
    
    public LoginDialog(JFrame parent, AppContext context) {
        super(parent, "Cafe POS System - Login", true);
        this.context = context;
        
        initComponents();
        
        setResizable(false);
        pack();
        
        try {
            setIconImage(new ImageIcon(getClass().getResource("/icons/logo.png")).getImage());
        } catch (Exception e) {
            System.err.println("Error setting login icon: " + e.getMessage());
        }

        setLocationRelativeTo(null);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        mainPanel.setBackground(CAFE_CREAM);
        
        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setBackground(CAFE_CREAM);
        
        JLabel titleLabel = new JLabel("Cafe POS System", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(CAFE_BROWN);
        
        JLabel subtitleLabel = new JLabel("Please sign in to continue", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.GRAY);
        
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CAFE_CREAM);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);
        
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Work Sans", Font.BOLD, 14));
        usernameLabel.setForeground(CAFE_BROWN);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(usernameLabel, gbc);
        
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Work Sans", Font.PLAIN, 14));
        usernameField.setPreferredSize(new Dimension(250, 35));
        gbc.gridx = 1; gbc.gridy = 0;
        formPanel.add(usernameField, gbc);
        
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Work Sans", Font.BOLD, 14));
        passwordLabel.setForeground(CAFE_BROWN);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(passwordLabel, gbc);
        
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Work Sans", Font.PLAIN, 14));
        passwordField.setPreferredSize(new Dimension(250, 35));
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(passwordField, gbc);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(CAFE_CREAM);
        
        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Work Sans", Font.BOLD, 14));
        loginButton.setBackground(CAFE_BROWN);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setPreferredSize(new Dimension(120, 40));
        loginButton.addActionListener(this::handleLogin);
        
        cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Work Sans", Font.PLAIN, 14));
        cancelButton.setBackground(Color.LIGHT_GRAY);
        cancelButton.setForeground(Color.BLACK);
        cancelButton.setFocusPainted(false);
        cancelButton.setPreferredSize(new Dimension(120, 40));
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(loginButton);
        buttonPanel.add(cancelButton);
        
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
        
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(CAFE_CREAM);
        southPanel.add(buttonPanel, BorderLayout.NORTH);
        southPanel.add(statusPanel, BorderLayout.SOUTH);
        
        mainPanel.add(southPanel, BorderLayout.SOUTH);
        
        passwordField.addActionListener(this::handleLogin);
        usernameField.addActionListener(e -> passwordField.requestFocus());
        
        KeyStroke escapeKey = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
        mainPanel.registerKeyboardAction(
            e -> { usernameField.setText(""); passwordField.setText(""); },
            escapeKey,
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        
        setContentPane(mainPanel);
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                usernameField.requestFocus();
            }
        });
    }
    
    private void handleLogin(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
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
        
        setLoading(true);
        clearError();
        
        SwingWorkerUtil.execute(
            () -> context.getAuthController().login(username, password),
            
            user -> {
                setLoading(false);
                this.loggedInUser = user;
                this.loginSuccessful = true;
                dispose();
            },
            
            error -> {
                setLoading(false);
                showError(error.getMessage());
                passwordField.setText("");
                passwordField.requestFocus();
            }
        );
    }
    
    private void setLoading(boolean loading) {
        loginButton.setEnabled(!loading);
        cancelButton.setEnabled(!loading);
        usernameField.setEnabled(!loading);
        passwordField.setEnabled(!loading);
        loadingBar.setVisible(loading);
        
        if (loading) {
            loginButton.setText("Logging in...");
        } else {
            loginButton.setText("Login");
        }
    }
    
    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setForeground(Color.RED);
    }
    
    private void clearError() {
        statusLabel.setText(" ");
    }
    
    public boolean isLoginSuccessful() {
        return loginSuccessful;
    }
    
    public User getLoggedInUser() {
        return loggedInUser;
    }
}