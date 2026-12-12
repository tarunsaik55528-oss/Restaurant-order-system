package com.restaurant.model;

/**
 * Enum representing reasons for ingredient wastage.
 */
public enum WastageReason {
    SPOILED("Spoiled"),
    EXPIRED("Expired"),
    BURNT("Burnt"),
    DAMAGED("Damaged"),
    OVER_PREPARED("Over Prepared"),
    OTHER("Other");

    private final String displayName;

    WastageReason(String displayName) {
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
