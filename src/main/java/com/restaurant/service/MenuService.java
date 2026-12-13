package com.restaurant.service;

import com.restaurant.model.FoodItem;
import com.restaurant.model.Category;
import com.restaurant.dao.FoodItemDAO;
import com.restaurant.dao.CategoryDAO;

/**
 * Service class for Menu operations.
 * Demonstrates: Service layer pattern, separation of concerns,
 * Business logic encapsulation, validation, and transaction coordination.
 * Acts as the intermediary between the Controller (Servlet) and DAO layers.
 */
public class MenuService {

    private FoodItemDAO foodItemDAO;
    private CategoryDAO categoryDAO;

    public MenuService() {
        this.foodItemDAO = new FoodItemDAO();
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Get the full menu with all food items.
     * Demonstrates: Retrieving data with business logic filtering
     */
    public java.util.List<FoodItem> getMenu() {
        return foodItemDAO.getAllFoodItems();
    }

    /**
     * Get food items by category ID.
     * Demonstrates: Category-based filtering with business logic
     */
    public java.util.List<FoodItem> getFoodItemsByCategory(int categoryId) {
        // Validate category exists
        if (categoryDAO.getCategoryById(categoryId) == null) {
            System.err.println("Invalid category ID: " + categoryId);
            return java.util.Collections.emptyList();
        }
        return foodItemDAO.getFoodItemsByCategory(categoryId);
    }

    /**
     * Search food items by keyword.
     * Demonstrates: Search functionality with backend validation
     */
    public java.util.List<FoodItem> searchFoodItems(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getMenu();
        }
        return foodItemDAO.searchFoodItems(keyword.trim());
    }

    /**
     * Add a new food item.
     * Demonstrates: Complete add flow with validation and business rules
     */
    public boolean addFoodItem(FoodItem foodItem) {
        // Validate food item
        if (!validateFoodItem(foodItem)) {
            System.err.println("Validation failed for new food item");
            return false;
        }

        // Check if category exists
        if (foodItem.getCategoryId() != 0 && categoryDAO.getCategoryById(foodItem.getCategoryId()) == null) {
            System.err.println("Category does not exist: " + foodItem.getCategoryId());
            return false;
        }

        // Business rule: price must be positive
        if (foodItem.getPrice() <= 0) {
            System.err.println("Invalid price: must be positive");
            return false;
        }

        // Business rule: preparation time must be positive
        if (foodItem.getPreparationTime() <= 0) {
            System.err.println("Invalid preparation time: must be positive");
            return false;
        }

        return foodItemDAO.addFoodItem(foodItem);
    }

    /**
     * Update a food item.
     * Demonstrates: Complete update flow with validation and business rules
     */
    public boolean updateFoodItem(FoodItem foodItem) {
        // Validate food item
        if (!validateFoodItem(foodItem)) {
            System.err.println("Validation failed for updating food item");
            return false;
        }

        // Business rule: price must be positive
        if (foodItem.getPrice() <= 0) {
            System.err.println("Invalid price: must be positive");
            return false;
        }

        // Business rule: preparation time must be positive
        if (foodItem.getPreparationTime() <= 0) {
            System.err.println("Invalid preparation time: must be positive");
            return false;
        }

        // Check if food item exists
        FoodItem existing = foodItemDAO.getFoodItemById(foodItem.getFoodId());
        if (existing == null) {
            System.err.println("Food item not found for update: " + foodItem.getFoodId());
            return false;
        }

        return foodItemDAO.updateFoodItem(foodItem);
    }

    /**
     * Toggle availability of a food item.
     * Demonstrates: Method with state modification business logic
     */
    public boolean toggleAvailability(int foodItemId) {
        // Get existing food item
        FoodItem foodItem = foodItemDAO.getFoodItemById(foodItemId);
        if (foodItem == null) {
            System.err.println("Food item not found: " + foodItemId);
            return false;
        }

        // Toggle the available status
        foodItem.setAvailable(!foodItem.isAvailable());

        // Update in database
        return foodItemDAO.updateFoodItem(foodItem);
    }

    /**
     * Get orderable food items (active AND available).
     * Demonstrates: Combined business logic filtering
     */
    public java.util.List<FoodItem> getOrderableItems() {
        java.util.List<FoodItem> activeItems = foodItemDAO.getActiveFoodItems();
        java.util.List<FoodItem> orderableItems = new java.util.ArrayList<>();

        for (FoodItem item : activeItems) {
            if (item.isOrderable()) {
                orderableItems.add(item);
            }
        }
        return orderableItems;
    }

    /**
     * Get all categories from the database.
     * Demonstrates: Retrieving data with business logic filtering
     */
    public java.util.List<Category> getAllCategories() {
        return categoryDAO.getAllCategories();
    }

    /**
     * Get a category by its ID.
     * Demonstrates: Category-based lookup
     */
    public Category getCategoryById(int categoryId) {
        return categoryDAO.getCategoryById(categoryId);
    }

    /**
     * Get a category by its name.
     * Demonstrates: Category-based lookup
     */
    public Category getCategoryByName(String name) {
        return categoryDAO.getCategoryByName(name);
    }

    /**
     * Add a new category.
     * Demonstrates: Complete add flow with validation and business rules
     */
    public boolean addCategory(Category category) {
        // Validate category name
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            System.err.println("Validation error: Category name cannot be empty");
            return false;
        }

        // Check if category already exists
        if (getCategoryByName(category.getName()) != null) {
            System.err.println("Category already exists: " + category.getName());
            return false;
        }

        // Business rule: category must be active initially
        category.setActive(true);

        return categoryDAO.addCategory(category);
    }

    /**
     * Update a category.
     * Demonstrates: Complete update flow with validation and business rules
     */
    public boolean updateCategory(Category category) {
        // Get existing category
        Category existing = categoryDAO.getCategoryById(category.getCategoryId());
        if (existing == null) {
            System.err.println("Category not found for update: " + category.getCategoryId());
            return false;
        }

        // Update category fields
        existing.setName(category.getName());
        existing.setDescription(category.getDescription());
        existing.setActive(category.isActive());

        return categoryDAO.updateCategory(existing);
    }

    /**
     * Toggle category active status.
     * Demonstrates: Method with state modification business logic
     */
    public boolean toggleCategory(int categoryId) {
        // Get existing category
        Category existing = categoryDAO.getCategoryById(categoryId);
        if (existing == null) {
            System.err.println("Category not found: " + categoryId);
            return false;
        }

        // Toggle active status
        existing.setActive(!existing.isActive());

        return categoryDAO.updateCategory(existing);
    }

    /**
     * Get a food item by its ID.
     * Demonstrates: Food item lookup by primary key
     */
    public FoodItem getFoodItemById(int foodItemId) {
        return foodItemDAO.getFoodItemById(foodItemId);
    }

    /**
     * Validate food item fields.
     */
    private boolean validateFoodItem(FoodItem foodItem) {
        if (foodItem == null) {
            return false;
        }

        if (foodItem.getFoodName() == null || foodItem.getFoodName().trim().isEmpty()) {
            System.err.println("Validation error: Food name cannot be empty");
            return false;
        }

        if (foodItem.getPrice() <= 0) {
            System.err.println("Validation error: Price must be positive");
            return false;
        }

        if (foodItem.getPreparationTime() <= 0) {
            System.err.println("Validation error: Preparation time must be positive");
            return false;
        }

        return true;
    }
}