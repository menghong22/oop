package com.posapp.model;

import java.sql.Timestamp;

/**
 * Represents a user (employee) who can log into the POS system.
 * 
 * WHY THIS EXISTS:
 * Every action in the system is tied to a user:
 * - Sales: Who processed this order?
 * - Inventory changes: Who restocked this item?
 * - Reports: Who viewed this data?
 * 
 * This is a PURE DATA CLASS (POJO - Plain Old Java Object).
 * It contains NO logic, NO SQL, NO UI code.
 * It's just a container that moves data between layers.
 * 
 * DATABASE TABLE: users
 * 
 * @author POS Team
 */
public class User {
    
    // ===== FIELDS =====
    // Each field matches a column in the 'users' table
    // We use wrapper types (Integer, not int) so they can be null
    // when a user hasn't been saved to the database yet
    
    private Integer id;            // SERIAL PRIMARY KEY (null until saved)
    private String username;       // Login name (UNIQUE)
    private String passwordHash;   // BCrypt hash (NEVER the real password)
    private String fullName;       // Display name (e.g., "Chin Menghong")
    private String role;           // "admin", "cashier", or "manager"
    private boolean isActive;      // Can this user log in?
    private Timestamp createdAt;   // When was this account created?
    private Timestamp lastLogin;   // Last successful login time
    
    // ===== CONSTRUCTORS =====
    
    /**
     * Default constructor - creates an empty user.
     * Required for some frameworks and for building users step by step.
     */
    public User() {
        this.isActive = true;  // New users are active by default
    }
    
    /**
     * Quick constructor for creating a user with essential fields.
     * Used when registering new users.
     */
    public User(String username, String passwordHash, String fullName, String role) {
        this();
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
    }
    
    /**
     * Full constructor - used when loading a user from the database.
     */
    public User(Integer id, String username, String passwordHash, String fullName, 
                String role, boolean isActive, Timestamp createdAt, Timestamp lastLogin) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.lastLogin = lastLogin;
    }
    
    // ===== GETTERS & SETTERS =====
    // Why getters/setters instead of public fields?
    // 1. ENCAPSULATION: We can add validation later without breaking code
    // 2. DEBUGGING: We can add logging to track when values change
    // 3. FRAMEWORKS: Many Java tools expect getters/setters
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    public Timestamp getLastLogin() {
        return lastLogin;
    }
    
    public void setLastLogin(Timestamp lastLogin) {
        this.lastLogin = lastLogin;
    }
    
    // ===== HELPER METHODS =====
    
    /**
     * Checks if this user has admin privileges.
     * Used by controllers to restrict access to admin-only features.
     * 
     * @return true if the user is an administrator
     */
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }
    
    /**
     * Checks if this user is a cashier (can process sales).
     * 
     * @return true if the user is a cashier
     */
    public boolean isCashier() {
        return "cashier".equalsIgnoreCase(role);
    }
    
    /**
     * Returns the display name for UI elements.
     * Uses fullName if available, falls back to username.
     */
    public String getDisplayName() {
        if (fullName != null && !fullName.trim().isEmpty()) {
            return fullName;
        }
        return username;
    }
    
    /**
     * toString() for debugging and logging.
     * NEVER includes passwordHash for security reasons!
     */
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role='" + role + '\'' +
                ", isActive=" + isActive +
                '}';
    }
}