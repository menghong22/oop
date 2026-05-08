package com.posapp.model;

import java.sql.Timestamp;
/**
 * Represents a user who can log into the POS system.
 * Maps directly to the 'users' table in the database.
 * 
 * IMPORTANT: passwordHash stores the BCrypt hash, NEVER the real password.
 */
public class User {

    private int id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String role;
    private boolean isActive;
    private Timestamp createdAt;
    private Timestamp lastLogin;

    /** Empty constructor – creates a User with no data yet */
    public User() {
    }
    /** Creates a User with essential info – auto-sets isActive to true */
    public User(String username, String passwordHash, String fullName, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
        this.isActive = true;           // New users are active by default
    }
    //getters and setters for all fields
    public int getId() {
        return id;
    }

    public void setId(int id) {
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
    /** Returns true if this user is an admin */
    public boolean isAdmin() {
        return "admin".equals(role);
    }

    /** Nice display format for debugging and logs */
    @Override
    public String toString() {
        return fullName + " (" + username + ") - " + role;
    }
    
}