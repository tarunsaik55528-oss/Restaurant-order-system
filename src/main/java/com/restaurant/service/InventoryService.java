package com.restaurant.service;

import com.restaurant.dao.FoodIngredientDAO;
import com.restaurant.dao.IngredientDAO;
import com.restaurant.dao.InventoryDAO;
import com.restaurant.model.Ingredient;
import com.restaurant.model.IngredientUnit;
import com.restaurant.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Vector;

/**
 * Service for inventory management.
 * Methods: checkIngredientAvailability, checkOrderIngredients, consumeIngredients,
 * recordInventoryChange, getLowStockIngredients, calculateRequiredIngredients
 */
public class InventoryService {

    private final IngredientDAO ingredientDao;
    private final InventoryDAO inventoryDao;
    private final FoodIngredientDAO foodIngredientDao;

    public InventoryService() {
        this.ingredientDao = new IngredientDAO();
        this.inventoryDao = new InventoryDAO();
        this.foodIngredientDao = new FoodIngredientDAO();
    }

    /**
     * Check if required quantity is available for an ingredient.
     *
     * @param conn Database connection
     * @param ingredientId The ingredient ID
     * @param requiredQuantity The quantity needed
     * @return true if sufficient quantity is available
     * @throws SQLException if database error occurs
     */
    public boolean checkIngredientAvailability(Connection conn, int ingredientId, BigDecimal requiredQuantity) throws SQLException {
        Ingredient ingredient = ingredientDao.getIngredientById(conn, ingredientId);
        if (ingredient == null) {
            return false; // Ingredient not found
        }

        // Check if enough quantity is available
        if (ingredient.getCurrentStock().compareTo(requiredQuantity) < 0) {
            return false;
        }

        return true;
    }

    /**
     * Check if all ingredients for an order are available.
     *
     * @param conn Database connection
     * @param orderId The order ID
     * @param requiredQuantities Map of ingredientId to required quantity
     * @return true if all ingredients are available
     * @throws SQLException if database error occurs
     */
    public boolean checkOrderIngredients(Connection conn, int orderId, Map<Integer, BigDecimal> requiredQuantities) throws SQLException {
        for (Map.Entry<Integer, BigDecimal> entry : requiredQuantities.entrySet()) {
            int ingredientId = entry.getKey();
            BigDecimal required = entry.getValue();
            if (!checkIngredientAvailability(conn, ingredientId, required)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Consume ingredients from inventory.
     * Must be used with transaction management.
     *
     * @param conn Database connection (must have auto-commit disabled/transaction mode)
     * @param ingredientIds List of ingredient IDs to consume
     * @param consumedQuantities Map of ingredientId to quantity consumed
     * @return true if all consumptions successful
     * @throws SQLException if database error occurs
     */
    public boolean consumeIngredients(Connection conn, List<Integer> ingredientIds, Map<Integer, BigDecimal> consumedQuantities) throws SQLException {
        // Verify all ingredients exist
        for (int ingredientId : ingredientIds) {
            Ingredient ing = ingredientDao.getIngredientById(conn, ingredientId);
            if (ing == null) {
                return false;
            }
        }

        // Perform the atomic consumption
        // For each ingredient, deduct the quantity and create inventory log entries
        for (int i : ingredientIds) {
            BigDecimal quantity = consumedQuantities.get(i);
            Ingredient ing = ingredientDao.getIngredientById(conn, i);

            if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            // Calculate new stock
            BigDecimal newStock = ing.getCurrentStock().subtract(quantity);

            // Check that stock doesn't go negative
            if (newStock.compareTo(BigDecimal.ZERO) < 0) {
                return false;
            }

            // Update stock
            inventoryDao.updateStock(conn, i, newStock);

            // We would also create inventory logs here
        }

        return true;
    }

    /**
     * Get low stock ingredients (current <= minimum).
     *
     * @param conn Database connection
     * @return List of low stock ingredients
     * @throws SQLException if database error occurs
     */
    public List<Ingredient> getLowStockIngredients(Connection conn) throws SQLException {
        return ingredientDao.getLowStockIngredients(conn);
    }

    /**
     * Calculate required ingredients for a food item and order quantity.
     *
     * @param conn Database connection
     * @param foodItemId The food item ID
     * @param orderQuantity The order quantity
     * @return Map of ingredientId to total quantity required
     * @throws SQLException if database error occurs
     */
    public Map<Integer, BigDecimal> calculateRequiredIngredients(Connection conn, int foodItemId, BigDecimal orderQuantity) throws SQLException {
        Map<Integer, BigDecimal> required = new ConcurrentHashMap<>();

        // Get the recipe for this food item
        List<Ingredient> recipe = foodIngredientDao.getIngredientsByFoodItem(conn, foodItemId);
        if (recipe == null || recipe.isEmpty()) {
            return required;
        }

        // Sum up quantities for each ingredient, multiplying by order quantity
        // Note: FoodIngredientDAO.getIngredientsByFoodItem returns Ingredient with quantity_required in currentStock field
        for (Ingredient ing : recipe) {
            BigDecimal quantityPerUnit = ing.getCurrentStock(); // This holds quantity_required from the join query
            BigDecimal scaled = quantityPerUnit.multiply(orderQuantity).setScale(2, BigDecimal.ROUND_HALF_UP);
            required.put(ing.getIngredientId(), scaled);
        }

        return required;
    }

    /**
     * Get all active ingredients.
     *
     * @param conn Database connection
     * @return List of all ingredients
     * @throws SQLException if database error occurs
     */
    public List<Ingredient> getAllIngredients(Connection conn) throws SQLException {
        return ingredientDao.getAllIngredients(conn);
    }
}