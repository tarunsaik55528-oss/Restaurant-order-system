package com.restaurant.model;

/**
 * Enum representing units for ingredients.
 */
public enum IngredientUnit {
    KG("Kilogram", "kg"),
    GRAM("Gram", "g"),
    LITER("Liter", "L"),
    ML("Milliliter", "ml"),
    PIECE("Piece", "pc");

    private final String displayName;
    private final String symbol;

    IngredientUnit(String displayName, String symbol) {
        this.displayName = displayName;
        this.symbol = symbol;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return this.name();
    }
}
