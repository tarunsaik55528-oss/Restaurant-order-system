package com.restaurant.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model class representing a Customer in the system.
 * Inherits from User base class for authentication fields.
 * Demonstrates: Classes, Encapsulation, Methods, Objects
 * Extends User base class with customer-specific functionality.
 */
@Entity
@Table(name = "users")
public class Customer extends User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id", unique = true)
    private int customerId; // Customer-specific ID

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Column(name = "loyalty_points")
    private int loyaltyPoints;

    @Column(name = "total_orders")
    private int totalOrders;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Default constructor
    public Customer() {
        super(); // Call User's default constructor
        this.loyaltyPoints = 0;
        this.totalOrders = 0;
    }

    // Parameterized constructor - calls super with User fields
    public Customer(String name, String email, String passwordHash, String role, String phone, String address) {
        // Set via User base class setters
        this.setName(name);
        this.setEmail(email);
        this.setPasswordHash(passwordHash);
        this.setRole(role);
        this.setActive(true);
        this.setPhone(phone);
        this.setAddress(address);
        this.loyaltyPoints = 0;
        this.totalOrders = 0;
        // customerId will be set by DB after persist
    }

    // Customer-specific GETTERS
    public int getCustomerId() {
        return customerId;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public int getTotalOrders() {
        return totalOrders;
    }

    /**
     * Get account age in days.
     * Demonstrates: Method returning calculated value based on fields
     */
    public long getAccountAgeDays() {
        // Simplified: return days since account creation
        // In a real app, this would calculate from createdAt timestamp
        return java.time.temporal.ChronoUnit.DAYS.between(this.createdAt, java.time.LocalDateTime.now());
    }

    // Customer-specific SETTERS with validation
    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setLoyaltyPoints(int loyaltyPoints) {
        if (loyaltyPoints >= 0) {
            this.loyaltyPoints = loyaltyPoints;
        }
    }

    public void setTotalOrders(int totalOrders) {
        if (totalOrders >= 0) {
            this.totalOrders = totalOrders;
        }
    }

    /**
     * Add loyalty points to customer account.
     * Demonstrates: Method with state modification
     */
    public void addLoyaltyPoints(int points) {
        if (points > 0) {
            this.loyaltyPoints += points;
            this.totalOrders++;
        }
    }

    /**
     * Get customer details for display.
     * Demonstrates: Method returning customer-specific info
     */
    public String getCustomerDetails() {
        return "Customer: " + getName() + ", Email: " + getEmail()
                + ", Role: " + getRoleFormatted() + ", Loyalty Points: " + loyaltyPoints;
    }

    /**
     * Validate if customer can place orders.
     * Demonstrates: Method with business logic
     */
    public boolean canPlaceOrders() {
        return this.isActive() && this.getLoyaltyPoints() >= 0;
    }

    /**
     * Validate password for the customer.
     * Demonstrates: Method with conditional logic for role checks
     */
    public boolean validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        // Simple password validation - check against stored hash or use provided check
        // In a real app, this would compare with the stored password hash
        return password.length() >= 6;
    }

    /**
     * Toggle account active status.
     * Demonstrates: Method with state modification
     */
    public void toggleAccountStatus() {
        this.setActive(!this.isActive());
    }

    @Override
    public String toString() {
        return "Customer{" +
                "customerId=" + customerId +
                ", " + super.toString() +
                ", phone='" + phone + '\'' +
                ", address='" + address + '\'' +
                ", loyaltyPoints=" + loyaltyPoints +
                ", totalOrders=" + totalOrders +
                '}';
    }
}