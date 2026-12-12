package com.restaurant.dao;

import com.restaurant.model.OrderItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for OrderItem operations.
 * Demonstrates: DAO pattern, PreparedStatement for SQL injection safety.
 * All queries use PreparedStatement 100% - never concatenated SQL.
 */
public class OrderItemDAO {

    /**
     * Create a new order item in the database.
     * Inserts the order item with food name snapshot for historical pricing.
     *
     * @param conn Database connection
     * @param orderItem Order item to create
     * @return true if creation successful, false otherwise
     */
    public boolean createOrderItem(Connection conn, OrderItem orderItem) {
        String sql = "INSERT INTO order_items (order_id, food_id, food_name, quantity, unit_price, total_price, special_instructions) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderItem.getOrderId());
            pstmt.setInt(2, orderItem.getFoodItemId());
            pstmt.setString(3, orderItem.getFoodName());
            pstmt.setInt(4, orderItem.getQuantity());
            pstmt.setDouble(5, orderItem.getUnitPrice());
            pstmt.setDouble(6, orderItem.getTotalPrice());
            pstmt.setString(7, orderItem.getSpecialInstructions());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            loggerError("SQL error creating order item: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieve order items by order ID.
     * Returns all items for a specific order with their details.
     *
     * @param conn Database connection
     * @param orderId The order ID to retrieve items for
     * @return List of OrderItem objects, or empty list if none found
     */
    public List<OrderItem> getItemsByOrderId(Connection conn, int orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT order_item_id, order_id, food_id, food_name, quantity, unit_price, total_price, special_instructions "
                + "FROM order_items WHERE order_id = ? ORDER BY order_item_id";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setOrderItemId(rs.getInt("order_item_id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setFoodItemId(rs.getInt("food_id"));
                    item.setFoodName(rs.getString("food_name"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getDouble("unit_price"));
                    item.setTotalPrice(rs.getDouble("total_price"));
                    item.setSpecialInstructions(rs.getString("special_instructions"));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            loggerError("SQL error getting order items: " + e.getMessage());
        }

        return items;
    }

    /**
     * Update an existing order item's special instructions.
     *
     * @param conn Database connection
     * @param orderItem Order item with updated data
     * @return true if update successful, false otherwise
     */
    public boolean updateOrderItem(Connection conn, OrderItem orderItem) {
        String sql = "UPDATE order_items SET food_name = ?, quantity = ?, unit_price = ?, "
                + "total_price = ?, special_instructions = ? WHERE order_item_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, orderItem.getFoodName());
            pstmt.setInt(2, orderItem.getQuantity());
            pstmt.setDouble(3, orderItem.getUnitPrice());
            pstmt.setDouble(4, orderItem.getTotalPrice());
            pstmt.setString(5, orderItem.getSpecialInstructions());
            pstmt.setInt(6, orderItem.getOrderItemId());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            loggerError("SQL error updating order item: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete order items by order ID (cascaded delete when order is deleted).
     *
     * @param conn Database connection
     * @param orderId The order ID whose items should be deleted
     * @return true if deletion successful, false otherwise
     */
    public boolean deleteItemsByOrderId(Connection conn, int orderId) {
        String sql = "DELETE FROM order_items WHERE order_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected >= 0; // 0 rows means no items (may be fine if order doesn't exist)
        } catch (SQLException e) {
            loggerError("SQL error deleting order items: " + e.getMessage());
            return false;
        }
    }

    // Private helper methods for logging

    private void loggerError(String message) {
        java.util.logging.Logger.getLogger(OrderItemDAO.class.getName()).severe(message);
    }
}