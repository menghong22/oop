package com.posapp.controller;

import com.posapp.dao.UserDAO;
<<<<<<< HEAD
import com.posapp.dao.impl.PostgresUserDAO;
import com.posapp.model.User;
import com.posapp.util.PasswordUtil;

=======
import com.posapp.model.User;
import com.posapp.util.PasswordUtil;
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
import java.util.Optional;

/**
 * Controller for authentication operations (login, logout, permissions).
<<<<<<< HEAD
 * 
 * WHY THIS EXISTS:
 * The AuthController is the GATEKEEPER of the POS system.
 * Before anyone can use the system, they must authenticate through here.
 * 
 * WHAT IT DOES:
 * 1. Takes username + password from the LoginDialog (View)
 * 2. Looks up the user in the database (via UserDAO)
 * 3. Checks if the password matches (via PasswordUtil)
 * 4. Checks if the user is active
 * 5. Updates last_login timestamp
 * 6. Returns the authenticated user (or an error message)
 * 
 * SECURITY PRINCIPLES:
 * - Passwords are NEVER stored as plain text (BCrypt hashed)
 * - Passwords are NEVER logged or displayed
 * - Failed login attempts are logged for security monitoring
 * - Inactive users cannot log in even with correct password
 * 
 * FLOW:
 * LoginDialog → AuthController.login() → UserDAO.findByUsername()
 *                                      → PasswordUtil.verify()
 *                                      → UserDAO.updateLastLogin()
 *                                      → Returns User (success) or throws Exception (fail)
 * 
 * @author POS Team
 */
public class AuthController {
    
    // The DAO we use to access user data
    private final UserDAO userDAO;
    
    // Currently logged-in user (null if no one is logged in)
    private User currentUser;
    
    /**
     * Constructor - creates the AuthController with a UserDAO.
     * 
     * WHY DEPENDENCY INJECTION?
     * We pass the DAO in rather than creating it inside.
     * This makes AuthController testable (we can pass a mock DAO for testing).
     * 
     * @param userDAO The UserDAO implementation to use
     */
=======
 */
public class AuthController {
    
    private final UserDAO userDAO;
    private User currentUser;
    
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
    public AuthController(UserDAO userDAO) {
        this.userDAO = userDAO;
        this.currentUser = null;
    }
    
    /**
     * Attempts to log in a user with the given credentials.
<<<<<<< HEAD
     * 
     * THIS IS THE MAIN LOGIN METHOD.
     * Called when the user clicks "Login" on the LoginDialog.
     * 
     * @param username The username entered by the user
     * @param password The password entered by the user (plain text)
     * @return The authenticated User object
     * @throws AuthException if login fails (wrong password, inactive, etc.)
     */
    public User login(String username, String password) throws AuthException {
        
        // Step 1: Validate input (don't even hit the database if input is bad)
=======
     */
    public User login(String username, String password) throws AuthException {
        
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        if (username == null || username.trim().isEmpty()) {
            throw new AuthException("Please enter a username.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new AuthException("Please enter a password.");
        }
        
<<<<<<< HEAD
        // Step 2: Find the user in the database
        Optional<User> optionalUser = userDAO.findByUsername(username.trim());
        
        if (!optionalUser.isPresent()) {
            // User not found - DON'T say "user not found" in production!
            // This helps hackers know which usernames exist.
            // Instead, use a generic message.
=======
        Optional<User> optionalUser = userDAO.findByUsername(username.trim());
        
        if (!optionalUser.isPresent()) {
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            System.out.println("⚠️ Failed login attempt for username: " + username);
            throw new AuthException("Invalid username or password.");
        }
        
        User user = optionalUser.get();
        
<<<<<<< HEAD
        // Step 3: Check if the user is active
        if (!user.isActive()) {
            System.out.println("⚠️ Inactive user attempted login: " + username);
            throw new AuthException("This account has been deactivated. Please contact an administrator.");
        }
        
        // Step 4: Verify the password
        // PasswordUtil.verify() checks the plain password against the BCrypt hash
        if (!PasswordUtil.verify(password, user.getPasswordHash())) {
=======
        boolean match = PasswordUtil.verify(password, user.getPasswordHash());
        
        if (!user.isActive()) {
            System.out.println("⚠️ Inactive user attempted login: " + username);
            throw new AuthException("This account has been deactivated.");
        }
        
        if (!match) {
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            System.out.println("⚠️ Wrong password for user: " + username);
            throw new AuthException("Invalid username or password.");
        }
        
<<<<<<< HEAD
        // Step 5: Login successful!
        // Update the last_login timestamp
        userDAO.updateLastLogin(user.getId());
        
        // Store the current user
=======
        userDAO.updateLastLogin(user.getId());
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        this.currentUser = user;
        
        System.out.println("✅ User logged in: " + user.getUsername() + 
                          " (" + user.getRole() + ")");
        
        return user;
    }
    
<<<<<<< HEAD
    /**
     * Logs out the current user.
     * Clears the currentUser and returns to the login screen.
     */
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
    public void logout() {
        if (currentUser != null) {
            System.out.println("👋 User logged out: " + currentUser.getUsername());
        }
        this.currentUser = null;
    }
    
<<<<<<< HEAD
    /**
     * Gets the currently logged-in user.
     * 
     * @return The current User, or null if no one is logged in
     */
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
    public User getCurrentUser() {
        return currentUser;
    }
    
<<<<<<< HEAD
    /**
     * Checks if anyone is currently logged in.
     * 
     * @return true if a user is logged in
     */
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
<<<<<<< HEAD
    /**
     * Checks if the current user is an admin.
     * Used to enable/disable admin-only features.
     * 
     * @return true if current user is an admin
     */
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }
    
<<<<<<< HEAD
    /**
     * Checks if the current user has a specific role.
     * 
     * @param role The role to check ("admin", "cashier", "manager")
     * @return true if the current user has that role
     */
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
    public boolean hasRole(String role) {
        return currentUser != null && 
               currentUser.getRole() != null && 
               currentUser.getRole().equalsIgnoreCase(role);
    }
    
<<<<<<< HEAD
    /**
     * Gets the display name of the current user.
     * Used for the status bar: "Logged in as: Chin Menghong"
     * 
     * @return Display name or "Not logged in"
     */
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
    public String getCurrentUserDisplayName() {
        if (currentUser != null) {
            return currentUser.getDisplayName();
        }
        return "Not logged in";
    }
    
<<<<<<< HEAD
    /**
     * Custom exception for authentication errors.
     * 
     * WHY A CUSTOM EXCEPTION?
     * It makes error handling cleaner in the UI.
     * The LoginDialog can catch AuthException specifically
     * and show a user-friendly error message.
     */
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
    public static class AuthException extends Exception {
        public AuthException(String message) {
            super(message);
        }
    }
}