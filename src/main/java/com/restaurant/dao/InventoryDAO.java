package com.restaurant.dao;

import com.restaurant.model.Ingredient;
import com.restaurant.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Inventory operations.
 * Demonstrates: DAO pattern, PreparedStatement, methods with stock management logic,
 * shows inventory deduction and restoration with validation.
 */
public class InventoryDAO {

    private Connection connection;

    public InventoryDAO() {
        this.connection = DatabaseConnection.getConnection();
    }

    /**
     * Get all ingredients.
     * Demonstrates: Method with SELECT and ResultSet processing
     */
    public java.util.List<Ingredient> getAllIngredients() {
        String sql = "SELECT * FROM ingredients ORDER BY ingredient_name";
        java.util.List<Ingredient> ingredients = new java.util.ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Ingredient ingredient = new Ingredient();
                ingredient.setIngredientId(rs.getInt("ingredient_id"));
                ingredient.setIngredientName(rs.getString("ingredient_name"));
                ingredient.setQuantity(rs.getDouble("quantity"));
                ingredient.setUnit(rs.getString("unit"));
                ingredient.setMinimumStock(rs.getDouble("minimum_stock"));
                ingredient.setUnitPrice(rs.getDouble("unit_price"));
                ingredient.setPerishable(rs.getBoolean("is_perishable"));
                ingredient.setSupplier(rs.getString("supplier"));
                ingredient.setLastRestocked(rs.getDate("last_restocked") != null
                        ? rs.getDate("last_restocked").toLocalDate() : null);
                ingredients.add(ingredient);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all ingredients: " + e.getMessage());
        }
        return ingredients;
    }

    /**
     * Get ingredient by ID.
     * Demonstrates: Method with SELECT by primary key
     */
    public Ingredient getIngredientById(int ingredientId) {
        String sql = "SELECT * FROM ingredients WHERE ingredient_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, ingredientId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Ingredient ingredient = new Ingredient();
                    ingredient.setIngredientId(rs.getInt("ingredient_id"));
                    ingredient.setIngredientName(rs.getString("ingredient_name"));
                    ingredient.setQuantity(rs.getDouble("quantity"));
                    ingredient.setUnit(rs.getString("unit"));
                    ingredient.setMinimumStock(rs.getDouble("minimum_stock"));
                    ingredient.setUnitPrice(rs.getDouble("unit_price"));
                    ingredient.setPerishable(rs.getBoolean("is_perishable"));
                    ingredient.setSupplier(rs.getString("supplier"));
                    ingredient.setLastRestocked(rs.getDate("last_restocked") != null
                            ? rs.getDate("last_restocked").toLocalDate() : null);
                    return ingredient;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting ingredient by ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Get ingredient by name.
     * Demonstrates: Method with SELECT and WHERE clause
     */
    public Ingredient getIngredientByName(String name) {
        String sql = "SELECT * FROM ingredients WHERE ingredient_name = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Ingredient ingredient = new Ingredient();
                    ingredient.setIngredientId(rs.getInt("ingredient_id"));
                    ingredient.setIngredientName(rs.getString("ingredient_name"));
                    ingredient.setQuantity(rs.getDouble("quantity"));
                    ingredient.setUnit(rs.getString("unit"));
                    ingredient.setMinimumStock(rs.getDouble("minimum_stock"));
                    ingredient.setUnitPrice(rs.getDouble("unit_price"));
                    ingredient.setPerishable(rs.getBoolean("is_perishable"));
                    ingredient.setSupplier(rs.getString("supplier"));
                    ingredient.setLastRestocked(rs.getDate("last_restocked") != null
                            ? rs.getDate("last_restocked").toLocalDate() : null);
                    return ingredient;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting ingredient by name: " + e.getMessage());
        }
        return null;
    }

    /**
     * Update ingredient stock (deduct or add).
     * Demonstrates: Method with UPDATE and business logic for stock management
     * Returns true if successful, false if insufficient stock
     */
    public boolean updateStock(int ingredientId, double quantityToDeduct, String action) {
        if (quantityToDeduct <= 0) {
            return false;
        }

        Ingredient ingredient = getIngredientById(ingredientId);
        if (ingredient == null) {
            return false;
        }

        boolean success = false;

        switch (action) {
            case "DEDUCT":
                // Check if sufficient stock available
                if (ingredient.getQuantity() >= quantityToDeduct) {
                    double newQuantity = ingredient.getQuantity() - quantityToDeduct;
                    String sql = "UPDATE ingredients SET quantity = ? WHERE ingredient_id = ?";

                    try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                        pstmt.setDouble(1, newQuantity);
                        pstmt.setInt(2, ingredientId);

                        int rowsAffected = pstmt.executeUpdate();
                        if (rowsAffected > 0) {
                            // Create inventory log
                            createInventoryLog(ingredientId, quantityToDeduct, "DEDUCT", "ORDER");
                            ingredient.setQuantity(newQuantity);
                            success = true;
                        }
                    } catch (SQLException e) {
                        System.err.println("Error deducting stock: " + e.getMessage());
                    }
                } else {
                    System.err.println("Insufficient stock for ingredient: " + ingredient.getIngredientName());
                    System.err.println("Available: " + ingredient.getQuantity() + ", Required: " + quantityToDeduct);
                }
                break;

            case "ADD":
                double addQuantity = ingredient.getQuantity() + quantityToDeduct;
                String addSql = "UPDATE ingredients SET quantity = ? WHERE ingredient_id = ?";

                try (PreparedStatement pstmt = connection.prepareStatement(addSql)) {
                    pstmt.setDouble(1, addQuantity);
                    pstmt.setInt(2, ingredientId);

                    int rowsAffected = pstmt.executeUpdate();
                    if (rowsAffected > 0) {
                        // Create inventory log
                        createInventoryLog(ingredientId, quantityToDeduct, "ADD", "RESTOCK");
                        ingredient.setQuantity(addQuantity);
                        success = true;
                    }
                } catch (SQLException e) {
                    System.err.println("Error adding stock: " + e.getMessage());
                }
                break;

            case "RESTORE":
                // Restore previous quantity (e.g., after order cancellation)
                // In a full implementation, would reference the inventory log
                String restoreSql = "UPDATE ingredients SET quantity = ? WHERE ingredient_id = ?";

                try (PreparedStatement pstmt = connection.prepareStatement(restoreSql)) {
                    // For demo, restore to minimum stock + some amount
                    pstmt.setDouble(1, ingredient.getMinimumStock() + quantityToDeduct);
                    pstmt.setInt(2, ingredientId);

                    int rowsAffected = pstmt.executeUpdate();
                    if (rowsAffected > 0) {
                        createInventoryLog(ingredientId, quantityToDeduct, "RESTORE", "ADJUSTMENT");
                        ingredient.setQuantity(ingredient.getMinimumStock() + quantityToDeduct);
                        success = true;
                    }
                } catch (SQLException e) {
                    System.err.println("Error restoring stock: " + e.getMessage());
                }
                break;

            default:
                System.err.println("Invalid action: " + action);
                break;
        }

        return success;
    }

    /**
     * Create inventory log entry.
     * Demonstrates: Method with INSERT and audit trail
     */
    private boolean createInventoryLog(int ingredientId, double quantityChanged, String action,
                                       String referenceType) {
        String sql = "INSERT INTO inventory_logs (ingredient_id, quantity_changed, action, reference_id, created_at) "
                + "VALUES (?, ?, ?, ?, NOW())";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, ingredientId);
            pstmt.setDouble(2, quantityChanged);
            pstmt.setString(3, action);
            pstmt.setInt(4, 0); // reference_id - in full app would be order ID

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error creating inventory log: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get low stock ingredients.
     * Demonstrates: Method with WHERE clause filtering for minimum stock
     */
    public java.util.List<Ingredient> getLowStockIngredients() {
        String sql = "SELECT * FROM ingredients WHERE quantity <= minimum_stock ORDER BY ingredient_name";
        java.util.List<Ingredient> lowStock = new java.util.ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Ingredient ingredient = new Ingredient();
                ingredient.setIngredientId(rs.getInt("ingredient_id"));
                ingredient.setIngredientName(rs.getString("ingredient_name"));
                ingredient.setQuantity(rs.getDouble("quantity"));
                ingredient.setUnit(rs.getString("unit"));
                ingredient.setMinimumStock(rs.getDouble("minimum_stock"));
                ingredient.setUnitPrice(rs.getDouble("unit_price"));
                ingredient.setPerishable(rs.getBoolean("is_perishable"));
                ingredient.setSupplier(rs.getString("supplier"));
                lowStock.add(ingredient);
            }
        } catch (SQLException e) {
            System.err.println("Error getting low stock ingredients: " + e.getMessage());
        }
        return lowStock;
    }

    /**
     * Get ingredient history/logs.
     * Demonstrates: Method with SELECT and JOIN
     */
    public java.util.List<Object[]> getIngredientHistory(int ingredientId) {
        String sql = "SELECT il.*, i.ingredient_name FROM inventory_logs il "
                + "LEFT JOIN ingredients i ON il.ingredient_id = i.ingredient_id "
                + "WHERE il.ingredient_id = ? ORDER BY il.created_at DESC";

        java.util.List<Object[]> history = new java.util.ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, ingredientId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Object[] entry = new Object[5];
                    entry[0] = rs.getInt("log_id");
                    entry[1] = rs.getInt("ingredient_id");
                    entry[2] = rs.getDouble("quantity_changed");
                    entry[3] = rs.getString("action");
                    entry[4] = rs.getTimestamp("created_at");
                    history.add(entry);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting ingredient history: " + e.getMessage());
        }
        return history;
    }

    /**
     * Close the database connection.
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}