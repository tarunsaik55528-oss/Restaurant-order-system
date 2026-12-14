package com.restaurant.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class for database connection.
 * Reads configuration from environment variables for production deployment.
 * Demonstrates: Utility class pattern, encapsulation of connection details,
 * environment-based configuration for portable deployment.
 */
public class DatabaseConnection {

    // Database configuration - read from environment variables in production
    private static final String DB_URL_PREFIX = "jdbc:mysql://";
    private static String dbUrl;
    private static String dbUsername;
    private static String dbPassword;

    private static final Logger logger = Logger.getLogger(DatabaseConnection.class.getName());

    // Connection instance
    private static Connection connection = null;

    static {
        // Initialize from environment variables at class load time
        String dbHost = System.getenv("DB_HOST");
        String dbPort = System.getenv("DB_PORT");
        String dbUsernameFromEnv = System.getenv("DB_USERNAME");
        String dbPasswordFromEnv = System.getenv("DB_PASSWORD");
        String dbName = System.getenv("DB_NAME");

        // Check if we have full production configuration
        boolean hasProductionConfig = dbHost != null && !dbHost.isEmpty()
            && dbPort != null && !dbPort.isEmpty()
            && dbName != null && !dbName.isEmpty()
            && dbUsernameFromEnv != null && !dbUsernameFromEnv.isEmpty()
            && dbPasswordFromEnv != null && !dbPasswordFromEnv.isEmpty();

        if (hasProductionConfig) {
            // Production: use environment variables (e.g., Railway, Render)
            dbUsername = dbUsernameFromEnv;
            dbPassword = dbPasswordFromEnv;
            dbUrl = DB_URL_PREFIX + dbHost + ":" + dbPort + "/" + dbName;
            logger.info("DatabaseConnection initialized with URL: " + dbUrl + " (production mode via env vars)");
        } else {
            // Fallback for local development only
            dbUrl = "jdbc:mysql://localhost:3306/restaurant_management";
            dbUsername = "root";
            dbPassword = "password";
            logger.warning("DatabaseConnection using local development defaults - set DB_HOST, DB_PORT, DB_NAME, DB_USERNAME, DB_PASSWORD for production deployment");
        }

        logger.info("DatabaseConnection initialized with URL: " + (dbUrl != null ? dbUrl : "fallback local"));
    }

    /**
     * Get a database connection.
     * Uses JDBC prepared statement pattern.
     * In production, DB_URL, DB_USERNAME, and DB_PASSWORD should be set as environment variables.
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Load MySQL JDBC driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
                logger.info("Database connection established successfully via: " + dbUrl);
            }
            return connection;
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "MySQL JDBC Driver not found", e);
            throw new RuntimeException("MySQL JDBC Driver not found", e);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database connection failed", e);
            throw new RuntimeException("Database connection failed: " + e.getMessage(), e);
        }
    }

    /**
     * Close the database connection.
     * Demonstrates: Utility method for cleaning up resources
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
                logger.info("Database connection closed successfully");
            }
        } catch (SQLException e) {
            logger.log(Level.WARNING, "Failed to close database connection", e);
        }
    }

    /**
     * Check if the connection is active.
     * Demonstrates: Utility method for connection status
     */
    public static boolean isConnectionActive() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Set database configuration from environment variables.
     * Demonstrates: Method for configuring connection parameters
     * In production, use environment variables
     *
     * @param url      Database URL
     * @param username Database username
     * @param password Database password
     */
    public static void setConfiguration(String url, String username, String password) {
        dbUrl = url;
        dbUsername = username;
        dbPassword = password;
        logger.info("Database configuration updated");
    }

    /**
     * Get the database URL.
     * Demonstrates: Getter method for configuration
     */
    public static String getDbUrl() {
        return dbUrl;
    }

    /**
     * Get the database username.
     * Demonstrates: Getter method for configuration
     */
    public static String getDbUsername() {
        return dbUsername;
    }

    /**
     * Get the database password.
     * Demonstrates: Getter method for configuration
     */
    public static String getDbPassword() {
        return dbPassword;
    }
}