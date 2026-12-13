package com.restaurant.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Model class representing a Food Item in the restaurant menu.
 * Demonstrates: Classes, Encapsulation, Methods
 */
@Entity
@Table(name = "food_items")
public class FoodItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "food_id", unique = true)
    private int foodId;

    @Column(name = "category_id", nullable = false)
    private int categoryId;

    @Column(name = "food_name", nullable = false, length = 100)
    private String foodName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private double price;

    @Column(name = "preparation_time")
    private int preparationTime;

    @Column(name = "available")
    private boolean available;

    @Column(name = "active")
    private boolean active;

    @Column(name = "is_spicy")
    private boolean isSpicy;

    @Column(name = "is_vegetarian")
    private boolean isVegetarian;

    @Column(name = "calories")
    private int calories;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Default constructor
    public FoodItem() {
        this.createdAt = LocalDateTime.now();
    }

    // Parameterized constructor
    public FoodItem(int categoryId, String foodName, String description, double price,
                    int preparationTime, boolean available, boolean active, boolean isSpicy, boolean isVegetarian,
                    int calories, String imageUrl) {
        this.categoryId = categoryId;
        this.foodName = foodName;
        this.description = description;
        this.price = price;
        this.preparationTime = preparationTime;
        this.available = available;
        this.active = active;
        this.isSpicy = isSpicy;
        this.isVegetarian = isVegetarian;
        this.calories = calories;
        this.imageUrl = imageUrl;
        this.createdAt = LocalDateTime.now();
    }

    // GETTERS (Encapsulation - read access)
    public int getFoodId() {
        return foodId;
    }

    public void setFoodId(int foodId) {
        this.foodId = foodId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getFoodName() {
        return foodName;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public int getPreparationTime() {
        return preparationTime;
    }

    public boolean isAvailable() {
        return available;
    }

    public boolean isSpicy() {
        return isSpicy;
    }

    public boolean isVegetarian() {
        return isVegetarian;
    }

    public int getCalories() {
        return calories;
    }

    public boolean isActive() {
        return active;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // SETTERS (Encapsulation - write access with validation)
    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public void setFoodName(String foodName) {
        if (foodName != null && !foodName.trim().isEmpty()) {
            this.foodName = foodName.trim();
        }
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Validates and sets the price. Ensures price is non-negative.
     */
    public void setPrice(double price) {
        if (price >= 0) {
            this.price = price;
        } else {
            throw new IllegalArgumentException("Price cannot be negative");
        }
    }

    public void setPreparationTime(int preparationTime) {
        if (preparationTime >= 0) {
            this.preparationTime = preparationTime;
        }
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void setSpicy(boolean isSpicy) {
        this.isSpicy = isSpicy;
    }

    public void setVegetarian(boolean isVegetarian) {
        this.isVegetarian = isVegetarian;
    }

    public void setCalories(int calories) {
        if (calories >= 0) {
            this.calories = calories;
        }
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * Calculate the total price for a given quantity.
     * Demonstrates: Methods
     */
    public double calculateTotalPrice(int quantity) {
        if (quantity <= 0) {
            return 0.0;
        }
        return this.price * quantity;
    }

    /**
     * Check if the food item is available for ordering.
     * Demonstrates: Methods with business logic
     */
    public boolean checkAvailability() {
        return this.available;
    }

    /**
     * Check if the food item is orderable.
     * Demonstrates: Methods with conditional business logic
     * An item is orderable only when it is both active AND available.
     */
    public boolean isOrderable() {
        return this.active && this.available;
    }

    /**
     * Toggle availability status.
     * Demonstrates: Methods with state modification
     */
    public void toggleAvailability() {
        this.available = !this.available;
    }

    /**
     * Get formatted preparation time.
     * Demonstrates: Methods returning formatted strings
     */
    public String getPreparationTimeFormatted() {
        return preparationTime + " minutes";
    }

    /**
     * Get formatted price.
     * Demonstrates: Methods with formatting
     */
    public String getPriceFormatted() {
        return String.format("₹%.2f", price);
    }

    /**
     * Get formatted calories.
     * Demonstrates: Methods with conditional logic
     */
    public String getCaloriesInfo() {
        if (calories <= 0) {
            return "N/A";
        }
        return "Calories: " + calories;
    }

    @Override
    public String toString() {
        return "FoodItem{" +
                "foodId=" + foodId +
                ", foodName='" + foodName + '\'' +
                ", price=" + price +
                ", available=" + available +
                ", preparationTime=" + preparationTime +
                '}';
    }
}