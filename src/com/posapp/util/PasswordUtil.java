package com.posapp.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {
    
    private static final int BCRYPT_ROUNDS = 10;
    
    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_ROUNDS));
    }
    
    public static boolean verify(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null) {
            return false;
        }

        try {
            return BCrypt.checkpw(plainPassword, storedHash);
        } catch (IllegalArgumentException e) {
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
    }
    
    public static void main(String[] args) {
        if (args.length > 0) {
            String password = args[0];
            String hash = hash(password);
            System.out.println("Password: " + password);
            System.out.println("Hash:     " + hash);
            System.out.println("Verify:   " + verify(password, hash));
        } else {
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