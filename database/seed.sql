-- Restaurant Management System Seed Data
-- Populates the database with sample data for demonstration

USE restaurant_management;

-- ============================================
-- CATEGORIES SEED DATA
-- ============================================
-- Categories are already inserted in schema.sql, but let's ensure they exist
INSERT IGNORE INTO categories (category_name, description, display_order) VALUES
('Starters', 'Appetizers and starters', 1),
('Main Course', 'Main dishes', 2),
('Rice', 'Rice dishes', 3),
('Pizza', 'Pizza varieties', 4),
('Burgers', 'Burger selections', 5),
('Desserts', 'Sweet dishes', 6),
('Beverages', 'Drinks and beverages', 7);

-- ============================================
-- INGREDIENTS SEED DATA
-- ============================================
INSERT IGNORE INTO ingredients (ingredient_name, quantity, unit, minimum_stock, unit_price, is_perishable, supplier, last_restocked) VALUES
-- Staples
('Rice', 50, 'kg', 10, 50, 1, 'Local Supplier', '2026-12-01'),
('Vegetables Mix', 30, 'kg', 5, 80, 1, 'Fresh Produce', '2026-12-01'),
('Paneer', 15, 'kg', 5, 600, 1, 'Dairy Farm', '2026-12-01'),
('Chicken', 20, 'kg', 5, 400, 1, 'Meat Supplier', '2026-12-01'),
('Oil', 10, 'L', 2, 200, 1, 'Kitchen Supplies', '2026-12-01'),
('Cheese', 8, 'kg', 3, 450, 1, 'Dairy Farm', '2026-12-01'),
('Flour', 25, 'kg', 5, 30, 1, 'Flour Mill', '2026-12-01'),
('Spices', 5, 'kg', 2, 150, 0, 'Spice Co.', '2026-11-15'),
('Tomato', 15, 'kg', 3, 40, 1, 'Fresh Produce', '2026-12-01'),
('Onion', 20, 'kg', 5, 50, 1, 'Fresh Produce', '2026-12-01'),
('Lemon', 10, 'pcs', 3, 10, 1, 'Fresh Produce', '2026-12-01'),
('Curd', 8, 'kg', 3, 70, 1, 'Dairy Farm', '2026-12-01'),
('Mint', 3, 'bunches', 1, 20, 1, 'Fresh Produce', '2026-12-01'),
('Ginger', 3, 'kg', 1, 60, 1, 'Fresh Produce', '2026-12-01'),
('Garlic', 3, 'kg', 1, 80, 1, 'Fresh Produce', '2026-12-01');

-- ============================================
-- FOOD_ITEMS SEED DATA
-- ============================================
INSERT IGNORE INTO food_items (category_id, food_name, description, price, preparation_time, available, is_spicy, is_vegetarian, calories) VALUES
-- Starters (expanded)
(1, 'Spring Rolls', 'Crispy vegetable spring rolls with sweet chili sauce', 120, 15, 1, 0, 1, 180),
(1, 'Paneer Tikka', 'Grilled cottage cheese with spices and mint chutney', 220, 20, 1, 0, 1, 320),
(1, 'Gobi Manchurian', 'Crispy cauliflower in spicy-garlic sauce', 180, 18, 1, 1, 1, 250),
(1, ' seekh Kebab', 'Minced meat kebabs with spices and mint chutney', 250, 25, 1, 0, 0, 350),
(1, 'Aloo Tikki', 'Spiced potato patty with tamarind chutney', 150, 20, 1, 0, 1, 220),

-- Main Course (expanded)
(2, 'Butter Chicken', 'Tender chicken in creamy tomato butter sauce', 380, 30, 1, 0, 0, 450),
(2, 'Dal Makhani', 'Black lentils slow-cooked with cream and spices', 280, 35, 1, 0, 1, 380),
(2, 'Chicken Curry', 'Traditional chicken curry with aromatic spices', 350, 35, 1, 0, 0, 420),
(2, 'Lamb Rogan Josh', 'Tender lamb in aromatic yogurt and spice gravy', 450, 45, 1, 1, 0, 520),

-- Rice (expanded)
(3, 'Veg Fried Rice', 'Stir-fried rice with mixed vegetables', 200, 20, 1, 0, 1, 350),
(3, 'Paneer Fried Rice', 'Fried rice with cottage cheese and vegetables', 250, 25, 1, 0, 1, 400),
(3, 'Chicken Fried Rice', 'Fried rice with chicken pieces', 280, 30, 1, 0, 0, 450),
(3, 'Egg Fried Rice', 'Fried rice with scrambled eggs', 180, 20, 1, 0, 0, 320),

-- Pizza (expanded)
(4, 'Margherita Pizza', 'Classic tomato, mozzarella and basil pizza', 320, 25, 1, 0, 1, 380),
(4, 'Peperoni Pizza', 'Pepperoni and cheese pizza', 350, 30, 1, 0, 0, 420),
(4, 'Veggie Delight Pizza', 'Loaded with vegetables and cheese', 380, 30, 1, 0, 1, 450),
(4, 'Quattro Formaggi', 'Four cheese pizza with parmesan, mozzarella, gorgonzola, fontina', 420, 35, 1, 0, 1, 500),

-- Burgers (expanded)
(5, 'Classic Cheeseburger', 'Beef patty with cheese, lettuce and sauce', 250, 15, 1, 0, 0, 480),
(5, 'Veg Burger', 'Vegetable patty with special sauce and vegetables', 200, 15, 1, 0, 1, 420),
(5, 'Chicken Burger', 'Grilled chicken patty with lettuce and mayo', 280, 20, 1, 0, 0, 450),

-- Desserts (expanded)
(6, 'Chocolate Brownie', 'Warm chocolate brownie with vanilla ice cream', 150, 10, 1, 0, 1, 350),
(6, 'Gulab Jamun', 'Traditional Indian sweet dumplings in sugar syrup', 120, 5, 1, 0, 1, 280),
(6, 'Ice Cream Sundae', 'Vanilla ice cream with chocolate sauce and toppings', 180, 10, 1, 0, 1, 300),
(6, 'Rasgulla', 'Spongy cheese balls in sugar syrup', 100, 5, 1, 0, 1, 220),

-- Beverages (expanded)
(7, 'Cold Coffee', 'Refreshing cold coffee with cream', 80, 5, 1, 0, 1, 120),
(7, 'Mango Shake', 'Fresh mango milkshake', 100, 5, 1, 0, 1, 180),
(7, 'Hot Chocolate', 'Rich hot chocolate with whipped cream', 90, 5, 1, 0, 1, 200),
(7, 'Masala Chai', 'Traditional Indian spiced tea', 30, 3, 1, 0, 1, 80);

-- ============================================
-- FOOD_INGREDIENTS SEED DATA
-- ============================================
-- Map each food item to its required ingredients
INSERT IGNORE INTO food_ingredients (food_id, ingredient_id, required_quantity, unit) VALUES
-- Spring Rolls
(1, 9, 50, 'g'),   -- Tomato
(1, 10, 30, 'g'),  -- Onion
(1, 15, 2, 'g'),   -- Ginger
(1, 16, 3, 'g'),   -- Garlic

-- Paneer Tikka
(2, 3, 200, 'g'),  -- Paneer
(2, 8, 10, 'g'),   -- Spices
(2, 15, 5, 'g'),   -- Ginger
(2, 16, 5, 'g'),   -- Garlic

-- Gobi Manchurian
(3, 2, 200, 'g'),  -- Vegetables Mix
(3, 8, 15, 'g'),   -- Spices
(3, 15, 5, 'g'),   -- Ginger
(3, 16, 5, 'g'),   -- Garlic

-- Butter Chicken
(4, 5, 150, 'g'),  -- Chicken
(4, 8, 20, 'g'),   -- Spices
(4, 9, 2, 'g'),    -- Tomato
(4, 16, 10, 'g'),  -- Garlic

-- Dal Makhani
(5, 8, 30, 'g'),   -- Spices
(5, 12, 100, 'g'), -- Curd

-- Chicken Curry
(6, 5, 200, 'g'),  -- Chicken
(6, 8, 25, 'g'),   -- Spices
(6, 9, 3, 'g'),    -- Tomato
(6, 16, 15, 'g'),  -- Garlic

-- Veg Fried Rice
(7, 1, 200, 'g'),  -- Rice
(7, 2, 100, 'g'),  -- Vegetables Mix
(7, 8, 10, 'g'),   -- Spices
(7, 10, 20, 'g'),  -- Onion
(7, 15, 5, 'g'),   -- Ginger

-- Paneer Fried Rice
(8, 3, 200, 'g'),  -- Paneer
(8, 1, 200, 'g'),  -- Rice
(8, 2, 100, 'g'),  -- Vegetables Mix
(8, 8, 10, 'g'),   -- Spices
(8, 10, 20, 'g'),  -- Onion

-- Chicken Fried Rice
(9, 5, 200, 'g'),  -- Chicken
(9, 1, 200, 'g'),  -- Rice
(9, 2, 100, 'g'),  -- Vegetables Mix
(9, 8, 15, 'g'),   -- Spices
(9, 10, 20, 'g'),  -- Onion

-- Margherita Pizza
(10, 7, 200, 'g'), -- Flour (for base)
(10, 6, 100, 'g'), -- Cheese
(10, 9, 150, 'g'), -- Tomato (for sauce)
(10, 8, 20, 'g'),  -- Spices

-- Peperoni Pizza
(11, 7, 200, 'g'), -- Flour (for base)
(11, 6, 150, 'g'), -- Cheese
(11, 9, 150, 'g'), -- Tomato (for sauce)
(11, 5, 100, 'g'), -- Chicken (peperoni)

-- Classic Cheeseburger
(12, 5, 150, 'g'), -- Chicken/beef patty (using chicken as base for demo)
(12, 7, 50, 'g'),  -- Flour (bun)
(12, 6, 30, 'g'),  -- Cheese
(12, 10, 20, 'g'), -- Onion
(12, 8, 10, 'g'),  -- Spices

-- Veg Burger
(13, 7, 50, 'g'),  -- Flour (bun)
(13, 2, 80, 'g'),  -- Vegetables Mix
(13, 6, 20, 'g'),  -- Cheese
(13, 10, 15, 'g'), -- Onion
(13, 8, 5, 'g'),   -- Spices

-- Chocolate Brownie
(14, 7, 100, 'g'), -- Flour
(14, 6, 50, 'g'),  -- Cheese (for chocolate flavor)
(14, 8, 5, 'g'),   -- Spices
(14, 12, 50, 'g'), -- Curd

-- Gulab Jamun
(15, 12, 100, 'g'), -- Curd
(15, 8, 5, 'g'),     -- Spices

-- Cold Coffee
(16, 8, 5, 'g'),    -- Spices
(16, 13, 200, 'ml'), -- (would need milk ingredient, using placeholder)

-- Mango Shake
(17, 2, 150, 'g'), -- Vegetables Mix (using as fruit representation)
(17, 8, 5, 'g'),   -- Spices;

-- ============================================
-- USERS SEED DATA
-- ============================================
-- Passwords are hashed (password = "password123" using SHA-256 with salt)
-- Admin user
INSERT IGNORE INTO users (name, email, password_hash, role_id, phone, address, is_active) VALUES
('Admin User', 'admin@restaurant.com', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d15bc2', 2, '9876543210', 'Restaurant Office', 1),

-- Kitchen Staff user
('Kitchen Manager', 'kitchen@restaurant.com', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d15bc2', 3, '9876543211', 'Kitchen Office', 1),

-- Customer users
('Customer One', 'customer1@restaurant.com', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d15bc2', 1, '9876543212', 'Customer Address 1', 1),
('Customer Two', 'customer2@restaurant.com', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d15bc2', 1, '9876543213', 'Customer Address 2', 1);

-- ============================================
-- KITCHEN_STAFF SEED DATA
-- ============================================
INSERT IGNORE INTO kitchen_staff (name, specialization, availability, current_workload, hire_date) VALUES
('Chef Rajesh', 'North Indian', 'AVAILABLE', 0, '2024-01-15'),
('Chef Pooja', 'South Indian', 'AVAILABLE', 0, '2024-02-20'),
('Chef Vikram', 'Chinese', 'AVAILABLE', 0, '2024-03-10'),
('Chef Anil', 'Continental', 'BUSY', 3, '2024-01-20');

-- ============================================
-- SAMPLE ORDERS (for demonstration)
-- These will be created by the application, but let's set up the structure
-- We'll skip actual order data since it depends on application flow