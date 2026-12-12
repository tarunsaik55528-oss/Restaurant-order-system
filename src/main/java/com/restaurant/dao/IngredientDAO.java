package com.restaurant.dao;

import com.restaurant.model.Ingredient;
import com.restaurant.model.IngredientUnit;
import com.restaurant.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for Ingredient database operations.
 */
public class IngredientDAO {

    public boolean createIngredient(Connection conn, Ingredient ingredient) throws SQLException {
        String sql = "INSERT INTO ingredients (ingredient_name, unit, current_stock, minimum_stock, reorder_level, is_active, supplier, last_restocked) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, ingredient.getIngredientName());
            pstmt.setString(2, ingredient.getUnit().name());
            pstmt.setBigDecimal(3, ingredient.getCurrentStock() != null ? ingredient.getCurrentStock() : BigDecimal.ZERO);
            pstmt.setBigDecimal(4, ingredient.getMinimumStock() != null ? ingredient.getMinimumStock() : BigDecimal.ZERO);
            pstmt.setBigDecimal(5, ingredient.getReorderLevel() != null ? ingredient.getReorderLevel() : BigDecimal.ZERO);
            pstmt.setBoolean(6, ingredient.isActive());
            pstmt.setString(7, ingredient.getSupplier() != null ? ingredient.getSupplier() : "");
            pstmt.setTimestamp(8, ingredient.getLastRestocked() != null ? java.sql.Timestamp.valueOf(ingredient.getLastRestocked()) : null);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        ingredient.setIngredientId(rs.getInt(1));
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public Ingredient getIngredientById(Connection conn, int ingredientId) throws SQLException {
        String sql = "SELECT * FROM ingredients WHERE ingredient_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, ingredientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToIngredient(rs);
                }
            }
        }
        return null;
    }

    public List<Ingredient> getAllIngredients(Connection conn) throws SQLException {
        List<Ingredient> list = new ArrayList<>();
        String sql = "SELECT * FROM ingredients WHERE is_active = 1 ORDER BY ingredient_name ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToIngredient(rs));
            }
        }
        return list;
    }

    public List<Ingredient> getActiveIngredients(Connection conn) throws SQLException {
        List<Ingredient> list = new ArrayList<>();
        String sql = "SELECT * FROM ingredients WHERE is_active = 1 ORDER BY ingredient_name ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToIngredient(rs));
            }
        }
        return list;
    }

    public List<Ingredient> getLowStockIngredients(Connection conn) throws SQLException {
        List<Ingredient> list = new ArrayList<>();
        String sql = "SELECT * FROM ingredients WHERE current_stock <= minimum_stock AND is_active = 1 ORDER BY (current_stock - minimum_stock) ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToIngredient(rs));
            }
        }
        return list;
    }

    public boolean updateStock(Connection conn, int ingredientId, BigDecimal newStock) throws SQLException {
        String sql = "UPDATE ingredients SET current_stock = ?, updated_at = NOW() WHERE ingredient_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBigDecimal(1, newStock != null ? newStock : BigDecimal.ZERO);
            pstmt.setInt(2, ingredientId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean setStock(Connection conn, int ingredientId, BigDecimal quantity, String unit) throws SQLException {
        String sql = "UPDATE ingredients SET current_stock = ?, unit = ?, updated_at = NOW() WHERE ingredient_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBigDecimal(1, quantity != null ? quantity : BigDecimal.ZERO);
            pstmt.setString(2, unit != null ? unit : "kg");
            pstmt.setInt(3, ingredientId);
            return pstmt.executeUpdate() > 0;
        }
    }

    private Ingredient mapResultSetToIngredient(ResultSet rs) throws SQLException {
        Ingredient ingredient = new Ingredient();
        ingredient.setIngredientId(rs.getInt("ingredient_id"));
        ingredient.setIngredientName(rs.getString("ingredient_name"));
        try {
            ingredient.setUnit(IngredientUnit.valueOf(rs.getString("unit")));
        } catch (IllegalArgumentException e) {
            ingredient.setUnit(IngredientUnit.KG);
        }
        ingredient.setCurrentStock(rs.getBigDecimal("current_stock"));
        ingredient.setMinimumStock(rs.getBigDecimal("minimum_stock"));
        ingredient.setReorderLevel(rs.getBigDecimal("reorder_level"));
        ingredient.setActive(rs.getBoolean("is_active"));
        ingredient.setIngredientId(rs.getInt("ingredient_id"));
        ingredient.setCurrentStock(rs.getBigDecimal("current_stock"));
        if (rs.getString("supplier") != null) {
            ingredient.setSupplier(rs.getString("supplier"));
        }
        if (rs.getTimestamp("last_restocked") != null) {
            ingredient.setLastRestocked(rs.getTimestamp("last_restocked").toLocalDateTime());
        }
        return ingredient;
    }
}
