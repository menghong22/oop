package com.posapp.dao;

import com.posapp.model.User;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for User operations.
 * 
 * WHY AN INTERFACE?
 * This defines WHAT user operations are available without specifying
 * HOW they work. Currently we use PostgreSQL, but if we later switch
 * to MySQL or MongoDB, we only need to create a new implementation.
 * The rest of the application (controllers, views) won't change at all.
 * 
 * This is called "Programming to an Interface" and it's one of the
 * most important design principles in professional software development.
 * 
 * WHY Optional<User> instead of User?
 * Optional makes it EXPLICIT that a user might not be found.
 * It forces the caller to handle the "not found" case.
 * No more NullPointerException from forgetting to check for null!
 * 
 * DATABASE TABLE: users
 * 
 * @author POS Team
 */
public interface UserDAO {
    
    /**
     * Finds a user by their ID.
     * 
     * @param id The user's primary key
     * @return Optional containing the User if found, empty Optional if not
     * 
     * SQL: SELECT * FROM users WHERE id = ?
     */
    Optional<User> findById(Integer id);
    
    /**
     * Finds a user by their username (used during login).
     * 
     * Username is UNIQUE in the database, so this returns at most one result.
     * 
     * @param username The login username (e.g., "admin", "cashier")
     * @return Optional containing the User if found, empty Optional if not
     * 
     * SQL: SELECT * FROM users WHERE username = ?
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Returns ALL users in the system.
     * Used for user management screens (admin only).
     * 
     * @return List of all users (empty list if none)
     * 
     * SQL: SELECT * FROM users ORDER BY username
     */
    List<User> findAll();
    
    /**
     * Returns only active users.
     * Used for populating dropdown lists (don't show deactivated users).
     * 
     * @return List of active users
     * 
     * SQL: SELECT * FROM users WHERE is_active = true ORDER BY username
     */
    List<User> findActiveUsers();
    
    /**
     * Finds users by their role.
     * Useful for filtering: "Show me all cashiers" or "Show me all admins"
     * 
     * @param role The role to filter by ("admin", "cashier", "manager")
     * @return List of users with that role
     * 
     * SQL: SELECT * FROM users WHERE role = ?
     */
    List<User> findByRole(String role);
    
    /**
     * Saves a NEW user to the database.
     * The user object must NOT have an ID (it will be auto-generated).
     * After saving, the user object's ID will be set to the generated value.
     * 
     * IMPORTANT: The password must ALREADY be hashed before calling this!
     * Use PasswordUtil.hash() before calling save().
     * 
     * @param user The user to save (without ID)
     * @return The saved user (with generated ID)
     * 
     * SQL: INSERT INTO users (username, password_hash, full_name, role) VALUES (?, ?, ?, ?)
     */
    User save(User user);
    
    /**
     * Updates an EXISTING user in the database.
     * The user object MUST have an ID (it already exists).
     * 
     * @param user The user to update (with existing ID)
     * 
     * SQL: UPDATE users SET username=?, full_name=?, role=?, is_active=? WHERE id=?
     */
    void update(User user);
    
    /**
     * Updates only the password for a user.
     * Used for password change functionality.
     * 
     * @param userId The user's ID
     * @param newPasswordHash The NEW BCrypt hash (already hashed!)
     * 
     * SQL: UPDATE users SET password_hash=? WHERE id=?
     */
    void updatePassword(Integer userId, String newPasswordHash);
    
    /**
     * Updates the last_login timestamp.
     * Called after a successful login.
     * 
     * @param userId The user who just logged in
     * 
     * SQL: UPDATE users SET last_login=CURRENT_TIMESTAMP WHERE id=?
     */
    void updateLastLogin(Integer userId);
    
    /**
     * Soft-deletes a user by setting is_active = false.
     * We NEVER hard-delete users because sales records reference them.
     * 
     * @param userId The user to deactivate
     * 
     * SQL: UPDATE users SET is_active=false WHERE id=?
     */
    void deactivate(Integer userId);
    
    /**
     * Reactivates a previously deactivated user.
     * 
     * @param userId The user to reactivate
     * 
     * SQL: UPDATE users SET is_active=true WHERE id=?
     */
    void activate(Integer userId);
    
    /**
     * Counts total users (for dashboard/reports).
     * 
     * @return Total number of users
     * 
     * SQL: SELECT COUNT(*) FROM users
     */
    int count();
    
    /**
     * Checks if a username already exists.
     * Used during registration to prevent duplicates.
     * 
     * @param username The username to check
     * @return true if username is taken, false if available
     * 
     * SQL: SELECT COUNT(*) FROM users WHERE username = ?
     */
    boolean existsByUsername(String username);
}