package com.restaurant.service;

import com.restaurant.dao.WastageDAO;
import com.restaurant.dao.InventoryDAO;
import com.restaurant.dao.IngredientDAO;
import com.restaurant.model.Ingredient;
import com.restaurant.model.InventoryLog;
import com.restaurant.model.WastageLog;
import com.restaurant.model.WastageReason;
import com.restaurant.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Service for recording and managing wastage.
 * When wastage is recorded:
 * 1. Validate ingredient
 * 2. Validate quantity
 * 3. Verify stock
 * 4. Reduce stock
 * 5. Create wastage log
 * 6. Create inventory log
 * 7. Commit transaction
 *
 * Never allow wastage quantity greater than available stock.
 */
public class WastageService {

    private final WastageDAO wastageDao;
    private final InventoryDAO inventoryDao;
    private final IngredientDAO ingredientDao;

    public WastageService() {
        this.wastageDao = new WastageDAO();
        this.inventoryDao = new InventoryDAO();
        this.ingredientDao = new IngredientDAO();
    }

    /**
     * Record wastage for an ingredient.
     *
     * @param conn      Database connection (transaction mode)
     * @param ingredientId The ingredient ID
     * @param quantity The quantity wasted
     * @param reason The wastage reason
     * @param notes Additional notes
     * @param recordedBy The user ID recording the wastage
     * @return true if wastage recorded successfully
     * @throws SQLException if database error occurs
     */
    public boolean recordWastage(Connection conn, int ingredientId, BigDecimal quantity, WastageReason reason, String notes, int recordedBy) throws SQLException {
        // Get ingredient to verify stock
        Ingredient ingredient = ingredientDao.getIngredientById(conn, ingredientId);
        if (ingredient == null) {
            return false;
        }

        // Validate that sufficient stock exists
        if (ingredient.getCurrentStock().compareTo(quantity) < 0) {
            return false; // Insufficient stock
        }

        // Calculate new stock after wastage
        BigDecimal newStock = ingredient.getCurrentStock().subtract(quantity);

        // Update ingredient stock
        boolean stockUpdated = inventoryDao.updateStock(conn, ingredientId, newStock);
        if (!stockUpdated) {
            return false;
        }

        // Create wastage log
        boolean wastageLogCreated = wastageDao.createWastageLog(conn, new WastageLog() {{
            setIngredientId(ingredientId);
            setQuantity(quantity);
            setReason(reason);
            setNotes(notes != null ? notes : "Wastage recorded");
            setRecordedBy(recordedBy);
        }});

        if (!wastageLogCreated) {
            // Attempt to restore stock if wastage log creation failed
            inventoryDao.updateStock(conn, ingredientId, ingredient.getCurrentStock());
            return false;
        }

        // Create inventory log for the wastage
        boolean inventoryLogCreated = inventoryDao.createInventoryLog(conn, new InventoryLog() {{
            setIngredientId(ingredientId);
            setChangeType(com.restaurant.model.InventoryChangeType.WASTAGE);
            setQuantity(quantity);
            setPreviousStock(ingredient.getCurrentStock());
            setNewStock(newStock);
            setReferenceType("WASTAGE");
            setReferenceId(0);
            setNotes(notes != null ? notes : "Ingredient wastage");
            setCreatedBy(recordedBy);
        }});

        return inventoryLogCreated;
    }

    /**
     * Get wastage report with totals.
     *
     * @param conn Database connection
     * @return Map of ingredient to wastage data
     * @throws SQLException if database error occurs
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getWastageReport(Connection conn) throws SQLException {
        List<Object[]> logs = inventoryDao.getInventoryLogs(conn);
        // Convert Object[] results to WastageLog objects
        java.util.List<WastageLog> wastageLogs = new java.util.ArrayList<>();
        for (Object[] row : logs) {
            WastageLog log = new WastageLog() {
                private int ingredientId = (Integer) row[1];
                private BigDecimal quantity = (BigDecimal) row[3];
                private WastageReason reason = null;
                private String notes = (String) row[8];
                private int recordedBy = (Integer) row[9];
                // Implement all methods of WastageLog interface
                @Override
                public int getIngredientId() { return ingredientId; }
                @Override
                public void setIngredientId(int ingredientId) { this.ingredientId = ingredientId; }
                @Override
                public BigDecimal getQuantity() { return quantity; }
                @Override
                public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
                @Override
                public WastageReason getReason() { return reason; }
                @Override
                public void setReason(WastageReason reason) { this.reason = reason; }
                @Override
                public String getNotes() { return notes; }
                @Override
                public void setNotes(String notes) { this.notes = notes; }
                @Override
                public int getRecordedBy() { return recordedBy; }
                @Override
                public void setRecordedBy(int recordedBy) { this.recordedBy = recordedBy; }
            };
            wastageLogs.add(log);
        }
        // Generate report map
        java.util.Map<String, Object> report = new java.util.HashMap<>();
        report.put("totalWastageEntries", wastageLogs.size());
        report.put("wastageLogs", wastageLogs);
        return report;
    }
}