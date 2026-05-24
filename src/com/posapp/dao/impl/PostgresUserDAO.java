package com.posapp.dao.impl;

import com.posapp.dao.UserDAO;
import com.posapp.model.User;
<<<<<<< HEAD

=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
<<<<<<< HEAD

/**
 * PostgreSQL implementation of UserDAO.
 * 
 * WHY THIS EXISTS:
 * This is the ACTUAL code that talks to the Supabase PostgreSQL database.
 * It implements all the methods defined in UserDAO interface with real SQL.
 * 
 * WHY PREPARED STATEMENT?
 * 1. SECURITY: Prevents SQL injection attacks
 *    BAD:  "SELECT * FROM users WHERE username = '" + userInput + "'"
 *          User enters: admin' OR '1'='1  →  Returns ALL users!
 *    GOOD: "SELECT * FROM users WHERE username = ?"  →  Safe!
 * 
=======
import javax.sql.DataSource;

/**
 * PostgreSQL implementation of UserDAO.
 * Uses HikariCP connection pool from AppContext.
 * 
 * WHY PREPARED STATEMENT?
 * 1. SECURITY: Prevents SQL injection attacks
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
 * 2. PERFORMANCE: Database can cache the query plan and reuse it
 * 
 * WHY TRY-WITH-RESOURCES?
 * Automatically closes Connection, PreparedStatement, and ResultSet
 * even if an exception occurs. No memory leaks!
 * 
 * DATABASE: Supabase PostgreSQL (cloud-hosted)
 * 
 * @author POS Team
 */
public class PostgresUserDAO implements UserDAO {
    
<<<<<<< HEAD
    // Database connection details from environment variables
    // NEVER hardcode credentials in source code!
    private static final String DB_URL = System.getenv("DB_URL");
    private static final String DB_USER = System.getenv("DB_USER");
    private static final String DB_PASS = System.getenv("DB_PASS");
    
    /**
     * Gets a connection to the database.
     * Each call creates a new connection (simple approach).
     * Later we'll upgrade to HikariCP connection pooling in AppContext.
     */
    private Connection getConnection() throws SQLException {
        if (DB_URL == null || DB_USER == null || DB_PASS == null) {
            throw new SQLException(
                "❌ Database environment variables not set!\n" +
                "Please set DB_URL, DB_USER, and DB_PASS.\n" +
                "Run: setx DB_URL \"jdbc:postgresql://...\" (Windows)\n" +
                "  or: export DB_URL=\"jdbc:postgresql://...\" (Mac/Linux)"
            );
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
=======
    private final DataSource dataSource;
    
    /**
     * Constructor receives the connection pool from AppContext.
     */
    public PostgresUserDAO(DataSource dataSource) {
        this.dataSource = dataSource;
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
    }
    
    @Override
    public Optional<User> findById(Integer id) {
<<<<<<< HEAD
        // SQL query with ? placeholder (safe from SQL injection)
        String sql = "SELECT * FROM users WHERE id = ?";
        
        // try-with-resources: connection, statement, and result set
        // are automatically closed when the block ends
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Set the ? placeholder value
            // Parameter index starts at 1 (not 0!)
            stmt.setInt(1, id);
            
            // Execute the query
            try (ResultSet rs = stmt.executeQuery()) {
                // If a row exists, map it to a User object
=======
        String sql = "SELECT * FROM users WHERE id = ?";
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
                if (rs.next()) {
                    return Optional.of(mapRowToUser(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding user by ID: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
        }
        
        // No user found - return empty Optional (NOT null!)
=======
        }
        
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        return Optional.empty();
    }
    
    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToUser(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding user by username: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        }
        
        return Optional.empty();
    }
    
    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY username";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            // Loop through ALL rows
=======
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            while (rs.next()) {
                users.add(mapRowToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all users: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
        }
        
        return users;  // Returns empty list if no users (not null!)
=======
        }
        
        return users;
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
    }
    
    @Override
    public List<User> findActiveUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE is_active = true ORDER BY username";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                users.add(mapRowToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding active users: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        }
        
        return users;
    }
    
    @Override
    public List<User> findByRole(String role) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY username";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, role);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapRowToUser(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding users by role: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        }
        
        return users;
    }
    
    @Override
    public User save(User user) {
        String sql = "INSERT INTO users (username, password_hash, full_name, role) " +
                     "VALUES (?, ?, ?, ?) RETURNING id";
<<<<<<< HEAD
        // RETURNING id gives us the auto-generated primary key immediately
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());  // ALREADY hashed!
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getRole());
            
            // Execute and get the generated ID
=======
        
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getRole());
            
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user.setId(rs.getInt("id"));
                }
            }
            
            System.out.println("✅ User saved: " + user.getUsername() + " (ID: " + user.getId() + ")");
            return user;
            
        } catch (SQLException e) {
            System.err.println("Error saving user: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            throw new RuntimeException("Failed to save user", e);
        }
    }
    
    @Override
    public void update(User user) {
<<<<<<< HEAD
        String sql = "UPDATE users SET username=?, full_name=?, role=?, is_active=? " +
                     "WHERE id=?";
        
        try (Connection conn = getConnection();
=======
        String sql = "UPDATE users SET username=?, full_name=?, role=?, is_active=? WHERE id=?";
        
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getFullName());
            stmt.setString(3, user.getRole());
            stmt.setBoolean(4, user.isActive());
            stmt.setInt(5, user.getId());
            
            int rowsUpdated = stmt.executeUpdate();
            
            if (rowsUpdated == 0) {
                throw new SQLException("User not found with ID: " + user.getId());
            }
            
            System.out.println("✅ User updated: " + user.getUsername());
            
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
            throw new RuntimeException("Failed to update user", e);
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        }
    }
    
    @Override
    public void updatePassword(Integer userId, String newPasswordHash) {
        String sql = "UPDATE users SET password_hash=? WHERE id=?";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newPasswordHash);  // ALREADY hashed!
            stmt.setInt(2, userId);
            
            int rowsUpdated = stmt.executeUpdate();
            
            if (rowsUpdated == 0) {
                throw new SQLException("User not found with ID: " + userId);
            }
=======
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newPasswordHash);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            
            System.out.println("✅ Password updated for user ID: " + userId);
            
        } catch (SQLException e) {
            System.err.println("Error updating password: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
            throw new RuntimeException("Failed to update password", e);
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        }
    }
    
    @Override
    public void updateLastLogin(Integer userId) {
        String sql = "UPDATE users SET last_login=CURRENT_TIMESTAMP WHERE id=?";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error updating last login: " + e.getMessage());
<<<<<<< HEAD
            // Don't throw - login shouldn't fail just because timestamp update failed
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        }
    }
    
    @Override
    public void deactivate(Integer userId) {
        String sql = "UPDATE users SET is_active=false WHERE id=?";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            System.out.println("✅ User deactivated: " + userId);
            
        } catch (SQLException e) {
            System.err.println("Error deactivating user: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        }
    }
    
    @Override
    public void activate(Integer userId) {
        String sql = "UPDATE users SET is_active=true WHERE id=?";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            System.out.println("✅ User activated: " + userId);
            
        } catch (SQLException e) {
            System.err.println("Error activating user: " + e.getMessage());
<<<<<<< HEAD
            e.printStackTrace();
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        }
    }
    
    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM users";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
<<<<<<< HEAD
                return rs.getInt(1);  // Column index 1 = first column
=======
                return rs.getInt(1);
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            }
        } catch (SQLException e) {
            System.err.println("Error counting users: " + e.getMessage());
        }
        
        return 0;
    }
    
    @Override
    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        
<<<<<<< HEAD
        try (Connection conn = getConnection();
=======
        try (Connection conn = dataSource.getConnection();
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Maps a database row (ResultSet) to a User object.
     * 
     * WHY A SEPARATE METHOD?
     * This mapping logic is used by EVERY query method.
     * Instead of duplicating it 10 times, we write it once.
     * If the database schema changes, we only update ONE place.
     * 
     * @param rs The ResultSet pointing to the current row
     * @return A fully populated User object
     */
    private User mapRowToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(rs.getString("role"));
        user.setActive(rs.getBoolean("is_active"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setLastLogin(rs.getTimestamp("last_login"));
        return user;
    }
}