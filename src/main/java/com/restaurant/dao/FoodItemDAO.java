package com.restaurant.dao;

import com.restaurant.model.FoodItem;
import com.restaurant.model.Category;
import com.restaurant.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for FoodItem operations.
 * Demonstrates: DAO pattern, PreparedStatement, methods with database operations.
 */
public class FoodItemDAO {

    private Connection connection;

    public FoodItemDAO() {
        this.connection = DatabaseConnection.getConnection();
    }

    /**
     * Get all food items.
     * Demonstrates: Method with SELECT and ResultSet processing
     */
    public java.util.List<FoodItem> getAllFoodItems() {
        String sql = "SELECT fi.*, c.category_name FROM food_items fi "
                + "LEFT JOIN categories c ON fi.category_id = c.category_id";
        java.util.List<FoodItem> items = new java.util.ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                FoodItem item = new FoodItem();
                item.setFoodId(rs.getInt("food_id"));
                item.setCategoryId(rs.getInt("category_id"));
                item.setFoodName(rs.getString("food_name"));
                item.setDescription(rs.getString("description"));
                item.setPrice(rs.getDouble("price"));
                item.setPreparationTime(rs.getInt("preparation_time"));
                item.setAvailable(rs.getBoolean("available"));
                item.setSpicy(rs.getBoolean("is_spicy"));
                item.setVegetarian(rs.getBoolean("is_vegetarian"));
                item.setCalories(rs.getInt("calories"));
                item.setImageUrl(rs.getString("image_url"));

                // Load category name
                String categoryName = rs.getString("category_name");
                if (categoryName != null) {
                    // We could set this, but FoodItem doesn't have a category name field directly
                    // In a full implementation, you'd have a Category class
                }

                items.add(item);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all food items: " + e.getMessage());
        }
        return items;
    }

    /**
     * Get food item by ID.
     * Demonstrates: Method with SELECT by primary key
     */
    public FoodItem getFoodItemById(int foodId) {
        String sql = "SELECT fi.*, c.category_name FROM food_items fi "
                + "LEFT JOIN categories c ON fi.category_id = c.category_id WHERE fi.food_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, foodId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    FoodItem item = new FoodItem();
                    item.setFoodId(rs.getInt("food_id"));
                    item.setCategoryId(rs.getInt("category_id"));
                    item.setFoodName(rs.getString("food_name"));
                    item.setDescription(rs.getString("description"));
                    item.setPrice(rs.getDouble("price"));
                    item.setPreparationTime(rs.getInt("preparation_time"));
                    item.setAvailable(rs.getBoolean("available"));
                    item.setSpicy(rs.getBoolean("is_spicy"));
                    item.setVegetarian(rs.getBoolean("is_vegetarian"));
                    item.setCalories(rs.getInt("calories"));
                    item.setImageUrl(rs.getString("image_url"));
                    return item;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting food item by ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Get food items by category.
     * Demonstrates: Method with SELECT and WHERE clause
     */
    public java.util.List<FoodItem> getFoodItemsByCategory(int categoryId) {
        String sql = "SELECT fi.*, c.category_name FROM food_items fi "
                + "LEFT JOIN categories c ON fi.category_id = c.category_id WHERE fi.category_id = ? "
                + "ORDER BY fi.food_name";
        java.util.List<FoodItem> items = new java.util.ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, categoryId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    FoodItem item = new FoodItem();
                    item.setFoodId(rs.getInt("food_id"));
                    item.setCategoryId(rs.getInt("category_id"));
                    item.setFoodName(rs.getString("food_name"));
                    item.setDescription(rs.getString("description"));
                    item.setPrice(rs.getDouble("price"));
                    item.setPreparationTime(rs.getInt("preparation_time"));
                    item.setAvailable(rs.getBoolean("available"));
                    item.setSpicy(rs.getBoolean("is_spicy"));
                    item.setVegetarian(rs.getBoolean("is_vegetarian"));
                    item.setCalories(rs.getInt("calories"));
                    item.setImageUrl(rs.getString("image_url"));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting food items by category: " + e.getMessage());
        }
        return items;
    }

    /**
     * Search food items by name.
     * Demonstrates: Method with LIKE query and PreparedStatement
     */
    public java.util.List<FoodItem> searchFoodItems(String name) {
        String sql = "SELECT fi.*, c.category_name FROM food_items fi "
                + "LEFT JOIN categories c ON fi.category_id = c.category_id "
                + "WHERE fi.food_name LIKE ? ORDER BY fi.food_name";
        java.util.List<FoodItem> items = new java.util.ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + name + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    FoodItem item = new FoodItem();
                    item.setFoodId(rs.getInt("food_id"));
                    item.setCategoryId(rs.getInt("category_id"));
                    item.setFoodName(rs.getString("food_name"));
                    item.setDescription(rs.getString("description"));
                    item.setPrice(rs.getDouble("price"));
                    item.setPreparationTime(rs.getInt("preparation_time"));
                    item.setAvailable(rs.getBoolean("available"));
                    item.setSpicy(rs.getBoolean("is_spicy"));
                    item.setVegetarian(rs.getBoolean("is_vegetarian"));
                    item.setCalories(rs.getInt("calories"));
                    item.setImageUrl(rs.getString("image_url"));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching food items: " + e.getMessage());
        }
        return items;
    }

    /**
     * Add a new food item.
     * Demonstrates: Method with INSERT and PreparedStatement
     */
    public boolean addFoodItem(FoodItem item) {
        String sql = "INSERT INTO food_items (category_id, food_name, description, price, "
                + "preparation_time, available, active, is_spicy, is_vegetarian, calories, image_url) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, item.getCategoryId());
            pstmt.setString(2, item.getFoodName());
            pstmt.setString(3, item.getDescription());
            pstmt.setDouble(4, item.getPrice()); // Fixed: parameter index 4 for price
            pstmt.setInt(5, item.getPreparationTime());
            pstmt.setBoolean(6, item.isAvailable());
            pstmt.setBoolean(7, item.isActive()); // New: active flag
            pstmt.setBoolean(8, item.isSpicy());
            pstmt.setBoolean(9, item.isVegetarian());
            pstmt.setInt(10, item.getCalories());
            pstmt.setString(11, item.getImageUrl());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error adding food item: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update a food item.
     * Demonstrates: Method with UPDATE and PreparedStatement
     */
    public boolean updateFoodItem(FoodItem item) {
        String sql = "UPDATE food_items SET category_id = ?, food_name = ?, description = ?, "
                + "price = ?, preparation_time = ?, available = ?, is_spicy = ?, "
                + "is_vegetarian = ?, calories = ?, image_url = ? WHERE food_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, item.getCategoryId());
            pstmt.setString(2, item.getFoodName());
            pstmt.setString(3, item.getDescription());
            pstmt.setDouble(4, item.getPrice());
            pstmt.setInt(5, item.getPreparationTime());
            pstmt.setBoolean(6, item.isAvailable());
            pstmt.setBoolean(7, item.isSpicy());
            pstmt.setBoolean(8, item.isVegetarian());
            pstmt.setInt(9, item.getCalories());
            pstmt.setString(10, item.getImageUrl());
            pstmt.setInt(11, item.getFoodId());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating food item: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete a food item.
     * Demonstrates: Method with DELETE and PreparedStatement
     */
    public boolean deleteFoodItem(int foodId) {
        String sql = "DELETE FROM food_items WHERE food_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, foodId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting food item: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get available food items only.
     * Demonstrates: Method with WHERE clause filtering
     */
    public java.util.List<FoodItem> getAvailableFoodItems() {
        String sql = "SELECT fi.*, c.category_name FROM food_items fi "
                + "LEFT JOIN categories c ON fi.category_id = c.category_id WHERE fi.available = 1";
        java.util.List<FoodItem> items = new java.util.ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    FoodItem item = new FoodItem();
                    item.setFoodId(rs.getInt("food_id"));
                    item.setCategoryId(rs.getInt("category_id"));
                    item.setFoodName(rs.getString("food_name"));
                    item.setDescription(rs.getString("description"));
                    item.setPrice(rs.getDouble("price"));
                    item.setPreparationTime(rs.getInt("preparation_time"));
                    item.setAvailable(rs.getBoolean("available"));
                    item.setSpicy(rs.getBoolean("is_spicy"));
                    item.setVegetarian(rs.getBoolean("is_vegetarian"));
                    item.setCalories(rs.getInt("calories"));
                    item.setImageUrl(rs.getString("image_url"));
                    // Note: active field not in old schema, defaults to true
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting available food items: " + e.getMessage());
        }
        return items;
    }

    /**
     * Get active food items only (active AND available).
     * Demonstrates: Method with multiple WHERE clause filtering
     */
    public java.util.List<FoodItem> getActiveFoodItems() {
        String sql = "SELECT fi.*, c.category_name FROM food_items fi "
                + "LEFT JOIN categories c ON fi.category_id = c.category_id "
                + "WHERE fi.available = 1 AND fi.active = 1 ORDER BY fi.food_name";
        java.util.List<FoodItem> items = new java.util.ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                FoodItem item = new FoodItem();
                item.setFoodId(rs.getInt("food_id"));
                item.setCategoryId(rs.getInt("category_id"));
                item.setFoodName(rs.getString("food_name"));
                item.setDescription(rs.getString("description"));
                item.setPrice(rs.getDouble("price"));
                item.setPreparationTime(rs.getInt("preparation_time"));
                item.setAvailable(rs.getBoolean("available"));
                item.setSpicy(rs.getBoolean("is_spicy"));
                item.setVegetarian(rs.getBoolean("is_vegetarian"));
                item.setCalories(rs.getInt("calories"));
                item.setImageUrl(rs.getString("image_url"));
                items.add(item);
            }
        } catch (SQLException e) {
            System.err.println("Error getting active food items: " + e.getMessage());
        }
        return items;
    }

    /**
     * Update food item availability.
     * Demonstrates: Method with UPDATE and PreparedStatement
     */
    public boolean updateAvailability(int id, boolean available) {
        String sql = "UPDATE food_items SET available = ? WHERE food_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setBoolean(1, available);
            pstmt.setInt(2, id);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating food item availability: " + e.getMessage());
            return false;
        }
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