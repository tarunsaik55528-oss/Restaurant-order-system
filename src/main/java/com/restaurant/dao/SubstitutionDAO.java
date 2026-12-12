package com.restaurant.dao;

import com.restaurant.model.IngredientSubstitution;
import com.restaurant.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for Ingredient Substitution database operations.
 */
public class SubstitutionDAO {

    public boolean createSubstitution(Connection conn, IngredientSubstitution substitution) throws SQLException {
        String sql = "INSERT INTO ingredient_substitutions (ingredient_id, substitute_ingredient_id, conversion_ratio, is_active) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, substitution.getIngredientId());
            pstmt.setInt(2, substitution.getSubstituteIngredientId());
            pstmt.setBigDecimal(3, substitution.getConversionRatio() != null ? substitution.getConversionRatio() : new java.math.BigDecimal("1.00"));
            pstmt.setBoolean(4, substitution.isActive());
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<IngredientSubstitution> getSubstitutes(Connection conn, int ingredientId) throws SQLException {
        List<IngredientSubstitution> list = new ArrayList<>();
        String sql = "SELECT is.*, i1.ingredient_name as original_name, i2.ingredient_name as substitute_name FROM ingredient_substitutions is " +
                "JOIN ingredients i1 ON is.ingredient_id = i1.ingredient_id " +
                "JOIN ingredients i2 ON is.substitute_ingredient_id = i2.ingredient_id " +
                "WHERE is.ingredient_id = ? AND is.is_active = 1";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, ingredientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    IngredientSubstitution sub = new IngredientSubstitution();
                    sub.setIngredientId(rs.getInt("ingredient_id"));
                    sub.setSubstituteIngredientId(rs.getInt("substitute_ingredient_id"));
                    sub.setConversionRatio(rs.getBigDecimal("conversion_ratio"));
                    sub.setActive(rs.getBoolean("is_active"));
                    list.add(sub);
                }
            }
        }
        return list;
    }

    public boolean updateSubstitution(Connection conn, int substitutionId, boolean isActive) throws SQLException {
        String sql = "UPDATE ingredient_substitutions SET is_active = ?, updated_at = NOW() WHERE substitution_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, isActive);
            pstmt.setInt(2, substitutionId);
            return pstmt.executeUpdate() > 0;
        }
    }
}