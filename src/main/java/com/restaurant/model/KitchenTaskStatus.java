package com.restaurant.model;

/**
 * Enum representing the status of a kitchen task.
 * Workflow: QUEUED -> ASSIGNED -> PREPARING -> COMPLETED (or CANCELLED from QUEUED/ASSIGNED)
 */
public enum KitchenTaskStatus {
    QUEUED("Queued", "Task is waiting in the kitchen queue"),
    ASSIGNED("Assigned", "Task has been assigned to a kitchen staff member"),
    PREPARING("Preparing", "Staff member is currently preparing the order"),
    COMPLETED("Completed", "Food preparation is completed"),
    CANCELLED("Cancelled", "Kitchen task was cancelled");

    private final String displayName;
    private final String description;

    KitchenTaskStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED;
    }

    public boolean isValidTransition(KitchenTaskStatus newStatus) {
        if (this == newStatus) return true;
        switch (this) {
            case QUEUED:
                return newStatus == ASSIGNED || newStatus == CANCELLED;
            case ASSIGNED:
                return newStatus == PREPARING || newStatus == CANCELLED;
            case PREPARING:
                return newStatus == COMPLETED || newStatus == CANCELLED;
            case COMPLETED:
            case CANCELLED:
                return false;
            default:
                return false;
        }
    }

    @Override
    public String toString() {
        return this.name();
    }
}
