package com.restaurant.dao;

import com.restaurant.model.KitchenStaff;
import com.restaurant.model.KitchenSpecialization;
import com.restaurant.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for Kitchen Staff database operations.
 */
public class KitchenStaffDAO {

    public boolean createStaff(Connection conn, KitchenStaff staff) throws SQLException {
        String sql = "INSERT INTO kitchen_staff (user_id, specialization, is_available, max_concurrent_tasks, current_task_count, hire_date, is_active) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, staff.getUserId());
            pstmt.setString(2, staff.getSpecialization().name());
            pstmt.setBoolean(3, staff.isAvailable());
            pstmt.setInt(4, staff.getMaxConcurrentTasks());
            pstmt.setInt(5, staff.getCurrentTaskCount());
            pstmt.setDate(6, java.sql.Date.valueOf(java.time.LocalDate.now()));
            pstmt.setBoolean(7, true);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        staff.setStaffId(rs.getInt(1));
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public KitchenStaff getStaffById(Connection conn, int staffId) throws SQLException {
        String sql = "SELECT ks.*, u.name, u.email FROM kitchen_staff ks JOIN users u ON ks.user_id = u.user_id WHERE ks.staff_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, staffId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToKitchenStaff(rs);
                }
            }
        }
        return null;
    }

    public List<KitchenStaff> getAvailableStaff(Connection conn) throws SQLException {
        List<KitchenStaff> list = new ArrayList<>();
        String sql = "SELECT ks.*, u.name, u.email FROM kitchen_staff ks JOIN users u ON ks.user_id = u.user_id WHERE ks.is_active = 1 AND ks.is_available = 1 AND ks.current_task_count < ks.max_concurrent_tasks ORDER BY ks.current_task_count ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToKitchenStaff(rs));
            }
        }
        return list;
    }

    public List<KitchenStaff> getAllStaff(Connection conn) throws SQLException {
        List<KitchenStaff> list = new ArrayList<>();
        String sql = "SELECT ks.*, u.name, u.email FROM kitchen_staff ks JOIN users u ON ks.user_id = u.user_id ORDER BY ks.staff_id ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToKitchenStaff(rs));
            }
        }
        return list;
    }

    public boolean updateAvailability(Connection conn, int staffId, boolean available) throws SQLException {
        String sql = "UPDATE kitchen_staff SET is_available = ?, updated_at = NOW() WHERE staff_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, available);
            pstmt.setInt(2, staffId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean incrementTaskCount(Connection conn, int staffId) throws SQLException {
        String sql = "UPDATE kitchen_staff SET current_task_count = current_task_count + 1, updated_at = NOW() WHERE staff_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, staffId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean decrementTaskCount(Connection conn, int staffId) throws SQLException {
        String sql = "UPDATE kitchen_staff SET current_task_count = GREATEST(0, current_task_count - 1), updated_at = NOW() WHERE staff_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, staffId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updateSpecialization(Connection conn, int staffId, KitchenSpecialization spec) throws SQLException {
        String sql = "UPDATE kitchen_staff SET specialization = ?, updated_at = NOW() WHERE staff_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, spec.name());
            pstmt.setInt(2, staffId);
            return pstmt.executeUpdate() > 0;
        }
    }

    private KitchenStaff mapResultSetToKitchenStaff(ResultSet rs) throws SQLException {
        KitchenStaff staff = new KitchenStaff();
        staff.setStaffId(rs.getInt("staff_id"));
        staff.setUserId(rs.getInt("user_id"));
        staff.setSpecialization(KitchenSpecialization.valueOf(rs.getString("specialization")));
        staff.setAvailable(rs.getBoolean("is_available"));
        staff.setMaxConcurrentTasks(rs.getInt("max_concurrent_tasks"));
        staff.setCurrentTaskCount(rs.getInt("current_task_count"));
        if (rs.getTimestamp("created_at") != null) {
            staff.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            staff.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        try {
            staff.setName(rs.getString("name"));
            staff.setEmail(rs.getString("email"));
        } catch (SQLException ignored) {}
        return staff;
    }
}
