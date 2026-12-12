-- Restaurant Management System Database Schema
-- MySQL 8.x compatible
-- Phase 5: Kitchen Management Integration

-- ============================================
-- CREATE DATABASE
-- ============================================
CREATE DATABASE IF NOT EXISTS restaurant_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE restaurant_management;

-- ============================================
-- ROLES TABLE
-- ============================================
DROP TABLE IF EXISTS roles;
CREATE TABLE roles (
    role_id INT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO roles (role_name, description) VALUES
('CUSTOMER', 'Customer role - can browse menu, place orders'),
('ADMIN', 'Administrator role - can manage menu, users, reports'),
('KITCHEN', 'Kitchen staff role - can view and update orders');

-- ============================================
-- USERS TABLE
-- ============================================
DROP TABLE IF EXISTS users;
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role_id INT NOT NULL,
    phone VARCHAR(20),
    address VARCHAR(255),
    is_active TINYINT(1) DEFAULT 1,
    last_login TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- CATEGORIES TABLE
-- ============================================
DROP TABLE IF EXISTS categories;
CREATE TABLE categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    is_active TINYINT(1) DEFAULT 1,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO categories (category_name, description, display_order) VALUES
('Starters', 'Appetizers and starters', 1),
('Main Course', 'Main dishes', 2),
('Rice', 'Rice dishes', 3),
('Pizza', 'Pizza varieties', 4),
('Burgers', 'Burger selections', 5),
('Desserts', 'Sweet dishes', 6),
('Beverages', 'Drinks and beverages', 7);

-- ============================================
-- FOOD_ITEMS TABLE
-- ============================================
DROP TABLE IF EXISTS food_items;
CREATE TABLE food_items (
    food_id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT,
    food_name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    image_url VARCHAR(255),
    preparation_time INT DEFAULT 20,
    available TINYINT(1) DEFAULT 1,
    is_spicy TINYINT(1) DEFAULT 0,
    is_vegetarian TINYINT(1) DEFAULT 0,
    calories INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- INGREDIENTS TABLE
-- ============================================
DROP TABLE IF EXISTS ingredients;
CREATE TABLE ingredients (
    ingredient_id INT AUTO_INCREMENT PRIMARY KEY,
    ingredient_name VARCHAR(100) NOT NULL UNIQUE,
    unit VARCHAR(20) DEFAULT 'kg',
    current_stock DECIMAL(15, 2) DEFAULT 0,
    minimum_stock DECIMAL(15, 2) DEFAULT 5,
    reorder_level DECIMAL(15, 2) DEFAULT 0,
    is_active TINYINT(1) DEFAULT 1,
    supplier VARCHAR(100),
    last_restocked DATETIME,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- FOOD_INGREDIENTS TABLE
-- ============================================
DROP TABLE IF EXISTS food_ingredients;
CREATE TABLE food_ingredients (
    food_ingredient_id INT AUTO_INCREMENT PRIMARY KEY,
    food_item_id INT NOT NULL,
    ingredient_id INT NOT NULL,
    quantity_required DECIMAL(15, 2) NOT NULL,
    unit VARCHAR(20) DEFAULT 'g',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (food_item_id) REFERENCES food_items(food_id) ON DELETE CASCADE,
    FOREIGN KEY (ingredient_id) REFERENCES ingredients(ingredient_id) ON DELETE CASCADE,
    UNIQUE KEY unique_food_ingredient (food_item_id, ingredient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- ORDERS TABLE (extended for kitchen management)
-- ============================================
DROP TABLE IF EXISTS orders;
CREATE TABLE orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(10, 2) DEFAULT 0.00,
    delivery_fee DECIMAL(10, 2) DEFAULT 0.00,
    grand_total DECIMAL(10, 2) NOT NULL DEFAULT 0,
    order_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    priority ENUM('NORMAL', 'HIGH', 'URGENT') NOT NULL DEFAULT 'NORMAL',
    estimated_time INT,
    is_kitchen_ready TINYINT(1) DEFAULT 0,
    priority_score INT DEFAULT 0,
    waiting_minutes INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    confirmed_time TIMESTAMP NULL,
    completed_time TIMESTAMP NULL,
    cancel_reason VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- ORDER_ITEMS TABLE
-- ============================================
DROP TABLE IF EXISTS order_items;
CREATE TABLE order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    food_id INT NOT NULL,
    food_name VARCHAR(150) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(10, 2) NOT NULL,
    total_price DECIMAL(10, 2) NOT NULL,
    special_instructions VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (food_id) REFERENCES food_items(food_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- PAYMENTS TABLE
-- ============================================
DROP TABLE IF EXISTS payments;
CREATE TABLE payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL UNIQUE,
    amount DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    payment_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    transaction_reference VARCHAR(100),
    paid_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- KITCHEN_STAFF TABLE
-- ============================================
DROP TABLE IF EXISTS kitchen_staff;
CREATE TABLE kitchen_staff (
    staff_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    specialization ENUM('GRILL', 'FRY', 'BEVERAGE', 'DESSERT', 'GENERAL') NOT NULL DEFAULT 'GENERAL',
    is_available TINYINT(1) DEFAULT 1,
    max_concurrent_tasks INT DEFAULT 3,
    current_task_count INT DEFAULT 0,
    hire_date DATE,
    is_active TINYINT(1) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- KITCHEN_TASKS TABLE
-- ============================================
DROP TABLE IF EXISTS kitchen_tasks;
CREATE TABLE kitchen_tasks (
    task_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    staff_id INT,
    priority_score INT DEFAULT 0,
    task_status ENUM('QUEUED', 'ASSIGNED', 'PREPARING', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'QUEUED',
    estimated_minutes INT DEFAULT 30,
    actual_minutes INT DEFAULT 0,
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (staff_id) REFERENCES kitchen_staff(staff_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- INVENTORY_LOGS TABLE
-- ============================================
DROP TABLE IF EXISTS inventory_logs;
CREATE TABLE inventory_logs (
    inventory_log_id INT AUTO_INCREMENT PRIMARY KEY,
    ingredient_id INT NOT NULL,
    change_type ENUM('PURCHASE', 'CONSUMPTION', 'RESTOCK', 'ADJUSTMENT', 'WASTAGE', 'SUBSTITUTION') NOT NULL,
    quantity DECIMAL(15, 2) NOT NULL,
    previous_stock DECIMAL(15, 2) NOT NULL,
    new_stock DECIMAL(15, 2) NOT NULL,
    reference_type ENUM('ORDER', 'RESTOCK', 'ADJUSTMENT', 'WASTAGE', 'SUBSTITUTION'),
    reference_id INT,
    notes VARCHAR(255),
    created_by INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ingredient_id) REFERENCES ingredients(ingredient_id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- WASTAGE_LOGS TABLE
-- ============================================
DROP TABLE IF EXISTS wastage_logs;
CREATE TABLE wastage_logs (
    wastage_id INT AUTO_INCREMENT PRIMARY KEY,
    ingredient_id INT NOT NULL,
    quantity DECIMAL(15, 2) NOT NULL,
    reason ENUM('SPOILED', 'EXPIRED', 'BURNT', 'DAMAGED', 'OVER_PREPARED', 'OTHER') NOT NULL,
    recorded_by INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ingredient_id) REFERENCES ingredients(ingredient_id) ON DELETE CASCADE,
    FOREIGN KEY (recorded_by) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- INGREDIENT_SUBSTITUTIONS TABLE
-- ============================================
DROP TABLE IF EXISTS ingredient_substitutions;
CREATE TABLE ingredient_substitutions (
    substitution_id INT AUTO_INCREMENT PRIMARY KEY,
    ingredient_id INT NOT NULL,
    substitute_ingredient_id INT NOT NULL,
    conversion_ratio DECIMAL(10, 2) DEFAULT 1.00,
    is_active TINYINT(1) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ingredient_id) REFERENCES ingredients(ingredient_id) ON DELETE CASCADE,
    FOREIGN KEY (substitute_ingredient_id) REFERENCES ingredients(ingredient_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- INDEXES FOR PERFORMANCE
-- ============================================
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role_id);
CREATE INDEX idx_food_items_category ON food_items(category_id);
CREATE INDEX idx_food_items_available ON food_items(available);
CREATE INDEX idx_orders_user ON orders(user_id);
CREATE INDEX idx_orders_status ON orders(order_status);
CREATE INDEX idx_orders_priority ON orders(priority);
CREATE INDEX idx_orders_priority_score ON orders(priority_score);
CREATE INDEX idx_orders_ready ON orders(is_kitchen_ready);
CREATE INDEX idx_order_items_order ON order_items(order_id);
CREATE INDEX idx_order_items_food ON order_items(food_id);
CREATE INDEX idx_payments_order ON payments(order_id);
CREATE INDEX idx_kitchen_tasks_order ON kitchen_tasks(order_id);
CREATE INDEX idx_kitchen_tasks_status ON kitchen_tasks(task_status);
CREATE INDEX idx_kitchen_tasks_staff ON kitchen_tasks(staff_id);
CREATE INDEX idx_kitchen_tasks_priority ON kitchen_tasks(priority_score);
CREATE INDEX idx_ingredients_active ON ingredients(is_active);
CREATE INDEX idx_ingredients_stock ON ingredients(current_stock);
CREATE INDEX idx_inventory_logs_ingredient ON inventory_logs(ingredient_id);
CREATE INDEX idx_inventory_logs_change_type ON inventory_logs(change_type);
CREATE INDEX idx_inventory_logs_reference ON inventory_logs(reference_type);
CREATE INDEX idx_wastage_logs_ingredient ON wastage_logs(ingredient_id);
CREATE INDEX idx_wastage_logs_reason ON wastage_logs(reason);
CREATE INDEX idx_categories_name ON categories(category_name);
CREATE INDEX idx_kitchen_staff_specialization ON kitchen_staff(specialization);
CREATE INDEX idx_kitchen_staff_available ON kitchen_staff(is_available);

-- ============================================
-- TRIGGERS FOR DATA INTEGRITY
-- ============================================
DELIMITER //

-- Trigger to update order status timestamps
CREATE TRIGGER update_order_status_timestamp
BEFORE UPDATE ON orders
FOR EACH ROW
BEGIN
    IF NEW.order_status = 'COMPLETED' AND OLD.order_status != 'COMPLETED' THEN
        SET NEW.completed_time = NOW();
    END IF;
    IF NEW.order_status = 'CONFIRMED' AND OLD.order_status != 'CONFIRMED' THEN
        SET NEW.confirmed_time = NOW();
    END IF;
END//
DELIMITER ;

-- ============================================
-- SAMPLE DATA INSERTION
-- ============================================

-- Insert default roles
INSERT INTO roles (role_name, description) VALUES
('CUSTOMER', 'Customer role - can browse menu, place orders'),
('ADMIN', 'Administrator role - can manage menu, users, reports'),
('KITCHEN', 'Kitchen staff role - can view and update orders');

-- Insert default categories
INSERT INTO categories (category_name, description, display_order) VALUES
('Starters', 'Appetizers and starters', 1),
('Main Course', 'Main dishes', 2),
('Rice', 'Rice dishes', 3),
('Pizza', 'Pizza varieties', 4),
('Burgers', 'Burger selections', 5),
('Desserts', 'Sweet dishes', 6),
('Beverages', 'Drinks and beverages', 7);

-- Insert sample ingredients
INSERT INTO ingredients (ingredient_name, unit, current_stock, minimum_stock, reorder_level, is_active, supplier, last_restocked) VALUES
('Chicken', 'kg', 5.000, 2.000, 1.000, 1, 'Supplier A', NOW()),
('Tomato', 'kg', 10.000, 3.000, 1.000, 1, 'Supplier A', NOW()),
('Cheese', 'kg', 3.000, 1.000, 0.500, 1, 'Supplier A', NOW()),
('Burger Bun', 'pc', 50.000, 20.000, 10.000, 1, 'Supplier A', NOW()),
('Potato', 'kg', 8.000, 2.000, 1.000, 1, 'Supplier A', NOW()),
('Oil', 'L', 20.000, 5.000, 2.000, 1, 'Supplier A', NOW()),
('Coffee', 'kg', 2.000, 0.500, 0.250, 1, 'Supplier A', NOW()),
('Milk', 'L', 15.000, 3.000, 1.000, 1, 'Supplier A', NOW()),
('Sugar', 'kg', 5.000, 2.000, 1.000, 1, 'Supplier A', NOW()),
('Ice Cream', 'L', 8.000, 2.000, 1.000, 1, 'Supplier A', NOW()),
('Lettuce', 'pc', 40.000, 15.000, 5.000, 1, 'Supplier A', NOW()),
('Onion', 'kg', 6.000, 2.000, 1.000, 1, 'Supplier A', NOW()),
('Bacon', 'kg', 2.000, 1.000, 0.500, 1, 'Supplier A', NOW());

-- Insert sample food ingredients (recipes)
INSERT INTO food_ingredients (food_item_id, ingredient_id, quantity_required, unit) VALUES
-- Classic Burger: Chicken 0.150kg, Bun 1pc, Tomato 0.050kg, Cheese 0.020kg
(1, 1, 0.150, 'kg'),
(1, 4, 1, 'pc'),
(1, 3, 0.050, 'kg'),
(1, 2, 0.020, 'kg'),
-- Margherita Pizza: Tomato 0.2kg, Cheese 0.15kg, Basil (would need more ingredients)
(2, 2, 0.200, 'kg'),
(2, 3, 0.150, 'kg'),
-- French Fries: Potato 0.5kg, Oil 0.05L
(3, 5, 0.500, 'kg'),
(3, 6, 0.050, 'L'),
-- Coffee: Coffee 0.025kg, Milk 0.2L, Sugar 0.01kg
(4, 7, 0.025, 'kg'),
(4, 8, 0.200, 'L'),
(4, 9, 0.010, 'kg'),
-- Ice Cream: Ice Cream 0.5L
(5, 10, 0.500, 'L');

-- Insert sample kitchen staff
INSERT INTO kitchen_staff (user_id, specialization, is_available, max_concurrent_tasks, hire_date, is_active) VALUES
(1, 'GRILL', 1, 3, '2024-01-15', 1),
(2, 'FRY', 1, 3, '2024-02-20', 1),
(3, 'BEVERAGE', 1, 3, '2024-03-10', 1),
(4, 'DESSERT', 1, 3, '2024-04-05', 1),
(5, 'GENERAL', 1, 3, '2024-01-20', 1);

-- Insert sample substitutions (e.g., Cheese -> Paneer, Milk -> Soy Milk)
INSERT INTO ingredient_substitutions (ingredient_id, substitute_ingredient_id, conversion_ratio, is_active) VALUES
(3, 11, 1.00, 1),  -- Cheese -> Lettuce (demo substitution)
(8, 11, 1.00, 1);  -- Milk -> Lettuce (demo substitution)