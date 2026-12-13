package com.restaurant.dao;

import com.restaurant.model.Payment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Data Access Object for Payment operations.
 * Demonstrates: DAO pattern, PreparedStatement for SQL injection safety.
 * All queries use PreparedStatement 100% - never concatenated SQL.
 */
public class PaymentDAO {

    /**
     * Create a new payment record in the database.
     * Inserts payment with transaction reference generation.
     *
     * @param conn Database connection
     * @param payment Payment to create
     * @return true if creation successful, false otherwise
     */
    public boolean createPayment(Connection conn, Payment payment) {
        String sql = "INSERT INTO payments (order_id, amount, payment_method, payment_status, transaction_reference, paid_at, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, payment.getOrderId());
            pstmt.setDouble(2, payment.getAmount());
            pstmt.setString(3, payment.getPaymentMethod());
            pstmt.setString(4, payment.getPaymentStatus());
            pstmt.setString(5, payment.getTransactionId());
            pstmt.setObject(6, payment.getPaidAt());
            pstmt.setObject(7, payment.getCreatedAt());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            loggerError("SQL error creating payment: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieve payment by order ID.
     * Returns the payment record associated with a specific order.
     *
     * @param conn Database connection
     * @param orderId The order ID to retrieve payment for
     * @return Payment object, or null if not found
     */
    public Payment getPaymentByOrderId(Connection conn, int orderId) {
        String sql = "SELECT payment_id, order_id, amount, payment_method, payment_status, "
                + "transaction_reference, paid_at, created_at "
                + "FROM payments WHERE order_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Payment payment = new Payment();
                    payment.setPaymentId(rs.getInt("payment_id"));
                    payment.setOrderId(rs.getInt("order_id"));
                    payment.setAmount(rs.getDouble("amount"));
                    payment.setPaymentMethod(rs.getString("payment_method"));
                    payment.setPaymentStatus(rs.getString("payment_status"));
                    payment.setTransactionId(rs.getString("transaction_reference"));
                    payment.setPaidAt(rs.getObject("paid_at", LocalDateTime.class));
                    payment.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
                    return payment;
                }
            }
        } catch (SQLException e) {
            loggerError("SQL error getting payment by order ID: " + e.getMessage());
        }

        return null;
    }

    /**
     * Update payment status (e.g., PENDING -> SUCCESS, or FAILED -> REFUNDED).
     *
     * @param conn Database connection
     * @param payment Payment with updated status
     * @return true if update successful, false otherwise
     */
    public boolean updatePaymentStatus(Connection conn, Payment payment) {
        String sql = "UPDATE payments SET payment_status = ?, transaction_reference = ?, paid_at = ? "
                + "WHERE order_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, payment.getPaymentStatus());
            pstmt.setString(2, payment.getTransactionId());
            pstmt.setObject(3, payment.getPaidAt());
            pstmt.setInt(4, payment.getOrderId());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            loggerError("SQL error updating payment status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete payment by order ID.
     *
     * @param conn Database connection
     * @param orderId The order ID whose payment should be deleted
     * @return true if deletion successful, false otherwise
     */
    public boolean deletePaymentByOrderId(Connection conn, int orderId) {
        String sql = "DELETE FROM payments WHERE order_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected >= 0;
        } catch (SQLException e) {
            loggerError("SQL error deleting payment: " + e.getMessage());
            return false;
        }
    }

    // Private helper methods for logging

    private void loggerError(String message) {
        java.util.logging.Logger.getLogger(PaymentDAO.class.getName()).severe(message);
    }
}