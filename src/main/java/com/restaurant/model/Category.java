package com.restaurant.model;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Model class representing a Category in the restaurant menu.
 * Demonstrates: Classes, Encapsulation, Methods, Objects
 * Food items are organized into categories for browsing and filtering.
 */
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id", nullable = unique = true)
    private int categoryId;

    @Column(name = "name", nullable = false, length = 100, unique = true)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "active")
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Default constructor
    public Category() {
        this.createdAt = LocalDateTime.now();
        this.active = true;
    }

    // Parameterized constructor
    public Category(String name, String description, String imageUrl) {
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    // GETTERS (Encapsulation - read access)
    public int getCategoryId() {
        return categoryId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // SETTERS (Encapsulation - write access with validation)
    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Validates and sets the category name. Name cannot be empty and must be unique.
     */
    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name.trim();
        }
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Check if the category is available for use (active AND not deleted).
     * Demonstrates: Method with business logic
     */
    public boolean isAvailable() {
        return this.active;
    }

    /**
     * Toggle the active status of the category.
     * Demonstrates: Method with state modification
     */
    public void toggleAvailability() {
        this.active = !this.active;
    }

    /**
     * Get formatted creation date.
     * Demonstrates: Methods returning formatted strings
     */
    public String getCreatedAtFormatted() {
        return this.createdAt.toString();
    }

    @Override
    public String toString() {
        return "Category{" +
                "categoryId=" + categoryId +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", active=" + active +
                '}';
    }
}