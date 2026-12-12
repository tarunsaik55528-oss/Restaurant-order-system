package com.restaurant.model;

import java.time.LocalDateTime;

/**
 * Model class representing kitchen staff.
 */
public class KitchenStaff {
    private int staffId;
    private int userId;
    private KitchenSpecialization specialization;
    private boolean available;
    private int maxConcurrentTasks;
    private int currentTaskCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Additional fields for convenience when joined with users
    private String name;
    private String email;

    public KitchenStaff() {
        this.specialization = KitchenSpecialization.GENERAL;
        this.available = true;
        this.maxConcurrentTasks = 3;
        this.currentTaskCount = 0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public boolean canAcceptMoreTasks() {
        return available && currentTaskCount < maxConcurrentTasks;
    }

    // Getters and Setters
    public int getStaffId() { return staffId; }
    public void setStaffId(int staffId) { this.staffId = staffId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public KitchenSpecialization getSpecialization() { return specialization; }
    public void setSpecialization(KitchenSpecialization specialization) { this.specialization = specialization != null ? specialization : KitchenSpecialization.GENERAL; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public int getMaxConcurrentTasks() { return maxConcurrentTasks; }
    public void setMaxConcurrentTasks(int maxConcurrentTasks) { this.maxConcurrentTasks = maxConcurrentTasks; }

    public int getCurrentTaskCount() { return currentTaskCount; }
    public void setCurrentTaskCount(int currentTaskCount) { this.currentTaskCount = currentTaskCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return "KitchenStaff{" + "staffId=" + staffId + ", userId=" + userId + ", specialization=" + specialization + '}';
    }
}
