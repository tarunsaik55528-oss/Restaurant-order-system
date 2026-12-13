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

public class KitchenTaskDAO {

    private Connection connection;

    public KitchenTaskDAO() {
        this.connection = DatabaseConnection.getConnection();
    }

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

    public Connection getConnection() {
        return connection;
    }

    public boolean updateTaskStatus(Connection conn, int taskId, KitchenTaskStatus taskStatus) throws SQLException {
        String sql = "UPDATE kitchen_tasks SET task_status = ?, updated_at = NOW() WHERE task_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, taskStatus.name());
            pstmt.setInt(2, taskId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updateTaskTiming(Connection conn, int taskId, int actualMinutes) throws SQLException {
        String sql = "UPDATE kitchen_tasks SET actual_minutes = ?, updated_at = NOW() WHERE task_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, actualMinutes);
            pstmt.setInt(2, taskId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public KitchenTask getTaskById(Connection conn, int taskId) throws SQLException {
        String sql = "SELECT * FROM kitchen_tasks WHERE task_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, taskId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    KitchenTask task = new KitchenTask();
                    task.setTaskId(rs.getInt("task_id"));
                    task.setOrderId(rs.getInt("order_id"));
                    task.setStaffId(rs.getInt("staff_id"));
                    task.setPriorityScore(rs.getInt("priority_score"));
                    task.setTaskStatus(KitchenTaskStatus.valueOf(rs.getString("task_status")));
                    task.setEstimatedMinutes(rs.getInt("estimated_minutes"));
                    task.setActualMinutes(rs.getInt("actual_minutes"));
                    task.setAssignedAt(rs.getTimestamp("assigned_at") != null ? rs.getTimestamp("assigned_at").toLocalDateTime() : null);
                    return task;
                }
                return null;
            }
        }
    }

    public List<KitchenTask> getQueuedTasks(Connection conn) throws SQLException {
        List<KitchenTask> list = new ArrayList<>();
        String sql = "SELECT * FROM kitchen_tasks WHERE task_status = 'QUEUED' ORDER BY priority_score DESC, assigned_at ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                KitchenTask task = new KitchenTask();
                task.setTaskId(rs.getInt("task_id"));
                task.setOrderId(rs.getInt("order_id"));
                task.setStaffId(rs.getInt("staff_id"));
                task.setPriorityScore(rs.getInt("priority_score"));
                task.setTaskStatus(KitchenTaskStatus.valueOf(rs.getString("task_status")));
                task.setEstimatedMinutes(rs.getInt("estimated_minutes"));
                task.setActualMinutes(rs.getInt("actual_minutes"));
                task.setAssignedAt(rs.getTimestamp("assigned_at") != null ? rs.getTimestamp("assigned_at").toLocalDateTime() : null);
                list.add(task);
            }
        }
        return list;
    }

    public boolean assignStaff(Connection conn, int taskId, int staffId) throws SQLException {
        String sql = "UPDATE kitchen_tasks SET staff_id = ? WHERE task_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, staffId);
            pstmt.setInt(2, taskId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Map a ResultSet row to a KitchenTask object.
     * Demonstrates: ResultSet-to-model mapping
     */
    public KitchenTask mapResultSetToKitchenTask(ResultSet rs) throws SQLException {
        KitchenTask task = new KitchenTask();
        task.setTaskId(rs.getInt("task_id"));
        task.setOrderId(rs.getInt("order_id"));
        task.setStaffId(rs.getInt("staff_id"));
        task.setPriorityScore(rs.getInt("priority_score"));
        task.setTaskStatus(KitchenTaskStatus.valueOf(rs.getString("task_status")));
        task.setEstimatedMinutes(rs.getInt("estimated_minutes"));
        task.setActualMinutes(rs.getInt("actual_minutes"));
        task.setAssignedAt(rs.getTimestamp("assigned_at") != null ? rs.getTimestamp("assigned_at").toLocalDateTime() : null);
        return task;
    }
}