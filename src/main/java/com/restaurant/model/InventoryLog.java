package com.restaurant.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model representing an inventory log entry.
 */
public class InventoryLog {
    private int inventoryLogId;
    private int ingredientId;
    private InventoryChangeType changeType;
    private BigDecimal quantity;
    private BigDecimal previousStock;
    private BigDecimal newStock;
    private String referenceType;
    private int referenceId;
    private String notes;
    private int createdBy;
    private LocalDateTime createdAt;

    public InventoryLog() {
        this.createdAt = LocalDateTime.now();
        this.quantity = BigDecimal.ZERO;
        this.previousStock = BigDecimal.ZERO;
        this.newStock = BigDecimal.ZERO;
    }

    public int getInventoryLogId() { return inventoryLogId; }
    public void setInventoryLogId(int inventoryLogId) { this.inventoryLogId = inventoryLogId; }

    public int getIngredientId() { return ingredientId; }
    public void setIngredientId(int ingredientId) { this.ingredientId = ingredientId; }

    public InventoryChangeType getChangeType() { return changeType; }
    public void setChangeType(InventoryChangeType changeType) { this.changeType = changeType; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public BigDecimal getPreviousStock() { return previousStock; }
    public void setPreviousStock(BigDecimal previousStock) { this.previousStock = previousStock; }

    public BigDecimal getNewStock() { return newStock; }
    public void setNewStock(BigDecimal newStock) { this.newStock = newStock; }

    public String getReferenceType() { return referenceType; }
    public void setReferenceType(String referenceType) { this.referenceType = referenceType; }

    public int getReferenceId() { return referenceId; }
    public void setReferenceId(int referenceId) { this.referenceId = referenceId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
