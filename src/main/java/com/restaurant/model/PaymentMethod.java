package com.restaurant.model;

/**
 * Enum representing payment methods available to customers.
 * Demonstrates: Encapsulation, constant values.
 */
public enum PaymentMethod {
    CASH("Cash on Delivery", "Pay when delivery is completed"),
    UPI("UPI", "Pay using UPI/PhonePe/Google Pay"),
    CARD("Card", "Pay using Credit/Debit Card"),
    NETBANKING("Net Banking", "Pay using Internet Banking");

    private final String displayName;
    private final String description;

    PaymentMethod(String displayName, String description) {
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
        return displayName;
    }
}