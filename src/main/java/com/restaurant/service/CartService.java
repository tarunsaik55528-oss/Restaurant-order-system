package com.restaurant.service;

import com.restaurant.model.Cart;
import com.restaurant.model.FoodItem;
import java.util.List;

/**
 * Service class for Cart operations.
 * Demonstrates: Service layer pattern, separation of concerns,
 * Business logic encapsulation, tax calculation, and session coordination.
 * Acts as the intermediary between the Controller (Servlet) and Model layers.
 */
public class CartService {

    private static final double TAX_RATE = 0.05; // 5% tax rate

    private Cart cart;

    public CartService() {
        this.cart = new Cart();
    }

    public CartService(Cart cart) {
        this.cart = cart;
    }

    /**
     * Get the current cart.
     */
    public Cart getCart() {
        return cart;
    }

    /**
     * Add a food item to the cart.
     * Demonstrates: Cart business rules - validate before adding
     */
    public boolean addItem(FoodItem foodItem) {
        if (foodItem == null) {
            System.err.println("CartService error: Cannot add null food item");
            return false;
        }

        // Business rule: food item must be orderable (active AND available)
        if (!foodItem.isOrderable()) {
            System.err.println("CartService error: Cannot add item - not orderable (active=" + foodItem.isActive() + ", available=" + foodItem.isAvailable() + ")");
            return false;
        }

        // Business rule: cart can hold max 50 items
        if (cart.getItemCount() >= 50) {
            System.err.println("CartService error: Cart is full (max 50 items)");
            return false;
        }

        // Business rule: quantity must be at least 1
        boolean added = cart.addItem(foodItem, 1);
        if (added) {
            System.out.println("CartService: Added " + foodItem.getFoodName() + " to cart");
        }
        return added;
    }

    /**
     * Remove a food item from the cart.
     * Demonstrates: Cart removal business logic
     */
    public boolean removeItem(FoodItem foodItem) {
        if (foodItem == null) {
            return false;
        }
        boolean removed = cart.removeItem(foodItem.getFoodId());
        if (removed) {
            System.out.println("CartService: Removed " + foodItem.getFoodName() + " from cart");
        }
        return removed;
    }

    /**
     * Update the quantity of a food item in the cart.
     * Demonstrates: Cart quantity update with validation
     */
    public boolean updateQuantity(FoodItem foodItem, int quantity) {
        if (foodItem == null) {
            return false;
        }
        if (quantity < 1 || quantity > 10) {
            System.err.println("CartService error: Invalid quantity " + quantity + " (must be 1-10)");
            return false;
        }
        boolean updated = cart.updateQuantity(foodItem.getFoodId(), quantity);
        if (updated) {
            System.out.println("CartService: Updated " + foodItem.getFoodName() + " quantity to " + quantity);
        }
        return updated;
    }

    /**
     * Clear the entire cart.
     * Demonstrates: Cart clearance business logic
     */
    public void clearCart() {
        cart.clearCart();
        System.out.println("CartService: Cart cleared");
    }

    /**
     * Calculate subtotal of all items in the cart.
     * Demonstrates: Calculation with database-backed price
     */
    public double calculateSubtotal() {
        return cart.getSubtotal();
    }

    /**
     * Calculate tax on subtotal.
     * Demonstrates: Centralized tax calculation
     */
    public double calculateTax() {
        return cart.getTax();
    }

    /**
     * Calculate grand total (subtotal + tax).
     * Demonstrates: Total calculation with tax
     */
    public double calculateGrandTotal() {
        return cart.getTotal();
    }

    /**
     * Get the number of items in the cart.
     */
    public int getItemCount() {
        return cart.getItemCount();
    }

    /**
     * Check if the cart is empty.
     */
    public boolean isEmpty() {
        return cart.isEmpty();
    }

    /**
     * Get tax rate used for calculations.
     */
    public double getTaxRate() {
        return TAX_RATE;
    }

    @Override
    public String toString() {
        return "CartService{taxRate=" + TAX_RATE + ", itemCount=" + getItemCount()
                + ", subtotal=" + String.format("₹%.2f", calculateSubtotal())
                + ", tax=" + String.format("₹%.2f", calculateTax())
                + ", grandTotal=" + String.format("₹%.2f", calculateGrandTotal()) + "}";
    }
}