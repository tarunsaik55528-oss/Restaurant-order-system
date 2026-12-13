package com.restaurant.dao;

import com.restaurant.model.FoodIngredient;
import com.restaurant.model.Ingredient;
import com.restaurant.model.FoodItem;
import com.restaurant.util.DatabaseConnection;
import com.restaurant.model.IngredientUnit;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for Food Ingredient (recipe) database operations.
 */
public class FoodIngredientDAO {

    public boolean addRecipeIngredient(Connection conn, FoodIngredient foodIngredient) throws SQLException {
        String sql = "INSERT INTO food_ingredients (food_item_id, ingredient_id, quantity_required, unit) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, foodIngredient.getFoodItemId());
            pstmt.setInt(2, foodIngredient.getIngredientId());
            pstmt.setBigDecimal(3, foodIngredient.getQuantityRequired() != null ? foodIngredient.getQuantityRequired() : BigDecimal.ZERO);
            pstmt.setString(4, foodIngredient.getUnit() != null ? foodIngredient.getUnit().name() : "g");
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean removeRecipeIngredient(Connection conn, int foodItemId, int ingredientId) throws SQLException {
        String sql = "DELETE FROM food_ingredients WHERE food_item_id = ? AND ingredient_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, foodItemId);
            pstmt.setInt(2, ingredientId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Ingredient> getIngredientsByFoodItem(Connection conn, int foodItemId) throws SQLException {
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

    public FoodIngredient getRecipeForFoodItem(Connection conn, int foodItemId) throws SQLException {
        String sql = "SELECT fi.*, i.ingredient_name, i.unit as ingredient_unit, i.current_stock as current_stock_value FROM food_ingredients fi JOIN ingredients i ON fi.ingredient_id = i.ingredient_id WHERE fi.food_item_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, foodItemId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToFoodIngredient(rs);
                }
            }
        }
        return null;
    }

    private FoodIngredient mapResultSetToFoodIngredient(ResultSet rs) throws SQLException {
        FoodIngredient fi = new FoodIngredient();
        fi.setFoodIngredientId(rs.getInt("food_ingredient_id"));
        fi.setFoodItemId(rs.getInt("food_item_id"));
        fi.setIngredientId(rs.getInt("ingredient_id"));
        fi.setQuantityRequired(rs.getBigDecimal("quantity_required"));
        try {
            fi.setUnit(IngredientUnit.valueOf(rs.getString("unit")));
        } catch (IllegalArgumentException e) {
            fi.setUnit(IngredientUnit.KG);
        }
        return fi;
    }
}