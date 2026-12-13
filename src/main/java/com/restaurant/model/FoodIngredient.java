package com.restaurant.model;

import java.math.BigDecimal;

/**
 * Model representing a recipe association (food item ingredient requirement).
 */
public class FoodIngredient {
    private int foodIngredientId;
    private int foodItemId;
    private int ingredientId;
    private BigDecimal quantityRequired;
    private IngredientUnit unit;

    public FoodIngredient() {
        this.quantityRequired = BigDecimal.ZERO;
        this.unit = IngredientUnit.KG;
    }

    public int getFoodIngredientId() { return foodIngredientId; }
    public void setFoodIngredientId(int foodIngredientId) { this.foodIngredientId = foodIngredientId; }

    public int getFoodItemId() { return foodItemId; }
    public void setFoodItemId(int foodItemId) { this.foodItemId = foodItemId; }

    public int getIngredientId() { return ingredientId; }
    public void setIngredientId(int ingredientId) { this.ingredientId = ingredientId; }

    public BigDecimal getQuantityRequired() { return quantityRequired; }
    public void setQuantityRequired(BigDecimal quantityRequired) { this.quantityRequired = quantityRequired != null ? quantityRequired : BigDecimal.ZERO; }

    public IngredientUnit getUnit() { return unit; }
    public void setUnit(IngredientUnit unit) { this.unit = unit; }
}
