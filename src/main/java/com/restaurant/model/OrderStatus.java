package com.restaurant.model;

/**
 * Enum representing valid order statuses and their allowed transitions.
 * Demonstrates: Encapsulation, controlled access, business logic in enums.
 */
public enum OrderStatus {
    PENDING("Order Placed", "Order has been placed but not yet confirmed"),
    CONFIRMED("Confirmed", "Order has been confirmed by restaurant"),
    PREPARING("Preparing", "Restaurant is preparing the order"),
    READY("Ready", "Order is ready for delivery"),
    OUT_FOR_DELIVERY("Out for Delivery", "Order is with the delivery agent"),
    COMPLETED("Completed", "Order has been delivered and accepted"),
    CANCELLED("Cancelled", "Order has been cancelled");

    private final String displayName;
    private final String description;

    OrderStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if this status allows cancellation.
     * Only PENDING and CONFIRMED orders can be cancelled.
     */
    public boolean allowsCancellation() {
        return this == PENDING || this == CONFIRMED;
    }

    /**
     * Check if this status is a terminal state.
     * COMPLETED and CANCELLED are terminal states.
     */
    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED;
    }

    /**
     * Get the next valid status in the order flow.
     * Returns null if no valid transition from this status.
     */
    public OrderStatus getNextStatus() {
        return switch (this) {
            case PENDING -> OrderStatus.CONFIRMED;
            case CONFIRMED -> OrderStatus.PREPARING;
            case PREPARING -> OrderStatus.READY;
            case READY -> OrderStatus.OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY -> OrderStatus.COMPLETED;
            case COMPLETED, CANCELLED -> null;
        };
    }

    /**
     * Get the previous valid status in the order flow.
     * Returns null if no valid previous status.
     */
    public OrderStatus getPreviousStatus() {
        return switch (this) {
            case PENDING -> null;
            case CONFIRMED -> OrderStatus.PENDING;
            case PREPARING -> OrderStatus.CONFIRMED;
            case READY -> OrderStatus.PREPARING;
            case OUT_FOR_DELIVERY -> OrderStatus.READY;
            case COMPLETED -> OrderStatus.OUT_FOR_DELIVERY;
            case CANCELLED -> OrderStatus.PENDING; // Can revert to pending in some cases
        };
    }

    @Override
    public String toString() {
        return displayName;
    }
}