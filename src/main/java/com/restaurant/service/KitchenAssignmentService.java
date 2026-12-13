package com.restaurant.service;

import com.restaurant.model.KitchenStaff;
import com.restaurant.model.KitchenSpecialization;
import com.restaurant.model.KitchenTask;
import com.restaurant.model.KitchenTaskStatus;
import com.restaurant.model.Order;
import com.restaurant.dao.KitchenStaffDAO;
import com.restaurant.dao.KitchenTaskDAO;
import com.restaurant.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Service for assigning kitchen tasks to staff members.
 * Assignment logic:
 * 1. Find available kitchen staff.
 * 2. Check current workload.
 * 3. Check specialization.
 * 4. Prefer matching specialization.
 * 5. Prefer lowest workload.
 * 6. Respect max concurrent tasks.
 * 7. Assign the order.
 * 8. Increment staff workload.
 * Do not assign a task if:
 * - staff is unavailable
 * - workload >= maximum
 * - staff does not meet required specialization when specialization is mandatory
 * If no suitable staff exists: Leave task QUEUED.
 * Do not silently assign to unavailable staff.
 */
public class KitchenAssignmentService {

    private final KitchenStaffDAO kitchenStaffDao;
    private final KitchenTaskDAO kitchenTaskDao;

    public KitchenAssignmentService() {
        this.kitchenStaffDao = new KitchenStaffDAO();
        this.kitchenTaskDao = new KitchenTaskDAO();
    }

    /**
     * Assign a kitchen task to the best available staff member.
     *
     * @param conn      Database connection (must have auto-commit disabled/transaction mode)
     * @param task      The kitchen task to assign
     * @param order     The order associated with the task
     * @return The assigned KitchenTask, or null if no suitable staff found
     * @throws SQLException if database error occurs
     */
    public KitchenTask assignTask(Connection conn, KitchenTask task, Order order) throws SQLException {
        // Step 1: Find available kitchen staff that can handle this order
        List<KitchenStaff> availableStaff = kitchenStaffDao.getAvailableStaff(conn);

        if (availableStaff.isEmpty()) {
            // No staff available - leave task QUEUED
            return null;
        }

        // Step 2: Determine required specialization from order items
        // For Phase 5, determine based on primary food category
        KitchenSpecialization requiredSpec = determineRequiredSpecialization(order);

        // Step 3: Find best match - prefer matching specialization, then lowest workload
        KitchenStaff bestStaff = null;
        int lowestWorkload = Integer.MAX_VALUE;

        for (KitchenStaff staff : availableStaff) {
            // Check if staff has required specialization (or is GENERAL)
            boolean specMatch = (staff.getSpecialization() == requiredSpec) ||
                    (staff.getSpecialization() == KitchenSpecialization.GENERAL);

            // Check workload
            if (staff.canAcceptMoreTasks()) {
                int currentWorkload = staff.getCurrentTaskCount();
                // Prefer staff with matching specialization and lower workload
                if (specMatch) {
                    if (currentWorkload < lowestWorkload) {
                        lowestWorkload = currentWorkload;
                        bestStaff = staff;
                    }
                } else if (bestStaff == null && currentWorkload <= lowestWorkload) {
                    // Fallback: assign to any available staff with low workload
                    lowestWorkload = currentWorkload;
                    bestStaff = staff;
                }
            }
        }

        if (bestStaff == null) {
            // No suitable staff found - leave task QUEUED
            return null;
        }

        // Step 4: Assign the task to the selected staff
        // Begin transaction: assign staff, increment task count, create/update kitchen task
        boolean assignmentSuccess = false;

        try {
            // Assign staff to task
            assignmentSuccess = kitchenTaskDao.assignStaff(conn, task.getTaskId(), bestStaff.getStaffId());

            if (assignmentSuccess) {
                // Increment staff task count (already done in assignStaff, but ensuring)
                kitchenStaffDao.incrementTaskCount(conn, bestStaff.getStaffId());

                // Update task status and details
                boolean statusUpdate = kitchenTaskDao.updateTaskStatus(conn, task.getTaskId(), KitchenTaskStatus.ASSIGNED);
                if (statusUpdate) {
                    // Update task timing
                    kitchenTaskDao.updateTaskTiming(conn, task.getTaskId(), 0);
                }
            }
        } catch (SQLException e) {
            // Rollback would be handled by caller if transaction management is in place
            throw e;
        }

        return bestStaff != null ? task : null;
    }

    /**
     * Determine required specialization from order items.
     * For Phase 5, one order may have one primary kitchen task.
     * Strategy: Look at the primary food item and map to specialization.
     *
     * @param order The order to determine specialization for
     * @return The required KitchenSpecialization
     */
    private KitchenSpecialization determineRequiredSpecialization(Order order) {
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            return KitchenSpecialization.GENERAL;
        }

        // Look at the first (primary) order item and determine its category
        // This is a simplified mapping - in a real app, we'd check the food item's category
        // For demo purposes, map based on common food types
        // We'll check the food items and determine based on their names/types

        // Get the food item IDs from order items
        // In a real implementation, we'd join with food_items to get category
        // For now, use a simple heuristic based on common item names

        // Since we may not have full food item info, default to GENERAL
        // but provide reasonable mappings for common items
        for (com.restaurant.model.OrderItem item : order.getOrderItems()) {
            String foodName = item.getFoodName() != null ? item.getFoodName().toUpperCase() : "";

            // Map common items to specializations
            if (foodName.contains("BURGER") || foodName.contains("GRILL")) {
                return KitchenSpecialization.GRILL;
            } else if (foodName.contains("FRENCH FRIES") || foodName.contains("FRY")) {
                return KitchenSpecialization.FRY;
            } else if (foodName.contains("COFFEE") || foodName.contains("BEVERAGE")) {
                return KitchenSpecialization.BEVERAGE;
            } else if (foodName.contains("ICE CREAM") || foodName.contains("DESS")) {
                return KitchenSpecialization.DESSERT;
            }
            // If we find a match, return immediately
            if (!foodName.isEmpty()) {
                break;
            }
        }

        // Default to GENERAL if no specific match found
        return KitchenSpecialization.GENERAL;
    }

    /**
     * Get available staff for a given specialization.
     *
     * @param conn Database connection
     * @param spec Required specialization
     * @return List of available staff with that specialization
     * @throws SQLException if database error occurs
     */
    public List<KitchenStaff> getStaffBySpecialization(Connection conn, KitchenSpecialization spec) throws SQLException {
        List<KitchenStaff> list = new ArrayList<>();
        String sql = "SELECT ks.*, u.name, u.email FROM kitchen_staff ks JOIN users u ON ks.user_id = u.user_id " +
                "WHERE ks.specialization = ? AND ks.is_active = 1 AND ks.is_available = 1 AND ks.current_task_count < ks.max_concurrent_tasks " +
                "ORDER BY ks.current_task_count ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, spec.name());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(kitchenStaffDao.mapResultSetToKitchenStaff(rs));
                }
            }
        }
        return list;
    }

    /**
     * Get all available kitchen staff (regardless of specialization).
     *
     * @param conn Database connection
     * @return List of available kitchen staff
     * @throws SQLException if database error occurs
     */
    public List<KitchenStaff> getAvailableStaff(Connection conn) throws SQLException {
        List<KitchenStaff> list = new ArrayList<>();
        String sql = "SELECT ks.*, u.name, u.email FROM kitchen_staff ks JOIN users u ON ks.user_id = u.user_id " +
                "WHERE ks.is_active = 1 AND ks.is_available = 1 AND ks.current_task_count < ks.max_concurrent_tasks " +
                "ORDER BY ks.current_task_count ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(kitchenStaffDao.mapResultSetToKitchenStaff(rs));
                }
            }
        }
        return list;
    }
}