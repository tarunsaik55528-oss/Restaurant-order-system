package com.restaurant.dao;

import com.restaurant.model.Ingredient;
import com.restaurant.model.IngredientUnit;
import com.restaurant.model.InventoryLog;
import com.restaurant.model.InventoryChangeType;
import com.restaurant.service.WastageService;
import com.restaurant.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Inventory operations.
 * Demonstrates: DAO pattern, PreparedStatement, methods with stock management logic,
 * shows inventory deduction and restoration with validation.
 */
public class InventoryDAO {

    private static final Logger logger = Logger.getLogger(InventoryDAO.class.getName());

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
                ingredient.setCurrentStock(BigDecimal.valueOf(rs.getDouble("quantity")));
                ingredient.setUnit(IngredientUnit.valueOf(rs.getString("unit").toUpperCase()));
                ingredient.setMinimumStock(BigDecimal.valueOf(rs.getDouble("minimum_stock")));
                ingredient.setSupplier(rs.getString("supplier"));
                java.time.LocalDateTime lastRestocked = rs.getTimestamp("last_restocked") != null
                        ? rs.getTimestamp("last_restocked").toLocalDateTime() : null;
                ingredient.setLastRestocked(lastRestocked);
                ingredients.add(ingredient);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting all ingredients: " + e.getMessage(), e);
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
                    ingredient.setCurrentStock(BigDecimal.valueOf(rs.getDouble("quantity")));
                    ingredient.setUnit(IngredientUnit.valueOf(rs.getString("unit").toUpperCase()));
                    ingredient.setMinimumStock(BigDecimal.valueOf(rs.getDouble("minimum_stock")));
                    ingredient.setSupplier(rs.getString("supplier"));
                    java.time.LocalDateTime lastRestocked = rs.getTimestamp("last_restocked") != null
                            ? rs.getTimestamp("last_restocked").toLocalDateTime() : null;
                    ingredient.setLastRestocked(lastRestocked);
                    return ingredient;
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting ingredient by ID: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Update ingredient stock.
     * Demonstrates: Method with UPDATE and PreparedStatement
     */
    public boolean updateStock(Connection conn, int ingredientId, BigDecimal newStock) {
        String sql = "UPDATE ingredients SET quantity = ?, minimum_stock = ? WHERE ingredient_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBigDecimal(1, newStock);
            pstmt.setBigDecimal(2, newStock != null ? newStock : BigDecimal.ZERO);
            pstmt.setInt(3, ingredientId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error updating ingredient stock: " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * Create inventory log.
     * Demonstrates: Method with INSERT, PreparedStatement, and inventory tracking
     */
    public boolean createInventoryLog(Connection conn, InventoryLog log) {
        String sql = "INSERT INTO inventory_logs (ingredient_id, change_type, quantity, previous_stock, new_stock, reference_type, reference_id, notes, created_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, log.getIngredientId());
            pstmt.setString(2, log.getChangeType() != null ? log.getChangeType().name() : "");
            pstmt.setBigDecimal(3, log.getQuantity() != null ? log.getQuantity() : BigDecimal.ZERO);
            pstmt.setBigDecimal(4, log.getPreviousStock() != null ? log.getPreviousStock() : BigDecimal.ZERO);
            pstmt.setBigDecimal(5, log.getNewStock() != null ? log.getNewStock() : BigDecimal.ZERO);
            pstmt.setString(6, log.getReferenceType() != null ? log.getReferenceType() : "");
            pstmt.setInt(7, log.getReferenceId());
            pstmt.setString(8, log.getNotes() != null ? log.getNotes() : "");
            pstmt.setInt(9, log.getCreatedBy());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error creating inventory log: " + e.getMessage(), e);
            return false;
        }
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
                    Object[] row = new Object[12];
                    row[0] = rs.getInt("log_id");
                    row[1] = rs.getInt("ingredient_id");
                    row[2] = rs.getString("change_type");
                    row[3] = rs.getBigDecimal("quantity");
                    row[4] = rs.getBigDecimal("previous_stock");
                    row[5] = rs.getBigDecimal("new_stock");
                    row[6] = rs.getString("reference_type");
                    row[7] = rs.getInt("reference_id");
                    row[8] = rs.getString("notes");
                    row[9] = rs.getInt("created_by");
                    row[10] = rs.getTimestamp("created_at");
                    row[11] = rs.getString("ingredient_name");
                    history.add(row);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting ingredient history: " + e.getMessage(), e);
        }
        return history;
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
                ingredient.setCurrentStock(BigDecimal.valueOf(rs.getDouble("quantity")));
                ingredient.setUnit(IngredientUnit.valueOf(rs.getString("unit").toUpperCase()));
                ingredient.setMinimumStock(BigDecimal.valueOf(rs.getDouble("minimum_stock")));
                ingredient.setSupplier(rs.getString("supplier"));
                java.time.LocalDateTime lastRestocked = rs.getTimestamp("last_restocked") != null
                        ? rs.getTimestamp("last_restocked").toLocalDateTime() : null;
                ingredient.setLastRestocked(lastRestocked);
                lowStock.add(ingredient);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting low stock ingredients: " + e.getMessage(), e);
        }
        return lowStock;
    }

    /**
     * Get ingredients by food item.
     * Demonstrates: Method with SELECT and JOIN
     */
    public java.util.List<Ingredient> getIngredientsByFoodItem(Connection conn, int foodItemId) throws SQLException {
        List<Ingredient> list = new ArrayList<>();
        String sql = "SELECT i.*, fi.quantity_required, fi.unit FROM ingredients i JOIN food_ingredients fi ON i.ingredient_id = fi.ingredient_id WHERE fi.food_item_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, foodItemId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Ingredient ing = new Ingredient();
                    ing.setIngredientId(rs.getInt("ingredient_id"));
                    ing.setIngredientName(rs.getString("ingredient_name"));
                    ing.setCurrentStock(BigDecimal.valueOf(rs.getDouble("quantity")));
                    ing.setUnit(IngredientUnit.valueOf(rs.getString("unit")));
                    ing.setMinimumStock(BigDecimal.valueOf(rs.getDouble("minimum_stock")));
                    ing.setUnitPrice(BigDecimal.valueOf(rs.getDouble("unit_price")));
                    ing.setPerishable(rs.getBoolean("is_perishable"));
                    ing.setSupplier(rs.getString("supplier"));
                    list.add(ing);
                }
            }
        }
        return list;
    }

    /**
     * Get all inventory logs.
     * Demonstrates: Method with SELECT and ORDER BY
     */
    public java.util.List<Object[]> getInventoryLogs(Connection conn) {
        String sql = "SELECT * FROM inventory_logs ORDER BY created_at DESC";
        java.util.List<Object[]> logs = new java.util.ArrayList<>();

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Object[] row = new Object[11];
                row[0] = rs.getInt("log_id");
                row[1] = rs.getInt("ingredient_id");
                row[2] = rs.getString("change_type");
                row[3] = rs.getBigDecimal("quantity");
                row[4] = rs.getBigDecimal("previous_stock");
                row[5] = rs.getBigDecimal("new_stock");
                row[6] = rs.getString("reference_type");
                row[7] = rs.getInt("reference_id");
                row[8] = rs.getString("notes");
                row[9] = rs.getInt("created_by");
                row[10] = rs.getTimestamp("created_at");
                logs.add(row);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting inventory logs: " + e.getMessage(), e);
        }
        return logs;
    }
}