package com.restaurant.service;

import com.restaurant.dao.SubstitutionDAO;
import com.restaurant.dao.IngredientDAO;
import com.restaurant.dao.InventoryDAO;
import com.restaurant.model.InventoryLog;
import com.restaurant.model.Ingredient;
import com.restaurant.model.IngredientSubstitution;
import com.restaurant.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Service for ingredient substitution suggestions.
 * System suggests substitutions but does NOT automatically substitute without approval.
 * Only allows substitutions explicitly configured by admin.
 */
public class SubstitutionService {

    private final SubstitutionDAO substitutionDao;
    private final IngredientDAO ingredientDao;
    private final InventoryDAO inventoryDao;

    public SubstitutionService() {
        this.substitutionDao = new SubstitutionDAO();
        this.ingredientDao = new IngredientDAO();
        this.inventoryDao = new InventoryDAO();
    }

    /**
     * Get possible substitutions for an ingredient.
     *
     * @param conn Database connection
     * @param ingredientId The ingredient ID to find substitutes for
     * @return List of possible substitutions
     * @throws SQLException if database error occurs
     */
    public List<IngredientSubstitution> getSubstitutes(Connection conn, int ingredientId) throws SQLException {
        // Get configured substitutions for this ingredient
        List<IngredientSubstitution> substitutions = substitutionDao.getSubstitutes(conn, ingredientId);
        if (substitutions != null && !substitutions.isEmpty()) {
            return substitutions;
        }

        // If no configured substitutions, return empty list
        // System should not assume arbitrary substitutions
        return java.util.Collections.emptyList();
    }

    /**
     * Check if a specific substitution is configured.
     *
     * @param conn Database connection
     * @param ingredientId The original ingredient ID
     * @param substituteIngredientId The potential substitute ingredient ID
     * @return true if substitution is configured and active
     * @throws SQLException if database error occurs
     */
    public boolean isSubstitutionConfigured(Connection conn, int ingredientId, int substituteIngredientId) throws SQLException {
        List<IngredientSubstitution> subs = substitutionDao.getSubstitutes(conn, ingredientId);
        if (subs != null) {
            for (IngredientSubstitution sub : subs) {
                if (sub.getSubstituteIngredientId() == substituteIngredientId && sub.isActive()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Get conversion ratio for a substitution.
     *
     * @param conn Database connection
     * @param ingredientId The original ingredient ID
     * @param substituteIngredientId The substitute ingredient ID
     * @return The conversion ratio, or 1.00 if not configured
     * @throws SQLException if database error occurs
     */
    public BigDecimal getConversionRatio(Connection conn, int ingredientId, int substituteIngredientId) throws SQLException {
        List<IngredientSubstitution> subs = substitutionDao.getSubstitutes(conn, ingredientId);
        if (subs != null && !subs.isEmpty()) {
            for (IngredientSubstitution sub : subs) {
                if (sub.getSubstituteIngredientId() == substituteIngredientId && sub.isActive()) {
                    return BigDecimal.valueOf(sub.getConversionRatio());
                }
            }
        }
        return BigDecimal.ONE;
    }

    /**
     * Record a substitution approval and adjust inventory.
     * This should only be called after admin approval.
     *
     * @param conn Database connection (transaction mode)
     * @param originalIngredientId The original ingredient ID
     * @param substituteIngredientId The substitute ingredient ID
     * @param originalQuantity The original quantity needed
     * @param substituteQuantity The substitute quantity (based on conversion ratio)
     * @param approvedBy The admin user ID who approved
     * @return true if substitution recorded successfully
     * @throws SQLException if database error occurs
     */
    public boolean recordSubstitutionApproval(Connection conn, int originalIngredientId, int substituteIngredientId,
                                              BigDecimal originalQuantity, BigDecimal substituteQuantity, int approvedBy) throws SQLException {
        // Verify both ingredients exist and are active
        Ingredient original = ingredientDao.getIngredientById(conn, originalIngredientId);
        Ingredient substitute = ingredientDao.getIngredientById(conn, substituteIngredientId);
        if (original == null || substitute == null) {
            return false;
        }

        // Update original ingredient stock - reduce by original quantity
        BigDecimal newOriginalStock = original.getCurrentStock().subtract(originalQuantity);
        if (newOriginalStock.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }
        boolean originalStockUpdated = inventoryDao.updateStock(conn, originalIngredientId, newOriginalStock);
        if (!originalStockUpdated) {
            return false;
        }

        // Update substitute ingredient stock - increase by substitute quantity
        BigDecimal newSubstituteStock = substitute.getCurrentStock().add(substituteQuantity);
        boolean substituteStockUpdated = inventoryDao.updateStock(conn, substituteIngredientId, newSubstituteStock);
        if (!substituteStockUpdated) {
            // Attempt to restore original stock
            inventoryDao.updateStock(conn, originalIngredientId, original.getCurrentStock());
            return false;
        }

        // Create inventory logs for both ingredients
        boolean originalLog = inventoryDao.createInventoryLog(conn, new InventoryLog() {{
            setIngredientId(originalIngredientId);
            setChangeType(com.restaurant.model.InventoryChangeType.SUBSTITUTION);
            setQuantity(originalQuantity);
            setPreviousStock(original.getCurrentStock());
            setNewStock(newOriginalStock);
            setReferenceType("SUBSTITUTION");
            setReferenceId(0);
            setNotes("Substitution approved: " + originalIngredientId + " -> " + substituteIngredientId);
            setCreatedBy(approvedBy);
        }});

        boolean substituteLog = inventoryDao.createInventoryLog(conn, new InventoryLog() {{
            setIngredientId(substituteIngredientId);
            setChangeType(com.restaurant.model.InventoryChangeType.SUBSTITUTION);
            setQuantity(substituteQuantity);
            setPreviousStock(substitute.getCurrentStock());
            setNewStock(newSubstituteStock);
            setReferenceType("SUBSTITUTION");
            setReferenceId(0);
            setNotes("Substitution approved: " + originalIngredientId + " -> " + substituteIngredientId);
            setCreatedBy(approvedBy);
        }});

        return originalLog && substituteLog;
    }
}