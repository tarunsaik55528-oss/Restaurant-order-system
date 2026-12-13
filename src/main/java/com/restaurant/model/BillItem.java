package com.restaurant.model;

/**
 * Model class representing a Bill Item (individual item within a Bill).
 * Demonstrates: Classes, Encapsulation, Methods, Objects
 * Each Bill can have multiple BillItems representing the ordered items.
 */
public class BillItem {

    private int billItemId;
    private int billId;
    private int foodItemId;
    private String foodName;
    private double price;
    private int quantity;
    private double subtotal;

    // Default constructor
    public BillItem() {
        this.billItemId = 0;
        this.foodItemId = 0;
        this.quantity = 1;
        this.price = 0.0;
        this.subtotal = 0.0;
    }

    // Parameterized constructor
    public BillItem(int foodItemId, String foodName, double price, int quantity) {
        this.foodItemId = foodItemId;
        this.foodName = foodName;
        this.price = price;
        this.quantity = quantity;
        this.subtotal = price * quantity;
    }

    // GETTERS (Encapsulation - read access)
    public int getBillItemId() {
        return billItemId;
    }

    public int getFoodItemId() {
        return foodItemId;
    }

    public String getFoodName() {
        return foodName;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getSubtotal() {
        return subtotal;
    }

    // SETTERS (Encapsulation with validation)
    public void setBillItemId(int billItemId) {
        this.billItemId = billItemId;
    }

    public void setFoodItemId(int foodItemId) {
        this.foodItemId = foodItemId;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setQuantity(int quantity) {
        if (quantity > 0) {
            this.quantity = quantity;
            this.subtotal = this.price * this.quantity;
        }
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    /**
     * Calculate the subtotal based on price and quantity.
     * Demonstrates: Method with business logic
     */
    public void calculateSubtotal() {
        this.subtotal = this.price * this.quantity;
    }

    @Override
    public String toString() {
        return "BillItem{" +
                "billItemId=" + billItemId +
                ", foodItemId=" + foodItemId +
                ", foodName='" + foodName + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", subtotal=" + subtotal +
                '}';
    }
}