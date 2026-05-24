package com.posapp.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility class for password hashing and verification.
 * Uses BCrypt - an industry-standard adaptive hashing algorithm.
 * 
 * WHY BCrypt?
 * - It's SLOW by design (takes ~0.1 seconds to hash)
 * - This makes brute-force attacks impractical
 * - The "salt" is built into the hash (no separate storage needed)
 * - The cost factor (10) means 2^10 = 1024 hashing rounds
 */
public class PasswordUtil {
    
    // Cost factor: 10 means 2^10 = 1024 rounds of hashing
    // Higher = more secure but slower (12 is common for sensitive apps)
    private static final int BCRYPT_ROUNDS = 10;
    
    /**
     * Hashes a plain-text password using BCrypt.
     * 
     * Example: "admin123" → "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"
     * 
     * @param plainPassword The raw password from user input
     * @return The BCrypt hash (includes salt, ready to store in DB)
     */
    public static String hash(String plainPassword) {
        // BCrypt.gensalt(10) creates a random salt with cost factor 10
        // The salt is embedded in the result, so we don't store it separately
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_ROUNDS));
    }
    
    /**
     * Verifies a password against a stored hash.
     * 
     * This is used during LOGIN:
     * - User types "admin123" in the password field
     * - We fetch the stored hash from the database
     * - This method checks if they match
     * 
     * @param plainPassword What the user just typed
     * @param storedHash    What's in the database (from when they created account)
     * @return true if password matches, false otherwise
     */
    public static boolean verify(String plainPassword, String storedHash) {
<<<<<<< HEAD
        try {
            // BCrypt.checkpw extracts the salt from storedHash,
            // hashes plainPassword with that same salt,
            // and compares the results
            return BCrypt.checkpw(plainPassword, storedHash);
        } catch (Exception e) {
            // If storedHash is corrupted or not a valid BCrypt hash
            System.err.println("Error verifying password: " + e.getMessage());
            return false;
        }
=======
        if (plainPassword == null || storedHash == null) {
            return false;
        }

        try {
            // BCrypt.checkpw extracts the salt from storedHash,
            // hashes plainPassword with that same salt,
            // and compares the results
            return BCrypt.checkpw(plainPassword, storedHash);
        } catch (IllegalArgumentException e) {
            // If storedHash is not a valid BCrypt hash, fall back to a direct comparison.
            // This is only used for compatibility with improperly seeded databases.
            if (storedHash.equals(plainPassword)) {
                System.err.println("Warning: stored password is plain text. Using fallback comparison.");
                return true;
            }
            System.err.println("Error verifying password: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.err.println("Error verifying password: " + e.getMessage());
            return false;
        }
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
    }
    
    /**
     * Quick test method to generate hashes for your test data.
     * Run this main method to create password hashes for new users.
     * 
     * Usage: java com.posapp.util.PasswordUtil admin123
     */
    public static void main(String[] args) {
        if (args.length > 0) {
            String password = args[0];
            String hash = hash(password);
            System.out.println("Password: " + password);
            System.out.println("Hash:     " + hash);
            System.out.println("Verify:   " + verify(password, hash));
        } else {
            // Generate hashes for our test users
            System.out.println("=== Test User Password Hashes ===\n");
            
            String adminHash = hash("admin123");
            System.out.println("admin123 → " + adminHash);
            System.out.println("Verify: " + verify("admin123", adminHash));
            
            System.out.println();
            
            String cashierHash = hash("cash123");
            System.out.println("cash123 → " + cashierHash);
            System.out.println("Verify: " + verify("cash123", cashierHash));
        }
    }
}