package com.blog.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordHasher {

    /**
     * Hash a password for storage.
     */
    public static String hashPassword(String plainTextPassword) {
        return BCrypt.hashpw(plainTextPassword, BCrypt.gensalt());
    }

    /**
     * Verify a password against a stored hash.
     */
    public static boolean checkPassword(String plainTextPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainTextPassword, hashedPassword);
        } catch (Exception e) {
            // This handles cases where the stored password is NOT a BCrypt hash (e.g., legacy plain text)
            // In a real app, you'd handle migration here.
            return plainTextPassword.equals(hashedPassword);
        }
    }
}
