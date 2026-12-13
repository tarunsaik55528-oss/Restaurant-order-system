package com.restaurant.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Model class representing a Bill/Invoice generated for an order.
 * Demonstrates: Classes, Encapsulation, Methods, Objects
 */
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bill_id")
    private int billId;

    @Column(name = "order_id")
    private int orderId;

    @Column(name = "customer_id")
    private int customerId;

    @Column(name = "subtotal", precision = 10, scale = 2)
    private double subtotal;

    @Column(name = "tax_amount", precision = 10, scale = 2)
    private double taxAmount;

    @Column(name = "discount_amount", precision = 10, scale = 2)
    private double discountAmount;

    @Column(name = "grand_total", precision = 10, scale = 2)
    private double grandTotal;

    @Column(name = "tax_rate")
    private double taxRate;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Column(name = "payment_status", length = 20)
    private String paymentStatus;

    @Column(name = "bill_date", nullable = false, updatable = false)
    private LocalDateTime billDate;

    @Column(name = "served_by")
    private String servedBy; // Who generated the bill

    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BillItem> billItems = new ArrayList<>();

    // Default constructor
    public Bill() {
        this.billDate = LocalDateTime.now();
        this.taxRate = 0.18; // 18% GST by default
        this.discountAmount = 0.0;
    }

    // Parameterized constructor
    public Bill(int orderId, int customerId, double subtotal, double taxAmount,
                double discountAmount, double grandTotal, String paymentMethod) {
        this();
        this.orderId = orderId;
        this.customerId = customerId;
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.discountAmount = discountAmount;
        this.grandTotal = grandTotal;
        this.paymentMethod = paymentMethod;
    }

    // GETTERS (Encapsulation)
    public int getBillId() {
        return billId;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getGrandTotal() {
        return grandTotal;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public LocalDateTime getBillDate() {
        return billDate;
    }

    public String getBillDateFormatted() {
        return billDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }

    public List<BillItem> getBillItems() {
        return billItems;
    }

    public int getBillItemCount() {
        return billItems.size();
    }

    // SETTERS (Encapsulation with validation)
    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public void setSubtotal(double subtotal) {
        if (subtotal >= 0) {
            this.subtotal = subtotal;
        }
    }

    public void setTaxAmount(double taxAmount) {
        if (taxAmount >= 0) {
            this.taxAmount = taxAmount;
        }
    }

    public void setDiscountAmount(double discountAmount) {
        if (discountAmount >= 0 && discountAmount <= getSubtotal()) {
            this.discountAmount = discountAmount;
        }
    }

    public void setGrandTotal(double grandTotal) {
        if (grandTotal >= 0) {
            this.grandTotal = grandTotal;
        }
    }

    public void setTaxRate(double taxRate) {
        if (taxRate >= 0 && taxRate <= 1) {
            this.taxRate = taxRate;
        }
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setPaymentStatus(String paymentStatus) {
        String[] validStatuses = {"PENDING", "COMPLETED", "FAILED", "REFUNDED"};
        for (String vs : validStatuses) {
            if (vs.equals(paymentStatus)) {
                this.paymentStatus = paymentStatus;
                return;
            }
        }
        this.paymentStatus = "PENDING";
    }

    /**
     * Calculate subtotal from bill items.
     * Demonstrates: Methods with collection operations
     */
    public void calculateSubtotalFromItems() {
        double total = 0.0;
        for (BillItem item : billItems) {
            total += item.getSubtotal();
        }
        this.subtotal = total;
    }

    /**
     * Calculate tax based on subtotal and tax rate.
     * Demonstrates: Methods with business logic
     */
    public void calculateTax() {
        this.taxAmount = this.subtotal * this.taxRate;
    }

    /**
     * Calculate discount amount.
     * Demonstrates: Methods with conditional logic
     */
    public void calculateDiscount(double percentage) {
        if (percentage >= 0 && percentage <= 100) {
            this.discountAmount = this.subtotal * (percentage / 100);
            // Recalculate grand total
            this.grandTotal = this.subtotal - this.discountAmount + this.taxAmount;
        }
    }

    /**
     * Calculate grand total: subtotal + tax - discount.
     * Demonstrates: Methods with multi-step calculation
     */
    public void calculateGrandTotal() {
        this.grandTotal = this.subtotal + this.taxAmount - this.discountAmount;
    }

    /**
     * Add a bill item.
     * Demonstrates: Methods modifying collection state
     */
    public void addBillItem(BillItem item) {
        if (item != null) {
            this.billItems.add(item);
            // Recalculate subtotal
            calculateSubtotalFromItems();
            // Recalculate grand total
            calculateGrandTotal();
        }
    }

    /**
     * Get bill item by item ID.
     * Demonstrates: Methods searching array/list
     */
    public BillItem getBillItemById(int itemId) {
        for (BillItem item : billItems) {
            if (item.getBillItemId() == itemId) {
                return item;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "Bill{" +
                "billId=" + billId +
                ", orderId=" + orderId +
                ", customerId=" + customerId +
                ", subtotal=" + subtotal +
                ", taxAmount=" + taxAmount +
                ", discountAmount=" + discountAmount +
                ", grandTotal=" + grandTotal +
                ", taxRate=" + taxRate +
                ", paymentMethod=" + paymentMethod +
                ", paymentStatus=" + paymentStatus +
                ", billItemCount=" + getBillItemCount() +
                '}';
    }
}