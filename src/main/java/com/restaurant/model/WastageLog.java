package com.restaurant.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model representing a wastage log record.
 */
public class WastageLog {
    private int wastageId;
    private int ingredientId;
    private BigDecimal quantity;
    private WastageReason reason;
    private String notes;
    private int recordedBy;
    private LocalDateTime createdAt;

    public WastageLog() {
        this.createdAt = LocalDateTime.now();
        this.quantity = BigDecimal.ZERO;
        this.reason = WastageReason.OTHER;
    }

    public int getWastageId() { return wastageId; }
    public void setWastageId(int wastageId) { this.wastageId = wastageId; }

    public int getIngredientId() { return ingredientId; }
    public void setIngredientId(int ingredientId) { this.ingredientId = ingredientId; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public WastageReason getReason() { return reason; }
    public void setReason(WastageReason reason) { this.reason = reason; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public int getRecordedBy() { return recordedBy; }
    public void setRecordedBy(int recordedBy) { this.recordedBy = recordedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
