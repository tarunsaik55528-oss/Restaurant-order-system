package com.restaurant.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model class representing a shopping cart.
 * Demonstrates: Classes, Encapsulation, Methods, Objects, Arrays
 */
public class Cart {

    private int cartId;
    private Customer customer;
    private CartItem[] items;
    private int itemCount;
    private double subtotal;
    private double tax;
    private double total;
    private LocalDateTime createdAt;

    // Default constructor
    public Cart() {
        this.items = new CartItem[50]; // Fixed-size array as required by syllabus
        this.itemCount = 0;
        this.subtotal = 0.0;
        this.tax = 0.0;
        this.total = 0.0;
        this.createdAt = LocalDateTime.now();
    }

    // Parameterized constructor
    public Cart(Customer customer) {
        this();
        this.customer = customer;
    }

    // GETTERS (Encapsulation)
    public int getCartId() {
        return cartId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public CartItem[] getItems() {
        return items;
    }

    public int getItemCount() {
        return itemCount;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getTax() {
        return tax;
    }

    public double getTotal() {
        return total;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // SETTERS (Encapsulation with validation)
    public void setCartId(int cartId) {
        this.cartId = cartId;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    /**
     * Add item to cart.
     * Demonstrates: Methods with array operations and business logic
     */
    public boolean addItem(FoodItem foodItem, int quantity) {
        if (foodItem == null) {
            return false;
        }

        if (!foodItem.isAvailable()) {
            return false; // Item not available
        }

        // Check if item already in cart
        for (int i = 0; i < items.length; i++) {
            if (items[i] != null && items[i].getFoodItem().getFoodId() == foodItem.getFoodId()) {
                // Update existing quantity
                int newQuantity = items[i].getQuantity() + quantity;
                if (items[i].updateQuantity(newQuantity)) {
                    calculateTotals();
                    return true;
                }
                return false;
            }
        }

        // Add new item to first available slot
        for (int i = 0; i < items.length; i++) {
            if (items[i] == null) {
                items[i] = new CartItem(foodItem, quantity, foodItem.getPrice());
                itemCount++;
                calculateTotals();
                return true;
            }
        }

        return false; // Cart is full
    }

    /**
     * Remove item from cart by food ID.
     * Demonstrates: Methods with array operations
     */
    public boolean removeItem(int foodId) {
        for (int i = 0; i < items.length; i++) {
            if (items[i] != null && items[i].getFoodItem().getFoodId() == foodId) {
                // Shift items to fill the gap (array operation)
                for (int j = i; j < items.length - 1; j++) {
                    items[j] = items[j + 1];
                }
                items[items.length - 1] = null;
                itemCount--;
                calculateTotals();
                return true;
            }
        }
        return false; // Item not found in cart
    }

    /**
     * Update quantity of item in cart.
     * Demonstrates: Methods with array search and update
     */
    public boolean updateQuantity(int foodId, int newQuantity) {
        for (int i = 0; i < items.length; i++) {
            if (items[i] != null && items[i].getFoodItem().getFoodId() == foodId) {
                if (items[i].updateQuantity(newQuantity)) {
                    calculateTotals();
                    return true;
                }
                return false;
            }
        }
        return false; // Item not found
    }

    /**
     * Calculate subtotal, tax, and total from cart items.
     * Demonstrates: Methods with array iteration and calculation
     */
    private void calculateTotals() {
        double subtotal = 0.0;
        int totalQuantity = 0;

        for (int i = 0; i < items.length; i++) {
            if (items[i] != null) {
                subtotal += items[i].getSubtotal();
                totalQuantity += items[i].getQuantity();
            }
        }

        this.subtotal = subtotal;
        this.tax = subtotal * 0.18; // 18% GST
        this.total = subtotal + this.tax;
        this.itemCount = totalQuantity;
    }

    /**
     * Get a cart item by food ID.
     * Demonstrates: Methods searching array
     */
    public CartItem getItemByFoodId(int foodId) {
        for (int i = 0; i < items.length; i++) {
            if (items[i] != null && items[i].getFoodItem().getFoodId() == foodId) {
                return items[i];
            }
        }
        return null;
    }

    /**
     * Clear the cart.
     * Demonstrates: Methods with array reset
     */
    public void clearCart() {
        for (int i = 0; i < items.length; i++) {
            items[i] = null;
        }
        itemCount = 0;
        subtotal = 0.0;
        tax = 0.0;
        total = 0.0;
    }

    /**
     * Get cart item at specific index.
     * Demonstrates: Array access method
     */
    public CartItem getItemAt(int index) {
        if (index >= 0 && index < items.length) {
            return items[index];
        }
        return null;
    }

    /**
     * Check if cart is empty.
     * Demonstrates: Method with boolean return
     */
    public boolean isEmpty() {
        return itemCount == 0;
    }

    /**
     * Get formatted total.
     * Demonstrates: Methods with formatting
     */
    public String getTotalFormatted() {
        return String.format("₹%.2f", total);
    }

    @Override
    public String toString() {
        return "Cart{" +
                "customer=" + (customer != null ? customer.getName() : "null") +
                ", itemCount=" + itemCount +
                ", subtotal=" + subtotal +
                ", tax=" + tax +
                ", total=" + total +
                ", cartCapacity=" + items.length +
                '}';
    }
}