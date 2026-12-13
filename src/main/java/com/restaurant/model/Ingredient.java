package com.restaurant.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Model class representing an Ingredient in inventory.
 */
public class Ingredient {
    private int ingredientId;
    private String ingredientName;
    private IngredientUnit unit;
    private BigDecimal currentStock;
    private BigDecimal minimumStock;
    private BigDecimal reorderLevel;
    private BigDecimal unitPrice;
    private boolean active;
    private String supplier;
    private LocalDateTime lastRestocked;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean perishable;

    public Ingredient() {
        this.currentStock = BigDecimal.ZERO;
        this.minimumStock = BigDecimal.ZERO;
        this.reorderLevel = BigDecimal.ZERO;
        this.active = true;
        this.supplier = "";
        this.lastRestocked = null;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.unit = IngredientUnit.KG;
    }

    public boolean isLowStock() {
        return currentStock != null && minimumStock != null && currentStock.compareTo(minimumStock) <= 0;
    }

    // Getters and Setters
    public int getIngredientId() { return ingredientId; }
    public void setIngredientId(int ingredientId) { this.ingredientId = ingredientId; }

    public String getIngredientName() { return ingredientName; }
    public void setIngredientName(String ingredientName) { this.ingredientName = ingredientName; }

    public IngredientUnit getUnit() { return unit; }
    public void setUnit(IngredientUnit unit) { this.unit = unit; }

    public BigDecimal getCurrentStock() { return currentStock; }
    public void setCurrentStock(BigDecimal currentStock) { this.currentStock = currentStock != null ? currentStock : BigDecimal.ZERO; }

    public BigDecimal getMinimumStock() { return minimumStock; }
    public void setMinimumStock(BigDecimal minimumStock) { this.minimumStock = minimumStock != null ? minimumStock : BigDecimal.ZERO; }

    public BigDecimal getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(BigDecimal reorderLevel) { this.reorderLevel = reorderLevel != null ? reorderLevel : BigDecimal.ZERO; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public boolean isPerishable() { return perishable; }
    public void setPerishable(boolean perishable) { this.perishable = perishable; }

    public LocalDateTime getLastRestocked() { return lastRestocked; }
    public void setLastRestocked(LocalDateTime lastRestocked) { this.lastRestocked = lastRestocked; }

    // Methods for OOP concepts demo
    public void deductQuantity(double amount) {
        if (amount > 0 && currentStock != null) {
            currentStock = currentStock.subtract(BigDecimal.valueOf(amount));
        }
    }

    public void addStock(double amount) {
        if (amount > 0 && currentStock != null) {
            currentStock = currentStock.add(BigDecimal.valueOf(amount));
        }
    }

    public BigDecimal getQuantity() {
        return currentStock;
    }

    public void setQuantity(double quantity) {
        if (quantity >= 0) {
            this.currentStock = BigDecimal.valueOf(quantity);
        }
    }

    public void setQuantity(int quantity) {
        this.currentStock = BigDecimal.valueOf(quantity);
    }

    public String getQuantityFormatted() {
        if (currentStock != null) {
            return String.format("%.2f", currentStock);
        }
        return "0.00";
    }

    @Override
    public String toString() {
        return "Ingredient{" + "id=" + ingredientId + ", name='" + ingredientName + '\'' + ", stock=" + currentStock + '}';
    }
}
