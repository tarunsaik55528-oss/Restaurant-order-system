package com.restaurant.service;

import com.restaurant.model.KitchenTask;
import com.restaurant.model.KitchenTaskStatus;
import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;
import com.restaurant.dao.KitchenTaskDAO;
import com.restaurant.dao.OrderDAO;
import com.restaurant.dao.KitchenStaffDAO;
import com.restaurant.service.OrderPriorityService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

/**
 * Service for kitchen task lifecycle management.
 * Methods: createKitchenTask, assignTask, startTask, completeTask, cancelTask,
 * getKitchenQueue, getTasksForStaff, calculateEstimatedPreparationTime, validateTaskTransition
 * Allowed task flow: QUEUED -> ASSIGNED -> PREPARING -> COMPLETED
 * Cancellation: QUEUED -> CANCELLED, ASSIGNED -> CANCELLED
 * Backend must enforce all transitions.
 */
public class KitchenTaskService {

    private final KitchenTaskDAO kitchenTaskDao;
    private final OrderDAO orderDao;
    private final KitchenStaffDAO kitchenStaffDao;

    public KitchenTaskService() {
        this.kitchenTaskDao = new KitchenTaskDAO();
        this.orderDao = new OrderDAO();
        this.kitchenStaffDao = new KitchenStaffDAO();
    }

    /**
     * Create a new kitchen task for an order.
     *
     * @param conn Database connection
     * @param order The order to create task for
     * @return The created KitchenTask
     * @throws SQLException if database error occurs
     */
    public KitchenTask createKitchenTask(Connection conn, Order order) throws SQLException {
        // Calculate priority score
        OrderPriorityService priorityService = new OrderPriorityService();
        int priorityScore = priorityService.calculatePriority(order);

        KitchenTask task = new KitchenTask();
        task.setOrderId(order.getOrderId());
        task.setPriorityScore(priorityScore);
        task.setTaskStatus(KitchenTaskStatus.QUEUED);
        task.setEstimatedMinutes(30); // Default estimated time

        boolean created = kitchenTaskDao.createTask(conn, task);
        if (created) {
            return task;
        }
        return null;
    }

    /**
     * Assign a task to a kitchen staff member.
     *
     * @param conn      Database connection
     * @param taskId    The task ID to assign
     * @param staffId   The staff member ID
     * @return true if assignment successful
     * @throws SQLException if database error occurs
     */
    public boolean assignTask(Connection conn, int taskId, int staffId) throws SQLException {
        // First update task status to ASSIGNED and set staff
        boolean statusUpdated = kitchenTaskDao.updateTaskStatus(conn, taskId, KitchenTaskStatus.ASSIGNED);
        if (!statusUpdated) {
            return false;
        }

        // Increment staff task count
        boolean incrementSuccess = kitchenStaffDao.incrementTaskCount(conn, staffId);
        if (!incrementSuccess) {
            // Rollback task status if staff count increment fails
            kitchenTaskDao.updateTaskStatus(conn, taskId, KitchenTaskStatus.QUEUED);
            return false;
        }

        // Update task timing
        kitchenTaskDao.updateTaskTiming(conn, taskId, 0);

        return true;
    }

    /**
     * Assign a task to a kitchen staff member without explicit connection.
     * Creates internal connection for servlets that don't manage their own.
     *
     * @param taskId The task ID to assign
     * @param staffId The staff member ID
     * @return true if assignment successful
     */
    public boolean assignTask(int taskId, int staffId) {
        try (Connection conn = kitchenTaskDao.getConnection()) {
            return assignTask(conn, taskId, staffId);
        } catch (SQLException e) {
            loggerError("Error assigning task: " + e.getMessage());
            return false;
        }
    }

    /**
     * Start task preparation.
     *
     * @param conn      Database connection
     * @param taskId    The task ID to start
     * @return true if start successful
     * @throws SQLException if database error occurs
     */
    public boolean startTask(Connection conn, int taskId) throws SQLException {
        // Transition from ASSIGNED to PREPARING
        boolean statusUpdated = kitchenTaskDao.updateTaskStatus(conn, taskId, KitchenTaskStatus.PREPARING);
        if (statusUpdated) {
            // Update timing - set started_at
            kitchenTaskDao.updateTaskTiming(conn, taskId, 0); // actual_minutes starts at 0 when started
        }
        return statusUpdated;
    }

    /**
     * Start task preparation without explicit connection.
     *
     * @param taskId The task ID to start
     * @return true if start successful
     */
    public boolean startTask(int taskId) {
        try (Connection conn = kitchenTaskDao.getConnection()) {
            return startTask(conn, taskId);
        } catch (SQLException e) {
            loggerError("Error starting task: " + e.getMessage());
            return false;
        }
    }

    /**
     * Complete task preparation.
     *
     * @param conn      Database connection
     * @param taskId    The task ID to complete
     * @param actualMins Actual minutes taken
     * @return true if completion successful
     * @throws SQLException if database error occurs
     */
    public boolean completeTask(Connection conn, int taskId, int actualMins) throws SQLException {
        // First update actual minutes and check if completed
        boolean timingUpdated = kitchenTaskDao.updateTaskTiming(conn, taskId, actualMins);
        if (!timingUpdated) {
            return false;
        }

        // After completion, update order status to READY
        // We need to get the task to find the associated order
        KitchenTask task = kitchenTaskDao.getTaskById(conn, taskId);
        if (task != null && task.getOrderId() > 0) {
            // Update order status to READY
            orderDao.updateOrderStatus(conn, task.getOrderId(), com.restaurant.model.OrderStatus.READY);
        }

        return true;
    }

    /**
     * Cancel a kitchen task.
     * Allowed cancellations: QUEUED -> CANCELLED, ASSIGNED -> CANCELLED
     * NOT allowed: COMPLETED -> CANCELLED, etc.
     *
     * @param conn      Database connection
     * @param taskId    The task ID to cancel
     * @return true if cancellation successful
     * @throws SQLException if database error occurs
     */
    public boolean cancelTask(Connection conn, int taskId) throws SQLException {
        KitchenTask task = kitchenTaskDao.getTaskById(conn, taskId);
        if (task == null) {
            return false;
        }

        KitchenTaskStatus currentStatus = task.getTaskStatus();
        // Check if cancellation is allowed from current status
        boolean allowed = false;
        switch (currentStatus) {
            case QUEUED:
            case ASSIGNED:
                allowed = true;
                break;
            case PREPARING:
            case COMPLETED:
                // Cannot cancel completed tasks
                return false;
            default:
                return false;
        }

        if (allowed) {
            boolean statusUpdated = kitchenTaskDao.updateTaskStatus(conn, taskId, KitchenTaskStatus.CANCELLED);
            if (statusUpdated) {
                // Also decrement staff task count if staff was assigned
                if (task.getStaffId() > 0) {
                    kitchenStaffDao.decrementTaskCount(conn, task.getStaffId());
                }
            }
            return statusUpdated;
        }
        return false;
    }

    /**
     * Get the kitchen queue (queued tasks).
     *
     * @param conn Database connection
     * @return List of queued tasks
     * @throws SQLException if database error occurs
     */
    public List<KitchenTask> getKitchenQueue(Connection conn) throws SQLException {
        return kitchenTaskDao.getQueuedTasks(conn);
    }

    /**
     * Get the kitchen queue (queued tasks) without explicit connection.
     * Creates internal connection.
     *
     * @return List of queued tasks
     */
    public List<KitchenTask> getKitchenQueue() {
        try (Connection conn = kitchenTaskDao.getConnection()) {
            return getKitchenQueue(conn);
        } catch (SQLException e) {
            loggerError("Error getting kitchen queue: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get tasks assigned to a specific staff member.
     *
     * @param conn Database connection
     * @param staffId The staff member ID
     * @return List of tasks for this staff
     * @throws SQLException if database error occurs
     */
    public List<KitchenTask> getTasksForStaff(Connection conn, int staffId) throws SQLException {
        List<KitchenTask> list = new ArrayList<>();
        String sql = "SELECT kt.*, o.order_status FROM kitchen_tasks kt JOIN orders o ON kt.order_id = o.order_id WHERE kt.staff_id = ? ORDER BY kt.priority_score DESC, kt.assigned_at ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, staffId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(kitchenTaskDao.mapResultSetToKitchenTask(rs));
                }
            }
        }
        return list;
    }

    /**
     * Get tasks assigned to a specific staff member without explicit connection.
     * Creates internal connection.
     *
     * @param staffId The staff member ID
     * @return List of tasks for this staff
     */
    public List<KitchenTask> getTasksForStaff(int staffId) {
        try (Connection conn = kitchenTaskDao.getConnection()) {
            return getTasksForStaff(conn, staffId);
        } catch (SQLException e) {
            loggerError("Error getting tasks for staff: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Calculate estimated preparation time for a task.
     *
     * @param task The task
     * @return Estimated time in minutes
     */
    public int calculateEstimatedPreparationTime(KitchenTask task) {
        if (task.getEstimatedMinutes() > 0) {
            return task.getEstimatedMinutes();
        }
        // Default based on priority score
        int score = task.getPriorityScore();
        if (score >= 50) {
            return 20; // Urgent orders get priority prep
        } else if (score >= 20) {
            return 30; // High priority
        } else {
            return 45; // Normal orders
        }
    }

    /**
     * Validate task transition.
     * Allowed transitions:
     * QUEUED -> ASSIGNED, CANCELLED
     * ASSIGNED -> PREPARING, CANCELLED
     * PREPARING -> COMPLETED, CANCELLED
     * COMPLETED -> (no transitions)
     * CANCELLED -> (no transitions)
     *
     * @param currentStatus Current task status
     * @param newStatus     New status to transition to
     * @return true if transition is valid
     */
    public boolean validateTaskTransition(KitchenTaskStatus currentStatus, KitchenTaskStatus newStatus) {
        if (currentStatus == newStatus) return true;

        switch (currentStatus) {
            case QUEUED:
                return newStatus == KitchenTaskStatus.ASSIGNED || newStatus == KitchenTaskStatus.CANCELLED;
            case ASSIGNED:
                return newStatus == KitchenTaskStatus.PREPARING || newStatus == KitchenTaskStatus.CANCELLED;
            case PREPARING:
                return newStatus == KitchenTaskStatus.COMPLETED || newStatus == KitchenTaskStatus.CANCELLED;
            case COMPLETED:
            case CANCELLED:
                return false; // Terminal states
            default:
                return false;
        }
    }

    /**
     * Get kitchen dashboard data summary.
     *
     * @param conn Database connection
     * @return Map with dashboard statistics
     * @throws SQLException if database error occurs
     */
    public java.util.Map<String, Object> getKitchenDashboardData(Connection conn) throws SQLException {
        java.util.Map<String, Object> data = new java.util.HashMap<>();

        // Get queued tasks
        List<KitchenTask> queuedTasks = getKitchenQueue(conn);
        data.put("queuedCount", queuedTasks.size());

        // Get tasks by status
        int preparingCount = 0;
        int assignedCount = 0;
        int completedCount = 0;

        // We could get all tasks, but for now just return queued count
        data.put("preparingCount", preparingCount);
        data.put("assignedCount", assignedCount);
        data.put("completedCount", completedCount);

        // Calculate average priority score
        double avgPriority = 0;
        if (!queuedTasks.isEmpty()) {
            int totalScore = 0;
            for (KitchenTask task : queuedTasks) {
                totalScore += task.getPriorityScore();
            }
            avgPriority = (double) totalScore / queuedTasks.size();
        }
        data.put("avgPriorityScore", avgPriority);

        return data;
    }

    /**
     * Private helper method for logging errors.
     *
     * @param message Error message to log
     */
    private void loggerError(String message) {
        java.util.logging.Logger.getLogger(KitchenTaskService.class.getName()).severe(message);
    }
}