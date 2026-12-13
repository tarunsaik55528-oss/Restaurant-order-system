package com.restaurant.model;

import jakarta.persistence.*;

@Entity
public class OrderItem {

    private int orderItemId;
    private int orderId;
    private int foodItemId;
    private String foodName;  // Snapshot of food name at order time (for historical pricing - preserved even if menu name changes)
    private int quantity;
    private double unitPrice;  // Price at time of order (from database, never client-supplied)
    private double totalPrice; // unitPrice * quantity, calculated at order time

    @ManyToOne
    @JoinColumn(name = "food_id")
    private FoodItem foodItem;  // Reference to the food item for database relationships

    private String specialInstructions;  // Special instructions for this order item

    public OrderItem() {
        this.foodItemId = -1;
        this.quantity = 0;
        this.unitPrice = 0.0;
        this.totalPrice = 0.0;
        this.specialInstructions = "";
    }

    /**
     * Full constructor for an order item.
     *
     * @param orderId       The order ID this item belongs to
     * @param foodItemId    The food item ID from the food_items table
     * @param foodName      Snapshot of the food name (preserved even if food name changes later)
     * @param quantity      The quantity ordered
     * @param unitPrice     The unit price at time of order (from database)
     */
    public OrderItem(int orderId, int foodItemId, String foodName, int quantity, double unitPrice) {
        this();
        this.orderId = orderId;
        this.foodItemId = foodItemId;
        this.foodName = foodName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = calculateTotalPrice();
    }

    // GETTERS (Encapsulation - read access)

    public int getOrderItemId() {
        return orderItemId;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getFoodItemId() {
        return foodItemId;
    }

    public String getFoodName() {
        return foodName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public double getSubtotal() {
        return totalPrice;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    // SETTERS (Encapsulation - write access with validation)

    public void setOrderItemId(int orderItemId) {
        this.orderItemId = orderItemId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public void setFoodItemId(int foodItemId) {
        this.foodItemId = foodItemId;
    }

    /**
     * Set food name snapshot. This is preserved at order time for historical accuracy.
     * Even if the menu item's name changes later, old orders display the original name.
     */
    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public void setQuantity(int quantity) {
        if (quantity > 0) {
            this.quantity = quantity;
            this.totalPrice = calculateTotalPrice();
        }
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
        this.totalPrice = calculateTotalPrice();
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    /**
     * Calculate total price as unitPrice * quantity.
     * This ensures totalPrice is always consistent with unitPrice and quantity.
     * Rounded to 2 decimal places for financial accuracy.
     *
     * @return The calculated total price
     */
    public double calculateTotalPrice() {
        double total = Math.round(unitPrice * quantity * 100.0) / 100.0;
        this.totalPrice = total;
        return total;
    }

    /**
     * Get the total price for this order item.
     * Convenience method that delegates to calculateTotalPrice().
     *
     * @return The total price (unitPrice * quantity)
     */
    public double getTotalPriceCalculated() {
        return calculateTotalPrice();
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "orderItemId=" + orderItemId +
                ", orderId=" + orderId +
                ", foodItemId=" + foodItemId +
                ", foodName='" + foodName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalPrice=" + totalPrice +
                '}';
    }
}