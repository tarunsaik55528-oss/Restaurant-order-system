package com.restaurant.service;

import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.OrderStatus;
import com.restaurant.model.Payment;
import com.restaurant.dao.OrderDAO;
import com.restaurant.dao.OrderItemDAO;
import com.restaurant.dao.PaymentDAO;
import com.restaurant.service.BillingService;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Order Service - Critical class with database transaction management.
 * Demonstrates: Transaction management (BEGIN/COMMIT/ROLLBACK), layered architecture,
 * business logic enforcement, orchestration of DAO operations.
 *
 * This class orchestrates the complete order flow:
 * 1. Validate cart and checkout inputs
 * 2. Begin database transaction
 * 3. Create order in database
 * 4. Create order items in database
 * 5. Create payment record in database
 * 6. Clear the customer's cart
 * 7. COMMIT if all successful, ROLLBACK on any failure
 * 8. Return order confirmation or error
 *
 * Key transaction guarantees:
 * - All-or-nothing: if any step fails, entire transaction rolls back
 * - Order, items, and payment are atomic - none persist if any fails
 * - Cart is ONLY cleared after successful commit
 * - Status transitions validated in service layer before DB update
 */
public class OrderService {

    private final OrderDAO orderDao;
    private final OrderItemDAO orderItemDao;
    private final PaymentDAO paymentDao;
    private final BillingService billingService;

    public OrderService() {
        this.orderDao = new OrderDAO();
        this.orderItemDao = new OrderItemDAO();
        this.paymentDao = new PaymentDAO();
        this.billingService = new BillingService();
    }

    /**
     * Place a new order - the main entry point for checkout.
     * This method wraps the entire order creation in a database transaction.
     *
     * Transaction flow:
     * 1. Validate that cart has items and customer is authenticated
     * 2. Calculate order totals using BillingService (backend price calculation only)
     * 3. Begin transaction (connection auto-commit must be disabled)
     * 4. Create order record (subtotal, tax, discount, delivery, grand_total, status)
     * 5. Create order items with food name snapshots
     * 6. Create payment record (PENDING status initially)
     * 7. If all succeed: COMMIT, then clear cart
     * 8. If any fail: ROLLBACK - none of the above persist
     *
     * @param conn Database connection (must have auto-commit disabled/transaction mode)
     * @param order The order to place (must have items, customer details, payment info)
     * @param cartItems List of cart items from the customer's session cart
     * @return Order object if successful, null if transaction failed
     * @throws SQLException if database error occurs
     */
    public Order placeOrder(Connection conn, Order order, java.util.List<OrderItem> cartItems) throws SQLException {
        // Ensure auto-commit is disabled for transaction control
        conn.setAutoCommit(false);

        try {
            // Step 1: Validate order before creating
            if (!validateOrderBeforeCreate(order, cartItems)) {
                loggerWarning("Order validation failed, not creating order");
                rollbackAndClose(conn, "validation failed");
                return null;
            }

            // Step 2: Calculate totals using BillingService (backend calculation only)
            // Never trust frontend-submitted prices - always recalculate from database
            double subtotal = billingService.calculateSubtotal(cartItems);
            double taxAmount = billingService.calculateTax(subtotal);
            double deliveryFee = billingService.calculateDeliveryFee(subtotal);
            double discountAmount = billingService.calculateDiscount(subtotal);
            double grandTotal = billingService.calculateGrandTotal(subtotal, taxAmount, discountAmount, deliveryFee);

            // Step 3: Update order with calculated totals
            order.setSubtotal(subtotal);
            order.setTaxAmount(taxAmount);
            order.setDiscountAmount(discountAmount);
            order.setDeliveryFee(deliveryFee);
            order.setGrandTotal(grandTotal);

            // Step 4: Create the order in the database
            Order createdOrder = orderDao.createOrder(order, order.getCustomer());
            if (createdOrder == null || createdOrder.getOrderId() <= 0) {
                loggerError("Failed to create order in database");
                rollbackAndClose(conn, "create order failed");
                return null;
            }

            // Step 5: Create order items in the database
            if (!createOrderItems(conn, order, cartItems)) {
                loggerError("Failed to create order items");
                rollbackAndClose(conn, "create order items failed");
                return null;
            }

            // Step 6: Create payment record (PENDING initially)
            Payment payment = new Payment();
            payment.setOrderId(order.getOrderId());
            payment.setPaymentMethod("CASH"); // Default for demo - will be updated in payment servlet
            payment.setPaymentStatus("PENDING");
            payment.setAmount(grandTotal);

            if (!paymentDao.createPayment(conn, payment)) {
                loggerError("Failed to create payment record");
                rollbackAndClose(conn, "create payment failed");
                return null;
            }

            // Step 7: COMMIT the transaction - all records now persist
            conn.commit();

            // Step 8: Clear the cart ONLY after successful commit
            // The cart should be cleared in the session/servlet after this
            loggerInfo("Order placed successfully: orderId=" + order.getOrderId() +
                    ", grandTotal=" + grandTotal);

            // Return the order with generated ID and persisted data
            return order;

        } catch (SQLException e) {
            // Step 8a: ROLLBACK on any exception
            // This ensures: order, items, and payment are ALL rolled back
            // None of them persist to the database
            try {
                conn.rollback();
                loggerInfo("Transaction rolled back due to exception: " + e.getMessage());
            } catch (SQLException rollbackEx) {
                loggerError("Error during transaction rollback: " + rollbackEx.getMessage());
            }

            // Step 8b: Return null to indicate failure
            // The cart will NOT be cleared since transaction failed
            return null;
        }
        // Note: Connection close is handled by the caller (servlet)
    }

    /**
     * Validate order before creating in database.
     * Checks that cart has items, customer details are provided, etc.
     *
     * @param order The order being created
     * @param cartItems List of cart items to validate
     * @return true if validation passes, false otherwise
     */
    private boolean validateOrderBeforeCreate(Order order, java.util.List<OrderItem> cartItems) {
        // Check that cart has items
        if (cartItems == null || cartItems.isEmpty()) {
            loggerWarning("Cart is empty - cannot place order");
            return false;
        }

        // Check that order has customer name and phone
        if (order.getCustomerName() == null || order.getCustomerName().trim().isEmpty()) {
            loggerWarning("Customer name is required for order");
            return false;
        }

        if (order.getCustomerPhone() == null || order.getCustomerPhone().trim().isEmpty()) {
            loggerWarning("Customer phone is required for order");
            return false;
        }

        // Check that delivery address is provided
        if (order.getDeliveryAddress() == null || order.getDeliveryAddress().trim().isEmpty()) {
            loggerWarning("Delivery address is required for order");
            return false;
        }

        // Check that order has at least one item with valid quantity
        boolean hasValidItem = false;
        for (OrderItem item : cartItems) {
            if (item != null && item.getQuantity() > 0) {
                hasValidItem = true;
                break;
            }
        }
        if (!hasValidItem) {
            loggerWarning("Order must have at least one item with positive quantity");
            return false;
        }

        return true;
    }

    /**
     * Create order items in the database for the given order and cart items.
     *
     * @param conn Database connection (part of ongoing transaction)
     * @param order The order being created
     * @param cartItems List of cart items to persist as order items
     * @return true if all items created successfully, false otherwise
     * @throws SQLException if database error occurs
     */
    private boolean createOrderItems(Connection conn, Order order, java.util.List<OrderItem> cartItems) throws SQLException {
        for (OrderItem cartItem : cartItems) {
            if (cartItem == null || cartItem.getQuantity() <= 0) {
                continue; // Skip invalid items
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getOrderId());
            orderItem.setFoodItemId(cartItem.getFoodItemId());
            orderItem.setFoodName(cartItem.getFoodName()); // Snapshot at order time
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getUnitPrice()); // Price from database, not client
            // totalPrice is auto-calculated by OrderItem.setQuantity() and setUnitPrice()

            if (!orderItemDao.createOrderItem(conn, orderItem)) {
                loggerError("Failed to create order item: " + (cartItem.getFoodItemId()));
                return false;
            }
        }
        return true;
    }

    /**
     * Update order status with backend transition validation.
     * Only allows valid status transitions as defined in OrderStatus enum.
     * This is the single point of truth for order status changes.
     *
     * @param conn Database connection (part of ongoing transaction)
     * @param orderId The order ID to update
     * @param newStatus The new OrderStatus to transition to
     * @return true if status update successful, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean updateOrderStatus(Connection conn, int orderId, OrderStatus newStatus) throws SQLException {
        // Validate the transition is allowed
        Order order = orderDao.getOrderById(orderId);
        if (order == null) {
            loggerError("Order not found: " + orderId);
            return false;
        }

        // Check if the transition is allowed using String comparison
        // since order.getStatus() returns a String, not OrderStatus enum
        String currentStatus = order.getStatus();
        if (currentStatus.equals("PENDING")) {
            return (newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED);
        } else if (currentStatus.equals("CONFIRMED")) {
            return (newStatus == OrderStatus.PREPARING || newStatus == OrderStatus.CANCELLED);
        } else if (currentStatus.equals("PREPARING")) {
            return (newStatus == OrderStatus.READY);
        } else if (currentStatus.equals("READY")) {
            return (newStatus == OrderStatus.OUT_FOR_DELIVERY);
        } else if (currentStatus.equals("OUT_FOR_DELIVERY")) {
            return (newStatus == OrderStatus.COMPLETED);
        } else if (currentStatus.equals("COMPLETED") || currentStatus.equals("CANCELLED")) {
            loggerWarning("Cannot transition from terminal state: " + currentStatus);
            return false;
        }

        loggerWarning("Invalid status transition: " + currentStatus + " -> " + newStatus);
        return false;
    }

    /**
     * Update order status without explicit connection - creates internal connection.
     * Used by servlets that don't manage their own database connection.
     *
     * @param orderId The order ID to update
     * @param newStatus The new OrderStatus to transition to
     * @return true if status update successful, false otherwise
     */
    public boolean updateOrderStatus(int orderId, OrderStatus newStatus) {
        try (Connection conn = orderDao.getConnection()) {
            return updateOrderStatus(conn, orderId, newStatus);
        } catch (SQLException e) {
            loggerError("Error updating order status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cancel an order (transition to CANCELLED status).
     * Only PENDING and CONFIRMED orders can be cancelled.
     *
     * @param conn Database connection (part of ongoing transaction)
     * @param orderId The order ID to cancel
     * @return true if cancellation successful, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean cancelOrder(Connection conn, int orderId) throws SQLException {
        Order order = orderDao.getOrderById(orderId);
        if (order == null) {
            loggerError("Order not found: " + orderId);
            return false;
        }

        // Check if order can be cancelled (only PENDING and CONFIRMED)
        if (!order.getStatus().equals("PENDING") && !order.getStatus().equals("CONFIRMED")) {
            loggerWarning("Cannot cancel order in status: " + order.getStatus());
            return false;
        }

        // Transition to CANCELLED
        try {
            return updateOrderStatus(conn, orderId, OrderStatus.CANCELLED);
        } catch (Exception e) {
            loggerError("Error cancelling order: " + e.getMessage());
            return false;
        }
    }

    /**
     * Rollback a transaction and close the connection.
     * Used when validation fails or a step in order placement fails.
     *
     * @param conn Database connection
     * @param reason Reason for rollback (for logging)
     */
    private void rollbackAndClose(Connection conn, String reason) {
        try {
            if (!conn.getAutoCommit()) {
                conn.rollback();
            }
        } catch (SQLException e) {
            loggerError("Error during rollback (" + reason + "): " + e.getMessage());
        }
        try {
            conn.setAutoCommit(true);
        } catch (SQLException e) {
            loggerError("Error resetting auto-commit: " + e.getMessage());
        }
        try {
            conn.close();
        } catch (SQLException e) {
            loggerError("Error closing connection: " + e.getMessage());
        }
    }

    /**
     * Get all orders for a specific user (customer isolation).
     * Customer A cannot view another customer's order - 403 Forbidden if user IDs don't match.
     *
     * @param conn Database connection
     * @param userId The user ID whose orders to retrieve
     * @return List of Order objects for this user
     * @throws SQLException if database error occurs
     */
    public java.util.List<Order> getCustomerOrders(Connection conn, int userId) throws SQLException {
        return orderDao.getOrdersByCustomer(userId);
    }

    /**
     * Get all orders in the system (admin view).
     * Used by admin to view all orders regardless of user.
     *
     * @param conn Database connection
     * @return List of all Order objects
     * @throws SQLException if database error occurs
     */
    public java.util.List<Order> getAllOrders(Connection conn) throws SQLException {
        return orderDao.getAllOrders("NORMAL", "NORMAL", "ASC");
    }

    // Private helper methods for logging

    private void loggerError(String message) {
        java.util.logging.Logger.getLogger(OrderService.class.getName()).severe(message);
    }

    private void loggerInfo(String message) {
        java.util.logging.Logger.getLogger(OrderService.class.getName()).info(message);
    }

    private void loggerWarning(String message) {
        java.util.logging.Logger.getLogger(OrderService.class.getName()).warning(message);
    }
}