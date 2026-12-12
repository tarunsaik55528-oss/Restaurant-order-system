package com.restaurant.dao;

import com.restaurant.model.KitchenTask;
import com.restaurant.model.KitchenTaskStatus;
import com.restaurant.model.KitchenStaff;
import com.restaurant.model.Order;
import com.restaurant.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

/**
 * DAO for Kitchen Tasks database operations.
 */
public class KitchenTaskDAO {

    public boolean createTask(Connection conn, KitchenTask task) throws SQLException {
        String sql = "INSERT INTO kitchen_tasks (order_id, staff_id, priority_score, task_status, estimated_minutes, actual_minutes, assigned_at, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, task.getOrderId());
            pstmt.setInt(2, task.getStaffId());
            pstmt.setInt(3, task.getPriorityScore());
            pstmt.setString(4, task.getTaskStatus().name());
            pstmt.setInt(5, task.getEstimatedMinutes());
            pstmt.setInt(6, task.getActualMinutes());
            pstmt.setTimestamp(7, task.getAssignedAt() != null ? java.sql.Timestamp.valueOf(task.getAssignedAt()) : null);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        task.setTaskId(rs.getInt(1));
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public KitchenTask getTaskById(Connection conn, int taskId) throws SQLException {
        String sql = "SELECT kt.*, o.order_status, u.name as customer_name FROM kitchen_tasks kt JOIN orders o ON kt.order_id = o.order_id LEFT JOIN users u ON o.user_id = u.user_id WHERE kt.task_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, taskId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToKitchenTask(rs);
                }
            }
        }
        return null;
    }

    public List<KitchenTask> getTasksByOrderId(Connection conn, int orderId) throws SQLException {
        List<KitchenTask> list = new ArrayList<>();
        String sql = "SELECT kt.*, ks.name as staff_name FROM kitchen_tasks kt LEFT JOIN kitchen_staff ks ON kt.staff_id = ks.staff_id WHERE kt.order_id = ? ORDER BY kt.priority_score DESC, kt.assigned_at ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToKitchenTask(rs));
                }
            }
        }
        return list;
    }

    public List<KitchenTask> getQueuedTasks(Connection conn) throws SQLException {
        List<KitchenTask> list = new ArrayList<>();
        String sql = "SELECT kt.*, ks.name as staff_name, ks.specialization FROM kitchen_tasks kt LEFT JOIN kitchen_staff ks ON kt.staff_id = ks.staff_id WHERE kt.task_status = 'QUEUED' ORDER BY kt.priority_score DESC, kt.assigned_at ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToKitchenTask(rs));
            }
        }
        return list;
    }

    public List<KitchenTask> getAssignedTasks(Connection conn) throws SQLException {
        List<KitchenTask> list = new ArrayList<>();
        String sql = "SELECT kt.*, ks.name as staff_name, ks.specialization, u.name as customer_name FROM kitchen_tasks kt JOIN orders o ON kt.order_id = o.order_id LEFT JOIN users u ON o.user_id = u.user_id LEFT JOIN kitchen_staff ks ON kt.staff_id = ks.staff_id WHERE kt.task_status = 'ASSIGNED' ORDER BY kt.priority_score DESC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToKitchenTask(rs));
            }
        }
        return list;
    }

    public List<KitchenTask> getPreparingTasks(Connection conn) throws SQLException {
        List<KitchenTask> list = new ArrayList<>();
        String sql = "SELECT kt.*, ks.name as staff_name, ks.specialization, u.name as customer_name FROM kitchen_tasks kt JOIN orders o ON kt.order_id = o.order_id LEFT JOIN users u ON o.user_id = u.user_id LEFT JOIN kitchen_staff ks ON kt.staff_id = ks.staff_id WHERE kt.task_status = 'PREPARING' ORDER BY kt.priority_score DESC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToKitchenTask(rs));
            }
        }
        return list;
    }

    public boolean updateTaskStatus(Connection conn, int taskId, KitchenTaskStatus newStatus) throws SQLException {
        String sql = "UPDATE kitchen_tasks SET task_status = ?, updated_at = NOW() WHERE task_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus.name());
            pstmt.setInt(2, taskId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean assignStaff(Connection conn, int taskId, int staffId) throws SQLException {
        String sql = "UPDATE kitchen_tasks SET staff_id = ?, task_status = 'ASSIGNED', started_at = NOW(), updated_at = NOW() WHERE task_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, staffId);
            pstmt.setInt(2, taskId);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                // Also increment staff task count
                incrementTaskCount(conn, staffId);
            }
            return rows > 0;
        }
    }

    public boolean updateTaskTiming(Connection conn, int taskId, int actualMinutes) throws SQLException {
        String sql = "UPDATE kitchen_tasks SET actual_minutes = ?, completed_at = CASE WHEN actual_minutes > 0 THEN NOW() ELSE completed_at END, task_status = CASE WHEN actual_minutes > 0 AND actual_minutes >= estimated_minutes THEN 'COMPLETED' ELSE 'PREPARING' END, updated_at = NOW() WHERE task_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, actualMinutes);
            pstmt.setInt(2, taskId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Get kitchen dashboard data showing task distribution and status.
     */
    public Object getKitchenDashboardData(Connection conn) throws SQLException {
        String sql = "SELECT kt.task_status, COUNT(*) as task_count, ks.specialization, ks.is_available, ks.current_task_count, ks.max_concurrent_tasks " +
                "FROM kitchen_tasks kt " +
                "LEFT JOIN kitchen_staff kt2 ON kt.staff_id = kt2.staff_id " +
                "GROUP BY kt.task_status, ks.specialization, ks.is_available, ks.current_task_count, ks.max_concurrent_tasks";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            // Return simple structure
            java.util.Map<String, java.util.Map<String, Object>> result = new java.util.HashMap<>();
            while (rs.next()) {
                String status = rs.getString("task_status");
                result.put(status, new java.util.HashMap<String, Object>() {{
                    put("task_count", rs.getInt("task_count"));
                    put("specialization", rs.getString("specialization"));
                    put("is_available", rs.getBoolean("is_available"));
                    put("current_task_count", rs.getInt("current_task_count"));
                    put("max_concurrent_tasks", rs.getInt("max_concurrent_tasks"));
                }});
            }
            return result;
        }
    }

    private KitchenTask mapResultSetToKitchenTask(ResultSet rs) throws SQLException {
        KitchenTask task = new KitchenTask();
        task.setTaskId(rs.getInt("task_id"));
        task.setOrderId(rs.getInt("order_id"));
        task.setStaffId(rs.getInt("staff_id"));
        if (rs.getInt("priority_score") != 0) {
            task.setPriorityScore(rs.getInt("priority_score"));
        }
        try {
            task.setTaskStatus(KitchenTaskStatus.valueOf(rs.getString("task_status")));
        } catch (IllegalArgumentException e) {
            task.setTaskStatus(KitchenTaskStatus.QUEUED);
        }
        task.setEstimatedMinutes(rs.getInt("estimated_minutes"));
        task.setActualMinutes(rs.getInt("actual_minutes"));
        if (rs.getTimestamp("assigned_at") != null) {
            task.setAssignedAt(rs.getTimestamp("assigned_at").toLocalDateTime());
        }
        if (rs.getTimestamp("started_at") != null) {
            task.setStartedAt(rs.getTimestamp("started_at").toLocalDateTime());
        }
        if (rs.getTimestamp("completed_at") != null) {
            task.setCompletedAt(rs.getTimestamp("completed_at").toLocalDateTime());
        }
        if (rs.getTimestamp("created_at") != null) {
            task.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            task.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        // Add customer name from orders join
        try {
            // We don't have customer info in the KitchenTask fields, but we added a note in result mapping
        } catch (Exception ignored) {}
        return task;
    }
}
