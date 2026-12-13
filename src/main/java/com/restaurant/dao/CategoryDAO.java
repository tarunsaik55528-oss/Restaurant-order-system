package com.restaurant.dao;

import com.restaurant.model.Category;
import com.restaurant.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Category operations.
 * Demonstrates: DAO pattern, PreparedStatement, methods with database operations.
 */
public class CategoryDAO {

    private Connection connection;

    public CategoryDAO() {
        this.connection = DatabaseConnection.getConnection();
    }

    /**
     * Add a new category.
     * Demonstrates: Method with INSERT and PreparedStatement
     * Category name must be unique.
     */
    public boolean addCategory(Category category) {
        String sql = "INSERT INTO categories (name, description, image_url, active, display_order) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, category.getName());
            pstmt.setString(2, category.getDescription());
            pstmt.setString(3, category.getImageUrl());
            pstmt.setBoolean(4, category.isActive());
            // display_order could be set from a sequence or default

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            // Check for duplicate entry
            if (e.getErrorCode() == 1062) {
                System.err.println("Duplicate category name: " + category.getName());
            } else {
                System.err.println("Error adding category: " + e.getMessage());
            }
            return false;
        }
    }

    /**
     * Get category by ID.
     * Demonstrates: Method with SELECT by primary key
     */
    public Category getCategoryById(int id) {
        String sql = "SELECT * FROM categories WHERE category_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Category category = new Category();
                    category.setCategoryId(rs.getInt("category_id"));
                    category.setName(rs.getString("name"));
                    category.setDescription(rs.getString("description"));
                    category.setImageUrl(rs.getString("image_url"));
                    category.setActive(rs.getBoolean("active"));
                    // display_order not directly mapped in our model but could be
                    return category;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting category by ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Get category by name.
     * Demonstrates: Method with SELECT by name
     */
    public Category getCategoryByName(String name) {
        String sql = "SELECT * FROM categories WHERE name = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Category category = new Category();
                    category.setCategoryId(rs.getInt("category_id"));
                    category.setName(rs.getString("name"));
                    category.setDescription(rs.getString("description"));
                    category.setImageUrl(rs.getString("image_url"));
                    category.setActive(rs.getBoolean("active"));
                    return category;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting category by name: " + e.getMessage());
        }
        return null;
    }

    /**
     * Get all categories.
     * Demonstrates: Method with SELECT and ResultSet processing
     */
    public java.util.List<Category> getAllCategories() {
        String sql = "SELECT * FROM categories ORDER BY display_order ASC, name ASC";
        java.util.List<Category> categories = new ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Category category = new Category();
                category.setCategoryId(rs.getInt("category_id"));
                category.setName(rs.getString("name"));
                category.setDescription(rs.getString("description"));
                category.setImageUrl(rs.getString("image_url"));
                category.setActive(rs.getBoolean("active"));
                categories.add(category);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all categories: " + e.getMessage());
        }
        return categories;
    }

    /**
     * Get active categories only.
     * Demonstrates: Method with WHERE clause filtering
     */
    public java.util.List<Category> getActiveCategories() {
        String sql = "SELECT * FROM categories WHERE active = 1 ORDER BY display_order ASC, name ASC";
        java.util.List<Category> categories = new ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Category category = new Category();
                category.setCategoryId(rs.getInt("category_id"));
                category.setName(rs.getString("name"));
                category.setDescription(rs.getString("description"));
                category.setImageUrl(rs.getString("image_url"));
                category.setActive(rs.getBoolean("active"));
                categories.add(category);
            }
        } catch (SQLException e) {
            System.err.println("Error getting active categories: " + e.getMessage());
        }
        return categories;
    }

    /**
     * Update a category.
     * Demonstrates: Method with UPDATE and PreparedStatement
     */
    public boolean updateCategory(Category category) {
        String sql = "UPDATE categories SET name = ?, description = ?, image_url = ?, "
                + "active = ? WHERE category_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, category.getName());
            pstmt.setString(2, category.getDescription());
            pstmt.setString(3, category.getImageUrl());
            pstmt.setBoolean(4, category.isActive());
            pstmt.setInt(5, category.getCategoryId());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.err.println("Duplicate category name: " + category.getName());
            } else {
                System.err.println("Error updating category: " + e.getMessage());
            }
            return false;
        }
    }

    /**
     * Delete a category (soft delete by deactivation).
     * Demonstrates: Method with UPDATE for soft delete
     * Prefer deactivation over destructive deletion when category is referenced.
     */
    public boolean softDeleteCategory(int id) {
        return updateCategory(new Category() {{
            setCategoryId(id);
            setActive(false);
        }});
    }

    /**
     * Check if category exists.
     */
    public boolean categoryExists(String name) {
        String sql = "SELECT COUNT(*) FROM categories WHERE name = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking category existence: " + e.getMessage());
        }
        return false;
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