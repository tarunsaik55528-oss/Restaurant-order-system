package com.restaurant.model;

import java.time.LocalDateTime;

/**
 * Model class representing an item in the shopping cart.
 * Demonstrates: Classes, Encapsulation, Methods, Objects
 */
public class CartItem {

    private int cartItemId;
    private FoodItem foodItem;
    private int quantity;
    private double unitPrice;
    private double subtotal;
    private LocalDateTime addedAt;

    // Default constructor
    public CartItem() {
        this.addedAt = LocalDateTime.now();
    }

    // Parameterized constructor
    public CartItem(FoodItem foodItem, int quantity, double unitPrice) {
        this();
        this.foodItem = foodItem;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = unitPrice * quantity;
    }

    // GETTERS (Encapsulation)
    public int getCartItemId() {
        return cartItemId;
    }

    public FoodItem getFoodItem() {
        return foodItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    // SETTERS (Encapsulation with validation)
    public void setFoodItem(FoodItem foodItem) {
        this.foodItem = foodItem;
    }

    /**
     * Validates and sets quantity. Ensures quantity > 0.
     */
    public void setQuantity(int quantity) {
        if (quantity > 0) {
            this.quantity = quantity;
            this.subtotal = this.unitPrice * this.quantity;
        } else {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice >= 0) {
            this.unitPrice = unitPrice;
            this.subtotal = this.unitPrice * this.quantity;
        }
    }

    public void setSubtotal(double subtotal) {
        if (subtotal >= 0) {
            this.subtotal = subtotal;
        }
    }

    /**
     * Update quantity and recalculate subtotal.
     * Demonstrates: Methods with side effects
     */
    public boolean updateQuantity(int newQuantity) {
        if (newQuantity > 0) {
            this.quantity = newQuantity;
            this.subtotal = this.unitPrice * this.quantity;
            return true;
        }
        return false;
    }

    /**
     * Get formatted subtotal.
     * Demonstrates: Methods with formatting
     */
    public String getSubtotalFormatted() {
        return String.format("₹%.2f", subtotal);
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "foodItem=" + foodItem +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", subtotal=" + subtotal +
                '}';
    }
}