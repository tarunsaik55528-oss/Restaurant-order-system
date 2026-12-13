package com.restaurant.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model class representing an Order placed by a customer.
 * Demonstrates: Classes, Encapsulation, Methods, Objects
 * Also shows: Arrays will be demonstrated in service layer
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id", unique = true)
    private int orderId;

    @Column(name = "user_id", nullable = false)
    private int userId;

    @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
    private double subtotal;

    @Column(name = "tax_amount", nullable = false, precision = 10, scale = 2)
    private double taxAmount;

    @Column(name = "discount_amount", precision = 10, scale = 2)
    private double discountAmount;

    @Column(name = "delivery_fee", precision = 10, scale = 2)
    private double deliveryFee;

    @Column(name = "grand_total", nullable = false, precision = 10, scale = 2)
    private double grandTotal;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private double totalAmount;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "priority", nullable = false)
    private String priority;

    @Column(name = "estimated_time")
    private int estimatedTime;

    @Column(name = "order_time", nullable = false, updatable = false)
    private LocalDateTime orderTime;

    @Column(name = "confirmed_time")
    private LocalDateTime confirmedTime;

    @Column(name = "completed_time")
    private LocalDateTime completedTime;

    @Column(name = "cancel_reason")
    private String cancelReason;

    @Column(name = "delivery_city")
    private String deliveryCity;

    @Column(name = "delivery_pincode")
    private String deliveryPincode;

    // Payment status tracking
    private boolean paid = false;

    // Special instructions for the order
    private String specialInstructions = "";

    // Customer name for API compatibility (set from servlet parameters)
    private String customerName;

    // Customer phone for API compatibility (set from servlet parameters)
    private String customerPhone;

    // Delivery address for API compatibility (set from servlet parameters)
    private String deliveryAddress;

    // Bidirectional relationship with order items
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems = new ArrayList<>();

    // Relationship with customer
    @ManyToOne
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private Customer customer;

    // Default constructor
    public Order() {
        this.orderTime = LocalDateTime.now();
        this.status = "PENDING";
        this.priority = "NORMAL";
        this.estimatedTime = 0;
    }

    // Parameterized constructor
    public Order(int userId, double totalAmount, String priority) {
        this();
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.priority = priority;
    }

    // GETTERS (Encapsulation)
    public int getOrderId() {
        return orderId;
    }

    public int getUserId() {
        return userId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setEstimatedTime(int estimatedTime) {
        this.estimatedTime = estimatedTime;
    }

    public double getTotalAmount() { return totalAmount; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }

    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }

    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }

    public double getGrandTotal() { return grandTotal; }
    public void setGrandTotal(double grandTotal) { this.grandTotal = grandTotal; }

    public String getStatus() {
        return status;
    }

    public String getPriority() {
        return priority;
    }

    public int getEstimatedTime() {
        return estimatedTime;
    }

    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    public LocalDateTime getConfirmedTime() {
        return confirmedTime;
    }

    public LocalDateTime getCompletedTime() {
        return completedTime;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public String getDeliveryCity() {
        return deliveryCity;
    }

    public void setDeliveryCity(String deliveryCity) {
        this.deliveryCity = deliveryCity;
    }

    public String getDeliveryPincode() {
        return deliveryPincode;
    }

    public void setDeliveryPincode(String deliveryPincode) {
        this.deliveryPincode = deliveryPincode;
    }

    /**
     * Get the customer name for this order.
     * Returns name from customer object, or the stored value if customer is null.
     */
    public String getCustomerName() {
        if (customer != null) {
            return customer.getName();
        }
        if (customerName != null) {
            return customerName;
        }
        return "";
    }

    public String getCustomerPhone() {
        if (customer != null) {
            return customer.getPhone();
        }
        return "";
    }

    /**
     * Check if this order belongs to a high-priority customer.
     * Default implementation returns false; can be overridden for real customer tier logic.
     */
    public boolean isHighPriorityCustomer() {
        return false;
    }

    public String getCustomerPhoneFull() {
        if (customer != null) {
            return customer.getPhone();
        }
        return customerPhone != null ? customerPhone : "";
    }

    /**
     * Get the delivery address for this order.
     * Returns address from customer object, or the stored value if customer is null.
     */
    public String getDeliveryAddress() {
        if (customer != null) {
            return customer.getAddress();
        }
        return "";
    }

    /**
     * Get the full delivery address for this order.
     * Returns address from customer object, or the stored value if customer is null.
     */
    public String getDeliveryAddressFull() {
        if (customer != null) {
            return customer.getAddress();
        }
        return deliveryAddress != null ? deliveryAddress : "";
    }

    // Payment status
    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    // Special instructions
    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    // Admin-facing order status getter (returns String)
    public String getOrderStatus() {
        return status;
    }

    // Admin-facing order time formatted getter
    public String getOrderTimeFormatted() {
        if (orderTime != null) {
            return orderTime.toString();
        }
        return "";
    }

    public List<OrderItem> getOrderItems() {
        return orderItems; // Returns copy in real app, or defensive copy
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setOrderItems(java.util.List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }

    // SETTERS (Encapsulation with validation)
    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setTotalAmount(double totalAmount) {
        if (totalAmount >= 0) {
            this.totalAmount = totalAmount;
        }
    }

    /**
     * Update order status with validation.
     * Demonstrates: Methods with business logic and state transitions
     */
    public boolean updateStatus(String newStatus) {
        // Valid status transitions
        String[] validStatuses = {"PENDING", "CONFIRMED", "PREPARING", "READY", "COMPLETED", "CANCELLED"};
        boolean validTransition = false;

        // Check if transition is valid
        for (String validStatus : validStatuses) {
            if (validStatus.equals(newStatus)) {
                validTransition = true;
                break;
            }
        }

        if (!validTransition) {
            return false;
        }

        // Prevent invalid transitions
        if (this.status.equals("COMPLETED") && !newStatus.equals("COMPLETED")) {
            return false; // Cannot un-complete an order
        }

        if (this.status.equals("CANCELLED") && !newStatus.equals("CANCELLED")) {
            return false; // Cannot resume a cancelled order
        }

        // Update status
        this.status = newStatus;

        // Set timestamps based on status
        LocalDateTime now = LocalDateTime.now();
        if (newStatus.equals("CONFIRMED") && this.status.equals("PENDING")) {
            this.confirmedTime = now;
        } else if (newStatus.equals("COMPLETED") && this.status.equals("READY")) {
            this.completedTime = now;
        }

        return true;
    }

    /**
     * Calculate order total from order items.
     * Demonstrates: Methods with calculation logic
     */
    public void calculateTotalFromItems() {
        double total = 0.0;
        for (OrderItem item : orderItems) {
            total += item.getTotalPrice();
        }
        this.totalAmount = total;
    }

    /**
     * Add an order item to the order.
     * Demonstrates: Methods modifying collection state
     */
    public void addOrderItem(OrderItem item) {
        if (item != null) {
            this.orderItems.add(item);
            // Recalculate total
            calculateTotalFromItems();
        }
    }

    /**
     * Remove an order item by food ID.
     * Demonstrates: Methods with array/list operations
     */
    public boolean removeOrderItem(int foodId) {
        return orderItems.removeIf(item -> item.getFoodItemId() == foodId);
    }

    /**
     * Get the number of items in the order.
     * Demonstrates: Methods returning array/list size
     */
    public int getItemCount() {
        return orderItems.size();
    }

    /**
     * Get a specific order item by food ID.
     * Demonstrates: Methods searching array/list
     */
    public OrderItem getOrderItemByFoodId(int foodId) {
        for (OrderItem item : orderItems) {
            if (item.getFoodItemId() == foodId) {
                return item;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", userId=" + userId +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                ", priority='" + priority + '\'' +
                ", itemCount=" + getItemCount() +
                '}';
    }

    /**
     * Set the customer name for this order.
     * Used when setting order details from servlet parameters.
     */
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    /**
     * Set the customer phone for this order.
     * Used when setting order details from servlet parameters.
     */
    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    /**
     * Set the delivery address for this order.
     * Used when setting order details from servlet parameters.
     */
    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }
}