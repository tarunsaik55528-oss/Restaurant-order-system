package com.restaurant.model;

/**
 * Enum representing inventory change types.
 */
public enum InventoryChangeType {
    PURCHASE("Purchase"),
    CONSUMPTION("Consumption"),
    RESTOCK("Restock"),
    ADJUSTMENT("Adjustment"),
    WASTAGE("Wastage"),
    SUBSTITUTION("Substitution");

    private final String displayName;

    InventoryChangeType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return this.name();
    }
}
