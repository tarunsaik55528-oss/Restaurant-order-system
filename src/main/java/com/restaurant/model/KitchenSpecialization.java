package com.restaurant.model;

/**
 * Enum representing kitchen staff specialization.
 */
public enum KitchenSpecialization {
    GRILL("Grill", "Specializes in grilled items"),
    FRY("Fry", "Specializes in fried items"),
    BEVERAGE("Beverage", "Specializes in drinks and beverages"),
    DESSERT("Dessert", "Specializes in desserts"),
    GENERAL("General", "Can handle all types of tasks");

    private final String displayName;
    private final String description;

    KitchenSpecialization(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return this.name();
    }
}
