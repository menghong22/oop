package com.posapp.controller;

import com.posapp.dao.UserDAO;
import com.posapp.model.User;
import com.posapp.util.PasswordUtil;
import java.util.Optional;

/**
 * Controller for authentication operations (login, logout, permissions).
 */
public class AuthController {
    
    private final UserDAO userDAO;
    private User currentUser;
    
    public AuthController(UserDAO userDAO) {
        this.userDAO = userDAO;
        this.currentUser = null;
    }
    
    /**
     * Attempts to log in a user with the given credentials.
     */
    public User login(String username, String password) throws AuthException {
        
        if (username == null || username.trim().isEmpty()) {
            throw new AuthException("Please enter a username.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new AuthException("Please enter a password.");
        }
        
        Optional<User> optionalUser = userDAO.findByUsername(username.trim());
        
        if (!optionalUser.isPresent()) {
            System.out.println("⚠️ Failed login attempt for username: " + username);
            throw new AuthException("Invalid username or password.");
        }
        
        User user = optionalUser.get();
        
        boolean match = PasswordUtil.verify(password, user.getPasswordHash());
        
        if (!user.isActive()) {
            System.out.println("⚠️ Inactive user attempted login: " + username);
            throw new AuthException("This account has been deactivated.");
        }
        
        if (!match) {
            System.out.println("⚠️ Wrong password for user: " + username);
            throw new AuthException("Invalid username or password.");
        }
        
        userDAO.updateLastLogin(user.getId());
        this.currentUser = user;
        
        System.out.println("✅ User logged in: " + user.getUsername() + 
                          " (" + user.getRole() + ")");
        
        return user;
    }
    
    public void logout() {
        if (currentUser != null) {
            System.out.println("👋 User logged out: " + currentUser.getUsername());
        }
        this.currentUser = null;
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }
    
    public boolean hasRole(String role) {
        return currentUser != null && 
               currentUser.getRole() != null && 
               currentUser.getRole().equalsIgnoreCase(role);
    }
    
    public String getCurrentUserDisplayName() {
        if (currentUser != null) {
            return currentUser.getDisplayName();
        }
        return "Not logged in";
    }
    
    public static class AuthException extends Exception {
        public AuthException(String message) {
            super(message);
        }
    }
}