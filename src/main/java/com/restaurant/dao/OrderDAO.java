package com.restaurant.dao;

import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.OrderStatus;
import com.restaurant.model.Customer;
import com.restaurant.model.FoodItem;
import com.restaurant.util.DatabaseConnection;
import com.restaurant.util.ValidationUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Order operations.
 * Demonstrates: DAO pattern, PreparedStatement, transactions, methods with
 * database operations and business logic.
 */
public class OrderDAO {

    private Connection connection;

    public OrderDAO() {
        this.connection = DatabaseConnection.getConnection();
    }

    /**
     * Create a new order.
     * Demonstrates: Method with INSERT, PreparedStatement, and business logic
     */
    public Order createOrder(Order order, Customer customer) {
        String orderSql = "INSERT INTO orders (user_id, total_amount, status, priority, estimated_time) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement orderStmt = connection.prepareStatement(orderSql,
                PreparedStatement.RETURN_GENERATED_KEYS)) {

            orderStmt.setInt(1, customer.getUserId());
            orderStmt.setDouble(2, order.getTotalAmount());
            orderStmt.setString(3, order.getStatus());
            orderStmt.setString(4, order.getPriority());
            orderStmt.setInt(5, order.getEstimatedTime());

            int rowsAffected = orderStmt.executeUpdate();

            if (rowsAffected > 0) {
                // Get the generated order ID
                try (ResultSet generatedKeys = orderStmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int generatedOrderId = generatedKeys.getInt(1);
                        order.setOrderId(generatedOrderId);

                        // Update the order's userId and orderTime
                        String updateSql = "UPDATE orders SET user_id = ?, order_time = NOW() WHERE order_id = ?";
                        try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                            updateStmt.setInt(1, customer.getUserId());
                            updateStmt.setInt(2, generatedOrderId);
                            updateStmt.executeUpdate();
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating order: " + e.getMessage());
            try {
                connection.rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back: " + ex.getMessage());
            }
            return null;
        }
        return order;
    }

    /**
     * Add order items.
     * Demonstrates: Method with INSERT and batch processing
     */
    public boolean addOrderItems(Order order, java.util.List<OrderItem> orderItems) {
        String itemSql = "INSERT INTO order_items (order_id, food_id, quantity, unit_price, total_price, special_instructions) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(itemSql)) {
            for (OrderItem item : orderItems) {
                pstmt.setInt(1, order.getOrderId());
                pstmt.setInt(2, item.getFoodItemId());
                pstmt.setInt(3, item.getQuantity());
                pstmt.setDouble(4, item.getUnitPrice());
                pstmt.setDouble(5, item.getSubtotal());
                pstmt.setString(6, item.getSpecialInstructions());

                pstmt.addBatch();
            }

            int[] rowsAffected = pstmt.executeBatch();
            return rowsAffected.length > 0;
        } catch (SQLException e) {
            System.err.println("Error adding order items: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get order by ID.
     * Demonstrates: Method with SELECT by primary key
     */
    public Order getOrderById(int orderId) {
        String sql = "SELECT o.*, u.name as customer_name, u.email as customer_email "
                + "FROM orders o "
                + "LEFT JOIN users u ON o.user_id = u.user_id "
                + "WHERE o.order_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Order order = new Order();
                    order.setOrderId(rs.getInt("order_id"));
                    order.setUserId(rs.getInt("user_id"));
                    order.setTotalAmount(rs.getDouble("total_amount"));
                    order.setStatus(rs.getString("status"));
                    order.setPriority(rs.getString("priority"));
                    order.setEstimatedTime(rs.getInt("estimated_time"));

                    // Set customer
                    Customer customer = new Customer();
                    customer.setUserId(rs.getInt("user_id"));
                    customer.setName(rs.getString("customer_name"));
                    customer.setEmail(rs.getString("customer_email"));
                    order.setCustomer(customer);

                    // Load order items
                    loadOrderItems(order.getOrderId(), order);

                    return order;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting order by ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Load order items for an order.
     * Demonstrates: Method with SELECT and JOIN
     */
    private void loadOrderItems(int orderId, Order order) {
        String sql = "SELECT oi.*, fi.food_name, fi.price as food_price "
                + "FROM order_items oi "
                + "LEFT JOIN food_items fi ON oi.food_id = fi.food_id "
                + "WHERE oi.order_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);

            try (ResultSet rs = pstmt.executeQuery()) {
                java.util.List<OrderItem> items = new java.util.ArrayList<>();
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setOrderId(order.getOrderId());

                    FoodItem foodItem = new FoodItem();
                    foodItem.setFoodId(rs.getInt("food_id"));
                    foodItem.setFoodName(rs.getString("food_name"));
                    foodItem.setPrice(rs.getDouble("food_price"));
                    item.setFoodItemId(foodItem.getFoodId());

                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getDouble("unit_price"));
                    item.setSpecialInstructions(rs.getString("special_instructions"));

                    // totalPrice is calculated from unitPrice * quantity via OrderItem.calculateTotalPrice()
                    // We store the DB total_price but the model will recalculate on access
                    items.add(item);
                }
                order.setOrderItems(items);
            }
        } catch (SQLException e) {
            System.err.println("Error loading order items: " + e.getMessage());
        }
    }

    /**
     * Update order status.
     * Demonstrates: Method with UPDATE and status transition validation
     */
    public boolean updateOrderStatus(int orderId, String newStatus) {
        // First validate the status
        if (!ValidationUtil.isValidOrderStatus(newStatus)) {
            System.err.println("Invalid order status: " + newStatus);
            return false;
        }

        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, newStatus);
            pstmt.setInt(2, orderId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating order status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update order status with explicit connection.
     * Used by service classes that manage their own connections.
     *
     * @param conn Database connection (must have auto-commit disabled/transaction mode)
     * @param orderId The order ID to update
     * @param newStatus The new order status (OrderStatus enum)
     * @return true if update successful
     * @throws SQLException if database error occurs
     */
    public boolean updateOrderStatus(Connection conn, int orderId, OrderStatus newStatus) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus.name());
            pstmt.setInt(2, orderId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Get all orders for a customer.
     * Demonstrates: Method with SELECT and WHERE clause
     */
    public java.util.List<Order> getOrdersByCustomer(int userId) {
        String sql = "SELECT o.*, u.name as customer_name "
                + "FROM orders o "
                + "LEFT JOIN users u ON o.user_id = u.user_id "
                + "WHERE o.user_id = ? ORDER BY o.order_time DESC";

        java.util.List<Order> orders = new java.util.ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order();
                    order.setOrderId(rs.getInt("order_id"));
                    order.setUserId(rs.getInt("user_id"));
                    order.setTotalAmount(rs.getDouble("total_amount"));
                    order.setStatus(rs.getString("status"));
                    order.setPriority(rs.getString("priority"));
                    order.setEstimatedTime(rs.getInt("estimated_time"));

                    // Set customer info
                    Customer customer = new Customer();
                    customer.setUserId(rs.getInt("user_id"));
                    customer.setName(rs.getString("customer_name"));
                    order.setCustomer(customer);

                    // Load order items
                    loadOrderItems(order.getOrderId(), order);

                    orders.add(order);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting orders by customer: " + e.getMessage());
        }
        return orders;
    }

    /**
     * Get all orders with filtering.
     * Demonstrates: Method with multiple WHERE conditions
     */
    public java.util.List<Order> getAllOrders(String status, String priority, String sortBy) {
        String sql = "SELECT o.*, u.name as customer_name "
                + "FROM orders o "
                + "LEFT JOIN users u ON o.user_id = u.user_id ";

        // Add WHERE conditions if specified
        if (status != null && !status.isEmpty()) {
            sql += "WHERE o.status = ? ";
        }
        if (priority != null && !priority.isEmpty()) {
            sql += (status != null && !status.isEmpty() ? "AND " : "WHERE ") + "o.priority = ? ";
        }
        sql += "ORDER BY o.order_time " + (sortBy != null && sortBy.equalsIgnoreCase("DESC") ? "DESC" : "ASC");

        java.util.List<Order> orders = new java.util.ArrayList<>();

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            int paramIndex = 1;

            if (status != null && !status.isEmpty()) {
                pstmt.setString(paramIndex, status);
                paramIndex++;
            }
            if (priority != null && !priority.isEmpty()) {
                pstmt.setString(paramIndex, priority);
                paramIndex++;
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order();
                    order.setOrderId(rs.getInt("order_id"));
                    order.setUserId(rs.getInt("user_id"));
                    order.setTotalAmount(rs.getDouble("total_amount"));
                    order.setStatus(rs.getString("status"));
                    order.setPriority(rs.getString("priority"));
                    order.setEstimatedTime(rs.getInt("estimated_time"));

                    Customer customer = new Customer();
                    customer.setUserId(rs.getInt("user_id"));
                    customer.setName(rs.getString("customer_name"));
                    order.setCustomer(customer);

                    orders.add(order);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting all orders: " + e.getMessage());
        }
        return orders;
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

    /**
     * Get the database connection.
     * Used by service classes that need direct connection access.
     *
     * @return the current database connection
     */
    public Connection getConnection() {
        return connection;
    }
}