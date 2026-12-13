package com.restaurant.model;

import java.math.BigDecimal;

/**
 * Demonstration class showing all five required Java OOP concepts
 * in one place, for college viva voce preparation.
 *
 * Concepts demonstrated:
 * 1. Classes - FoodItem, Customer, Order are defined and used
 * 2. Objects - Actual object creation and usage
 * 3. Methods - Various methods called on objects
 * 4. Arrays - Array usage with FoodItem and Order
 * 5. Encapsulation - Private fields with public getters/setters
 */
public class OOPConceptDemo {

    public static void main(String[] args) {
        System.out.println("=== Java OOP Concepts Demo for Restaurant Management System ===\n");

        // ==========================================
        // 1. CLASS demonstration
        // ==========================================
        System.out.println("1. CLASS: FoodItem is a class representing a menu item");
        FoodItem food = new FoodItem(1, "Paneer Tikka", "Grilled cottage cheese with spices", 220.0, 20, true, false, true, false, 320, "paneer-tikka.jpg");
        System.out.println("   Created FoodItem object: " + food.getFoodName());

        // ==========================================
        // 2. OBJECT demonstration
        // ==========================================
        System.out.println("\n2. OBJECT: Creating and using objects");
        Customer customer = new Customer("John Doe", "john@example.com", "hashed_password_123", "CUSTOMER", "555-123-4567", "123 Main Street");
        System.out.println("   Created Customer object: " + customer.getName());
        System.out.println("   Customer email: " + customer.getEmail());
        System.out.println("   Account age (days): " + customer.getAccountAgeDays());

        Order order = new Order(1, 0.0, "NORMAL");
        System.out.println("   Created Order object: Order ID " + order.getOrderId());

        Ingredient ingredient = new Ingredient();
        ingredient.setIngredientName("Rice");
        ingredient.setCurrentStock(BigDecimal.valueOf(50.0));
        ingredient.setUnit(IngredientUnit.KG);
        ingredient.setUnitPrice(BigDecimal.valueOf(10.0));
        ingredient.setMinimumStock(BigDecimal.valueOf(50.0));
        ingredient.setPerishable(true);
        ingredient.setSupplier("Local Supplier");
        System.out.println("   Created Ingredient object: " + ingredient.getIngredientName());

        // ==========================================
        // 3. METHODS demonstration
        // ==========================================
        System.out.println("\n3. METHODS: Calling methods on objects");

        // FoodItem methods
        double totalPrice = food.calculateTotalPrice(3);
        System.out.println("   FoodItem.calculateTotalPrice(3) = ₹" + totalPrice);

        boolean isAvailable = food.checkAvailability();
        System.out.println("   FoodItem.checkAvailability() = " + isAvailable);

        food.toggleAvailability();
        System.out.println("   After toggleAvailability, available = " + food.isAvailable());

        String priceFormatted = food.getPriceFormatted();
        System.out.println("   FoodItem.getPriceFormatted() = " + priceFormatted);

        // Customer methods
        boolean passwordValid = customer.validatePassword("password123");
        System.out.println("   Customer.validatePassword('password123') = " + passwordValid);

        customer.toggleAccountStatus();
        System.out.println("   After toggleAccountStatus, isActive = " + customer.isActive());

        // Order methods
        // order.addStatus("CONFIRMED"); // Method addStatus does not exist - use updateStatus instead
        boolean statusUpdated = order.updateStatus("CONFIRMED");
        System.out.println("   Order.updateStatus('CONFIRMED') = " + statusUpdated);

        order.calculateTotalFromItems();
        System.out.println("   Order.calculateTotalFromItems() completed");

        // Ingredient methods
        boolean lowStock = ingredient.isLowStock();
        System.out.println("   Ingredient.isLowStock() = " + lowStock);

        // Ingredient uses BigDecimal for quantity, not double
        ingredient.deductQuantity(20.0);
        System.out.println("   After deductQuantity(20), quantity = " + ingredient.getCurrentStock());

        ingredient.addStock(10.0);
        System.out.println("   After addStock(10), quantity = " + ingredient.getCurrentStock());

        // Bill methods
        Bill bill = new Bill(1, 1, 0.0, 0.0, 0.0, 0.0, "CASH");
        bill.setSubtotal(500.0);
        bill.calculateTax();
        bill.calculateGrandTotal();
        System.out.println("   Bill.calculateTax() and calculateGrandTotal() completed");
        System.out.println("   Bill grand total: ₹" + bill.getGrandTotal());

        // ==========================================
        // 4. ARRAYS demonstration
        // ==========================================
        System.out.println("\n4. ARRAYS: Using Java arrays");

        // Create an array of FoodItem objects
        FoodItem[] menu = new FoodItem[5];
        System.out.println("   Created FoodItem[] menu array with size: " + menu.length);

        // Populate the array with FoodItem objects
        menu[0] = new FoodItem(1, "Spring Rolls", "Crispy vegetable spring rolls", 120.0, 15, true, false, false, false, 180, "spring-rolls.jpg");
        menu[1] = new FoodItem(2, "Butter Chicken", "Chicken in creamy sauce", 380.0, 30, true, false, false, false, 450, "butter-chicken.jpg");
        menu[2] = new FoodItem(3, "Veg Fried Rice", "Stir-fried rice with vegetables", 200.0, 20, true, true, false, true, 350, "veg-fried-rice.jpg");
        menu[3] = new FoodItem(4, "Gulab Jamun", "Traditional Indian sweet", 120.0, 5, true, true, false, true, 280, "gulab-jamun.jpg");
        menu[4] = new FoodItem(7, "Cold Coffee", "Refreshing cold coffee", 80.0, 5, true, true, false, true, 120, "cold-coffee.jpg");

        System.out.println("   Populated menu array with " + menu.length + " food items");

        // Search the array for a specific item
        String searchName = "Butter Chicken";
        FoodItem foundItem = null;
        for (FoodItem item : menu) {
            if (item != null && item.getFoodName() != null && item.getFoodName().equals(searchName)) {
                foundItem = item;
                break;
            }
        }

        if (foundItem != null) {
            System.out.println("   Found '" + searchName + "' in menu: Price ₹" + foundItem.getPriceFormatted());
        } else {
            System.out.println("   '" + searchName + "' not found in menu");
        }

        // Another array operation: count available items
        int availableCount = 0;
        for (FoodItem item : menu) {
            if (item != null && item.isAvailable()) {
                availableCount++;
            }
        }
        System.out.println("   Available items in menu: " + availableCount + " out of " + menu.length);

        // Order array demonstration
        Order[] orders = new Order[3];
        orders[0] = new Order(1, 250.0, "NORMAL");
        orders[1] = new Order(2, 450.0, "HIGH");
        orders[2] = new Order(3, 180.0, "URGENT");

        System.out.println("   Created Order[] orders array with " + orders.length + " orders");
        for (Order ord : orders) {
            System.out.println("   - Order ID " + ord.getOrderId() + " - ₹" + ord.getTotalAmount() + " - " + ord.getPriority());
        }

        // ==========================================
        // 5. ENCAPSULATION demonstration
        // ==========================================
        System.out.println("\n5. ENCAPSULATION: Private fields with getters and setters");

        // FoodItem encapsulation
        System.out.println("   FoodItem encapsulation example:");
        food.setFoodName("Butter Chicken Updated");
        System.out.println("   After setFoodName('Butter Chicken Updated'): " + food.getFoodName());

        try {
            food.setPrice(-100); // Should fail - negative price
            System.out.println("   ERROR: Price should not have been set to negative");
        } catch (IllegalArgumentException e) {
            System.out.println("   Correctly prevented negative price: " + e.getMessage());
        }

        food.setPrice(350.0);
        System.out.println("   After setPrice(350.0): " + food.getPriceFormatted());

        // Customer encapsulation
        System.out.println("\n   Customer encapsulation example:");
        customer.setEmail("newemail@example.com");
        System.out.println("   After setEmail: " + customer.getEmail());

        try {
            customer.setEmail("invalid"); // Invalid format
            System.out.println("   WARNING: Email validation not enforced in setter");
        } catch (Exception e) {
            System.out.println("   Email validation: " + e.getMessage());
        }

        // Order encapsulation
        System.out.println("\n   Order encapsulation example:");
        order.setTotalAmount(500.0);
        System.out.println("   After setTotalAmount(500.0): ₹" + order.getTotalAmount());

        try {
            order.setTotalAmount(-50); // Should fail
        } catch (IllegalArgumentException e) {
            System.out.println("   Correctly prevented negative total: " + e.getMessage());
        }

        // Ingredient encapsulation
        System.out.println("\n   Ingredient encapsulation example:");
        ingredient.setQuantity(75.0);
        System.out.println("   After setQuantity(75.0): " + ingredient.getQuantityFormatted());

        try {
            ingredient.setQuantity(-10); // Should fail
        } catch (IllegalArgumentException e) {
            System.out.println("   Correctly prevented negative quantity: " + e.getMessage());
        }

        // Demonstrate isLowStock method using encapsulation
        boolean lowStockCheck = ingredient.isLowStock();
        System.out.println("   isLowStock() returns: " + lowStockCheck + " (quantity " + ingredient.getQuantity() + " vs min " + ingredient.getMinimumStock() + ")");

        System.out.println("\n=== End of OOP Concepts Demo ===");
        System.out.println("All five concepts (Classes, Objects, Methods, Arrays, Encapsulation)");
        System.out.println("have been demonstrated successfully in this class.");
    }
}