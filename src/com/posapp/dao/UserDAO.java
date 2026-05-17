package com.posapp.dao;

import com.posapp.model.User;
import java.util.List;

/**
 * Data Access Object for the 'users' table.
 * 
 * This INTERFACE defines WHAT user operations exist.
 * The IMPLEMENTATION (PostgresUserDAO) defines HOW they work with PostgreSQL.
 * 
 * Analogy: Restaurant Menu
 * - Interface = Menu (tells you WHAT you can order)
 * - Implementation = Kitchen (HOW the food is actually made)
 */
public interface UserDAO {

    /**
     * Finds a user by their username.
     * Used during LOGIN to verify credentials.
     * 
     * @param username The login name (e.g., "admin")
     * @return The User object, or null if not found
     */
    User findByUsername(String username);

    /**
     * Finds a user by their ID.
     * Used to look up who made a sale.
     * 
     * @param id The user ID from the database
     * @return The User object, or null if not found
     */
    User findById(int id);

    /**
     * Returns ALL users in the system.
     * Used for the user management screen (admin only).
     * 
     * @return List of all users (empty list if none)
     */
    List<User> findAll();

    /**
     * Saves a user (creates new or updates existing).
     * If user.getId() == 0 → INSERT new user
     * If user.getId() > 0  → UPDATE existing user
     * 
     * @param user The user to save
     * @return true if successful, false if failed
     */
    boolean save(User user);

    /**
     * Updates the last_login timestamp for a user.
     * Called automatically when a user logs in.
     * 
     * @param userId The ID of the user who just logged in
     */
    void updateLastLogin(int userId);
}