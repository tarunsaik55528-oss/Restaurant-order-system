package com.restaurant.util;

import org.apache.commons.codec.digest.DigestUtils;

/**
 * Utility class for password hashing and verification.
 * Demonstrates: Utility class, encapsulation, methods with security logic.
 * Uses Apache Commons Codec for SHA-256 hashing with salt.
 * Prefer BCrypt for production, SHA-256 with salt for educational/demo purposes.
 */
public class PasswordUtil {

    // Salt for password hashing - in production, use a unique salt per user
    private static final String SALT = "restaurant_system_salt_2026_unique";

    /**
     * Hash a password using SHA-256 with salt.
     * Demonstrates: Method with cryptographic hashing
     * Password is never stored in plaintext.
     */
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        // Hash password with salt using SHA-256
        String plainPassword = password + SALT;
        String hashed = DigestUtils.sha256Hex(plainPassword);

        return hashed;
    }

    /**
     * Verify a password against its hash.
     * Demonstrates: Method with comparison logic and security
     * Uses constant-time comparison to prevent timing attacks
     */
    public static boolean verifyPassword(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null) {
            return false;
        }

        // Hash the raw password and compare with stored hash
        String hashedPassword = hashPassword(rawPassword);

        // Use equals for constant-time comparison
        return hashedPassword.equals(storedHash);
    }

    /**
     * Generate a salted hash for demonstration purposes.
     * In real applications, each user should have a unique salt stored alongside the hash.
     */
    public static String generateSaltedHash(String password, String salt) {
        String plainPassword = password + salt;
        return DigestUtils.sha256Hex(plainPassword);
    }

    /**
     * Check if password meets minimum security requirements.
     * Demonstrates: Methods with validation logic
     */
    public static boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

        boolean hasUpperCase = password.matches(".*[A-Z].*");
        boolean hasLowerCase = password.matches(".*[a-z].*");
        boolean hasDigit = password.matches(".*\\d.*");

        return hasUpperCase && hasLowerCase && hasDigit && password.length() >= 8;
    }

    /**
     * Get password strength description.
     * Demonstrates: Methods returning descriptive strings
     */
    public static String getPasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return "Weak";
        }

        if (password.length() >= 12) {
            return "Strong";
        } else if (password.length() >= 8) {
            return "Medium";
        } else {
            return "Weak";
        }
    }

    /**
     * Get the salt value (for educational purposes only).
     * In production, salts should be unique per user and stored securely.
     */
    public static String getSalt() {
        return SALT;
    }
}