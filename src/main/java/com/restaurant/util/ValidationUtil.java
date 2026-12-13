package com.restaurant.util;

/**
 * Utility class for input validation.
 * Demonstrates: Utility class, methods with validation logic,
 * reusable validation for both frontend and backend.
 */
public class ValidationUtil {

    /**
     * Validate email format using regex.
     * Demonstrates: Method with regex validation
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        // Basic email regex pattern - standard format
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(emailRegex);
    }

    /**
     * Validate that a string is not empty and meets length requirements.
     * Demonstrates: Method with multiple validation checks
     */
    public static boolean isNotEmpty(String value, int minLength, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        String trimmed = value.trim();
        return trimmed.length() >= minLength && trimmed.length() <= maxLength;
    }

    /**
     * Validate that a price is non-negative.
     * Demonstrates: Method with numeric validation
     */
    public static boolean isValidPrice(double price) {
        return price >= 0;
    }

    /**
     * Validate that a quantity is positive.
     * Demonstrates: Method with integer validation
     */
    public static boolean isValidQuantity(int quantity) {
        return quantity > 0;
    }

    /**
     * Validate order status.
     * Demonstrates: Method with enum-like validation
     */
    public static boolean isValidOrderStatus(String status) {
        if (status == null) {
            return false;
        }
        String[] validStatuses = {"PENDING", "CONFIRMED", "PREPARING", "READY", "COMPLETED", "CANCELLED"};
        for (String validStatus : validStatuses) {
            if (validStatus.equalsIgnoreCase(status)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Validate priority level.
     * Demonstrates: Method with enum-like validation
     */
    public static boolean isValidPriority(String priority) {
        if (priority == null) {
            return false;
        }
        String[] validPriorities = {"NORMAL", "HIGH", "URGENT"};
        for (String validPriority : validPriorities) {
            if (validPriority.equalsIgnoreCase(priority)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Validate that a date string is in a valid format.
     * Demonstrates: Method with string pattern validation
     */
    public static boolean isValidDateFormat(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return false;
        }
        // Simple format check: yyyy-MM-dd
        return dateStr.matches("\\d{4}-\\d{2}-\\d{2}");
    }

    /**
     * Validate phone number format (basic check).
     * Demonstrates: Method with phone number pattern
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return true; // Optional field
        }
        // Allow digits, spaces, dashes, and plus sign
        String phoneRegex = "^[+]?[0-9\\s-]{7,15}$";
        return phone.matches(phoneRegex);
    }

    /**
     * Check if string is a valid number (integer).
     * Demonstrates: Method with text parsing validation
     */
    public static boolean isValidInteger(String str) {
        if (str == null) {
            return false;
        }
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Check if string is a valid double.
     * Demonstrates: Method with number parsing validation
     */
    public static boolean isValidDouble(String str) {
        if (str == null) {
            return false;
        }
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validate and trim input string.
     * Demonstrates: Method with side effects (trimming)
     */
    public static String safeTrim(String input) {
        if (input == null) {
            return null;
        }
        return input.trim();
    }

    /**
     * Validate that a string is within a length range.
     * Demonstrates: Method with length checking
     */
    public static boolean isWithinLength(String str, int min, int max) {
        if (str == null) {
            return false;
        }
        int length = str.length();
        return length >= min && length <= max;
    }

    /**
     * Validate user name.
     * Demonstrates: Method for registration validation
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return name.trim().length() >= 2 && name.trim().length() <= 100;
    }

    /**
     * Validate role string.
     * Demonstrates: Method for role validation
     */
    public static boolean isValidRole(String role) {
        if (role == null) {
            return false;
        }
        return role.equals("CUSTOMER") || role.equals("ADMIN") || role.equals("KITCHEN");
    }
}