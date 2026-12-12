package com.restaurant.model;

/**
 * Model representing an ingredient substitution mapping.
 */
public class IngredientSubstitution {
    private int substitutionId;
    private int ingredientId;
    private int substituteIngredientId;
    private double conversionRatio;
    private boolean active;

    public IngredientSubstitution() {
        this.conversionRatio = 1.0;
        this.active = true;
    }

    public int getSubstitutionId() { return substitutionId; }
    public void setSubstitutionId(int substitutionId) { this.substitutionId = substitutionId; }

    public int getIngredientId() { return ingredientId; }
    public void setIngredientId(int ingredientId) { this.ingredientId = ingredientId; }

    public int getSubstituteIngredientId() { return substituteIngredientId; }
    public void setSubstituteIngredientId(int substituteIngredientId) { this.substituteIngredientId = substituteIngredientId; }

    public double getConversionRatio() { return conversionRatio; }
    public void setConversionRatio(double conversionRatio) { this.conversionRatio = conversionRatio; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
