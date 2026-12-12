package com.restaurant.service;

import com.restaurant.model.User;
import com.restaurant.model.Customer;
import com.restaurant.dao.UserDAO;
import com.restaurant.util.PasswordUtil;
import com.restaurant.util.ValidationUtil;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Authentication Service containing business logic for authentication.
 * Demonstrates: Service layer pattern, separation of concerns.
 * Business logic lives here - not in Servlets or DAO.
 */
public class AuthenticationService {

    private static final Logger logger = Logger.getLogger(AuthenticationService.class.getName());
    private UserDAO userDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Register a new user.
     * Demonstrates: Complete registration flow with validation,
     * password hashing, and role enforcement.
     * Only CUSTOMER role allowed for self-registration.
     */
    public boolean registerUser(User user) {
        // Step 1: Validate registration inputs
        if (!validateRegistration(user)) {
            logger.warning("Registration validation failed for: " + user.getEmail());
            return false;
        }

        // Step 2: Check if email already exists
        if (userDAO.emailExists(user.getEmail())) {
            logger.warning("Duplicate email attempt: " + user.getEmail());
            return false; // Email already registered
        }

        // Step 3: Hash the password BEFORE saving
        String hashedPassword = PasswordUtil.hashPassword(user.getPasswordHash());
        user.setPasswordHash(hashedPassword);

        // Step 4: Set role to CUSTOMER for self-registration (enforced in User class)
        // User already sets role to CUSTOMER in the constructor/setRole

        // Step 5: Create user in database
        boolean created = userDAO.createUser(user);

        if (created) {
            logger.info("User registered successfully: " + user.getEmail());
        } else {
            logger.warning("Failed to create user: " + user.getEmail());
        }
        return created;
    }

    /**
     * Authenticate (login) a user.
     * Demonstrates: Login flow with password verification and session setup.
     */
    public User authenticateUser(String email, String password) {
        // Step 1: Validate inputs
        if (email == null || password == null || email.isEmpty() || password.isEmpty()) {
            return null;
        }

        // Step 2: Find user by email
        User user = userDAO.findByEmail(email);
        if (user == null) {
            logger.warning("Login attempt with unknown email: " + email);
            return null; // User not found
        }

        // Step 3: Check if account is active
        if (!user.isActive()) {
            logger.warning("Login attempt with inactive account: " + email);
            return null; // Account inactive
        }

        // Step 4: Verify password hash
        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            logger.warning("Failed login attempt for: " + email + " - incorrect password");
            return null; // Password incorrect
        }

        // Step 5: Return authenticated user
        logger.info("User authenticated successfully: " + email);
        return user;
    }

    /**
     * Validate registration inputs.
     * Demonstrates: Reusable validation logic
     */
    private boolean validateRegistration(User user) {
        // Validate name
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            System.err.println("Validation error: Name cannot be empty");
            return false;
        }

        // Validate email format
        if (user.getEmail() == null || !ValidationUtil.isValidEmail(user.getEmail())) {
            System.err.println("Validation error: Invalid email format");
            return false;
        }

        // Validate password
        String password = user.getPasswordHash(); // User stores raw password, we hash it
        if (password == null || password.length() < 6) {
            System.err.println("Validation error: Password must be at least 6 characters");
            return false;
        }

        // In a full implementation, would also check password complexity,
        // confirmPassword match, etc.

        return true;
    }

    /**
     * Get user by ID from DAO.
     */
    public User getUserById(int userId) {
        return userDAO.findById(userId);
    }

    /**
     * Check if email is available for registration.
     */
    public boolean isEmailAvailable(String email) {
        return !userDAO.emailExists(email);
    }

    /**
     * Update user active status.
     */
    public boolean updateUserStatus(int userId, boolean active) {
        return userDAO.updateUserStatus(userId, active);
    }

    /**
     * Get all users with a specific role.
     */
    public java.util.List<User> getUsersByRole(String role) {
        return userDAO.getUsersByRole(role);
    }

    /**
     * Close the service and release resources.
     */
    public void close() {
        if (userDAO != null) {
            userDAO.close();
        }
    }
}