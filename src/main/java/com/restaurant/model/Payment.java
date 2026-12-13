package com.restaurant.model;

import java.time.LocalDateTime;

/**
 * Model class representing a Payment record.
 * Demonstrates: Classes, Encapsulation, Methods, Objects
 */
public class Payment {

    private int paymentId;
    private int orderId;
    private double amount;
    private String paymentMethod;
    private String paymentStatus;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
    private String transactionId;

    // Default constructor
    public Payment() {
        this.paidAt = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
        this.paymentStatus = "PENDING";
    }

    // Parameterized constructor
    public Payment(int orderId, double amount, String paymentMethod) {
        this();
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }

    // GETTERS (Encapsulation)
    public int getPaymentId() {
        return paymentId;
    }

    public int getOrderId() {
        return orderId;
    }

    public double getAmount() {
        return amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public String getTransactionId() {
        return transactionId;
    }

    // SETTERS (Encapsulation with validation)
    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    /**
     * Validates and sets the amount. Ensures amount > 0.
     */
    public void setAmount(double amount) {
        if (amount > 0) {
            this.amount = amount;
        } else {
            throw new IllegalArgumentException("Payment amount must be greater than 0");
        }
    }

    public void setPaymentMethod(String paymentMethod) {
        String[] validMethods = {"CASH", "CARD", "UPI", "NETBANKING"};
        boolean valid = false;
        for (String vm : validMethods) {
            if (vm.equalsIgnoreCase(paymentMethod)) {
                valid = true;
                break;
            }
        }
        if (valid && paymentMethod != null) {
            this.paymentMethod = paymentMethod;
        }
    }

    public void setPaymentStatus(String paymentStatus) {
        String[] validStatuses = {"PENDING", "COMPLETED", "FAILED", "REFUNDED"};
        for (String vs : validStatuses) {
            if (vs.equalsIgnoreCase(paymentStatus)) {
                this.paymentStatus = vs;
                return;
            }
        }
        this.paymentStatus = "PENDING";
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Mark payment as completed.
     * Demonstrates: Methods with state modification
     */
    public void markAsCompleted() {
        this.paymentStatus = "COMPLETED";
        this.paidAt = LocalDateTime.now();
    }

    /**
     * Mark payment as failed.
     * Demonstrates: Methods with error handling
     */
    public void markAsFailed(String reason) {
        this.paymentStatus = "FAILED";
    }

    /**
     * Get formatted amount.
     * Demonstrates: Methods with formatting
     */
    public String getAmountFormatted() {
        return String.format("₹%.2f", amount);
    }

    @Override
    public String toString() {
        return "Payment{" +
                "paymentId=" + paymentId +
                ", orderId=" + orderId +
                ", amount=" + amount +
                ", paymentMethod=" + paymentMethod +
                ", paymentStatus=" + paymentStatus +
                ", paidAt=" + paidAt +
                '}';
    }
}