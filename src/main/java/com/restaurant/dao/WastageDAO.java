package com.restaurant.dao;

import com.restaurant.model.WastageLog;
import com.restaurant.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for Wastage Log database operations.
 */
public class WastageDAO {

    public boolean createWastageLog(Connection conn, WastageLog log) throws SQLException {
        String sql = "INSERT INTO wastage_logs (ingredient_id, quantity, reason, notes, recorded_by, created_at) VALUES (?, ?, ?, ?, ?, NOW())";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, log.getIngredientId());
            pstmt.setBigDecimal(2, log.getQuantity() != null ? log.getQuantity() : java.math.BigDecimal.ZERO);
            pstmt.setString(3, log.getReason() != null ? log.getReason().name() : "OTHER");
            pstmt.setString(4, log.getNotes() != null ? log.getNotes() : "");
            pstmt.setInt(5, log.getRecordedBy());
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<WastageLog> getWastageLogs(Connection conn) throws SQLException {
        List<WastageLog> list = new ArrayList<>();
        String sql = "SELECT wl.*, i.ingredient_name, u.name as recorded_by_name FROM wastage_logs wl " +
                "JOIN ingredients i ON wl.ingredient_id = i.ingredient_id " +
                "LEFT JOIN users u ON wl.recorded_by = u.user_id ORDER BY wl.created_at DESC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToWastageLog(rs));
            }
        }
        return list;
    }

    private WastageLog mapResultSetToWastageLog(ResultSet rs) throws SQLException {
        WastageLog log = new WastageLog();
        log.setWastageId(rs.getInt("wastage_id"));
        log.setIngredientId(rs.getInt("ingredient_id"));
        log.setQuantity(rs.getBigDecimal("quantity"));
        try {
            log.setReason(com.restaurant.model.WastageReason.valueOf(rs.getString("reason")));
        } catch (IllegalArgumentException e) {
            log.setReason(com.restaurant.model.WastageReason.OTHER);
        }
        log.setNotes(rs.getString("notes"));
        if (rs.getTimestamp("created_at") != null) {
            log.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        try {
            log.setRecordedBy(rs.getInt("recorded_by"));
        } catch (SQLException ignored) {}
        return log;
    }
}