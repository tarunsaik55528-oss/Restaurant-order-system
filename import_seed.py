#!/usr/bin/env python3
import subprocess
import re

# Read the seed.sql file
with open("database/seed.sql", "r", encoding="utf-8") as f:
    content = f.read()

# Remove line comments (everything after -- that's not inside a string)
lines = content.split("\n")
clean_lines = []
in_string = False
for line in lines:
    # Simple approach: just skip lines that are purely comments or strip -- comments
    # But we need to keep the INSERT values, so let's extract them differently
    clean_lines.append(line)

# Just write a simplified import that reads from the database directly
# and uses Python to insert data

print("Reading seed data from database...")

import pymysql

try:
    conn = pymysql.connect(
        host='127.0.0.1',
        port=3307,
        user='root',
        password='',
        database='restaurant_management',
        charset='utf8mb4'
    )

    # Disable foreign key checks
    with conn.cursor() as cur:
        cur.execute("SET FOREIGN_KEY_CHECKS=0")
        conn.commit()

    # Ingredients data - ingredient_id is auto_increment, so we just name and stock
    ingredients_data = [
        ("Rice", 50, "kg", 10, "Local Supplier"),
        ("Vegetables Mix", 30, "kg", 5, "Fresh Produce"),
        ("Paneer", 15, "kg", 5, "Dairy Farm"),
        ("Chicken", 20, "kg", 5, "Meat Supplier"),
        ("Oil", 10, "L", 2, "Kitchen Supplies"),
        ("Cheese", 8, "kg", 3, "Dairy Farm"),
        ("Flour", 25, "kg", 5, "Flour Mill"),
        ("Spices", 5, "kg", 2, "Spice Co."),
        ("Tomato", 15, "kg", 3, "Fresh Produce"),
        ("Onion", 20, "kg", 5, "Fresh Produce"),
        ("Lemon", 10, "pcs", 3, "Fresh Produce"),
        ("Curd", 8, "kg", 3, "Dairy Farm"),
        ("Mint", 3, "bunches", 1, "Fresh Produce"),
        ("Ginger", 3, "kg", 1, "Fresh Produce"),
        ("Garlic", 3, "kg", 1, "Fresh Produce"),
    ]

    for ing in ingredients_data:
        name, stock, unit, min_stock, supplier = ing
        cur = conn.cursor()
        cur.execute(
            "INSERT IGNORE INTO ingredients (ingredient_name, current_stock, unit, minimum_stock, supplier, last_restocked) VALUES (%s, %s, %s, %s, %s, NOW())",
            (name, stock, unit, min_stock, supplier)
        )
        conn.commit()

    print(f"Inserted {len(ingredients_data)} ingredients")

    # Food items
    food_items_data = [
        (1, 'Spring Rolls', 'Crispy vegetable spring rolls with sweet chili sauce', 120, 15, 1, 0, 1, 180),
        (1, 'Paneer Tikka', 'Grilled cottage cheese with spices and mint chutney', 220, 20, 1, 0, 1, 320),
        (1, 'Gobi Manchurian', 'Crispy cauliflower in spicy-garlic sauce', 180, 18, 1, 1, 1, 250),
        (2, 'Butter Chicken', 'Tender chicken in creamy tomato butter sauce', 380, 30, 1, 0, 0, 450),
        (2, 'Dal Makhani', 'Black lentils slow-cooked with cream and spices', 280, 35, 1, 0, 1, 380),
        (2, 'Chicken Curry', 'Traditional chicken curry with aromatic spices', 350, 35, 1, 0, 0, 420),
        (3, 'Veg Fried Rice', 'Stir-fried rice with mixed vegetables', 200, 20, 1, 0, 1, 350),
        (3, 'Paneer Fried Rice', 'Fried rice with cottage cheese and vegetables', 250, 25, 1, 0, 1, 400),
        (4, 'Margherita Pizza', 'Classic tomato, mozzarella and basil pizza', 320, 25, 1, 0, 1, 380),
        (4, 'Peperoni Pizza', 'Pepperoni and cheese pizza', 350, 30, 1, 0, 0, 420),
        (5, 'Classic Cheeseburger', 'Beef patty with cheese, lettuce and sauce', 250, 15, 1, 0, 0, 480),
        (5, 'Veg Burger', 'Vegetable patty with special sauce and vegetables', 200, 15, 1, 0, 1, 420),
        (6, 'Chocolate Brownie', 'Warm chocolate brownie with vanilla ice cream', 150, 10, 1, 0, 1, 350),
        (6, 'Gulab Jamun', 'Traditional Indian sweet dumplings in sugar syrup', 120, 5, 1, 0, 1, 280),
        (7, 'Cold Coffee', 'Refreshing cold coffee with cream', 80, 5, 1, 0, 1, 120),
    ]

    for fi in food_items_data:
        cat_id, name, desc, price, prep, available, is_spicy, is_veg, calories = fi
        cur = conn.cursor()
        cur.execute(
            "INSERT IGNORE INTO food_items (category_id, food_name, description, price, preparation_time, available, is_spicy, is_vegetarian, calories) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s)",
            (cat_id, name, desc, price, prep, available, is_spicy, is_veg, calories)
        )
        conn.commit()

    print(f"Inserted {len(food_items_data)} food items")

    # Food ingredients mapping
    # We need ingredient_ids - let's get them first
    cur = conn.cursor()
    cur.execute("SELECT ingredient_id, ingredient_name FROM ingredients")
    ingredient_map = {row[1]: row[0] for row in cur.fetchall()}
    print(f"Ingredient map: {ingredient_map}")

    # Map food ingredients by name
    food_ingredient_map = {
        "Rice": 1, "Vegetables Mix": 2, "Paneer": 3, "Chicken": 4, "Oil": 5,
        "Cheese": 6, "Flour": 7, "Spices": 8, "Tomato": 9, "Onion": 10,
        "Lemon": 11, "Curd": 12, "Mint": 13, "Ginger": 14, "Garlic": 15,
    }

    food_ingredients_data = [
        # Spring Rolls (food_item_id=1)
        (1, food_ingredient_map["Tomato"], 50, "g"),
        (1, food_ingredient_map["Onion"], 30, "g"),
        (1, food_ingredient_map["Ginger"], 2, "g"),
        (1, food_ingredient_map["Garlic"], 3, "g"),
        # Paneer Tikka (food_id=2)
        (2, food_ingredient_map["Paneer"], 200, "g"),
        (2, food_ingredient_map["Spices"], 10, "g"),
        (2, food_ingredient_map["Ginger"], 5, "g"),
        (2, food_ingredient_map["Garlic"], 5, "g"),
        # Gobi Manchurian (food_id=3)
        (3, food_ingredient_map["Vegetables Mix"], 200, "g"),
        (3, food_ingredient_map["Spices"], 15, "g"),
        (3, food_ingredient_map["Ginger"], 5, "g"),
        (3, food_ingredient_map["Garlic"], 5, "g"),
        # Butter Chicken (food_id=4)
        (4, food_ingredient_map["Chicken"], 150, "g"),
        (4, food_ingredient_map["Spices"], 20, "g"),
        (4, food_ingredient_map["Tomato"], 2, "g"),
        (4, food_ingredient_map["Garlic"], 10, "g"),
        # Dal Makhani (food_id=5)
        (5, food_ingredient_map["Spices"], 30, "g"),
        (5, food_ingredient_map["Curd"], 100, "g"),
        # Chicken Curry (food_id=6)
        (6, food_ingredient_map["Chicken"], 200, "g"),
        (6, food_ingredient_map["Spices"], 25, "g"),
        (6, food_ingredient_map["Tomato"], 3, "g"),
        (6, food_ingredient_map["Garlic"], 15, "g"),
        # Veg Fried Rice (food_id=7)
        (7, food_ingredient_map["Rice"], 200, "g"),
        (7, food_ingredient_map["Vegetables Mix"], 100, "g"),
        (7, food_ingredient_map["Spices"], 10, "g"),
        (7, food_ingredient_map["Onion"], 20, "g"),
        (7, food_ingredient_map["Ginger"], 5, "g"),
        # Paneer Fried Rice (food_id=8)
        (8, food_ingredient_map["Paneer"], 200, "g"),
        (8, food_ingredient_map["Rice"], 200, "g"),
        (8, food_ingredient_map["Vegetables Mix"], 100, "g"),
        (8, food_ingredient_map["Spices"], 10, "g"),
        (8, food_ingredient_map["Onion"], 20, "g"),
        # Chicken Fried Rice (food_id=9)
        (9, food_ingredient_map["Chicken"], 200, "g"),
        (9, food_ingredient_map["Rice"], 200, "g"),
        (9, food_ingredient_map["Vegetables Mix"], 100, "g"),
        (9, food_ingredient_map["Spices"], 15, "g"),
        (9, food_ingredient_map["Onion"], 20, "g"),
        # Margherita Pizza (food_id=10)
        (10, food_ingredient_map["Flour"], 200, "g"),
        (10, food_ingredient_map["Cheese"], 100, "g"),
        (10, food_ingredient_map["Tomato"], 150, "g"),
        (10, food_ingredient_map["Spices"], 20, "g"),
        # Peperoni Pizza (food_id=11)
        (11, food_ingredient_map["Flour"], 200, "g"),
        (11, food_ingredient_map["Cheese"], 150, "g"),
        (11, food_ingredient_map["Tomato"], 150, "g"),
        (11, food_ingredient_map["Chicken"], 100, "g"),
        # Classic Cheeseburger (food_id=12)
        (12, food_ingredient_map["Chicken"], 150, "g"),
        (12, food_ingredient_map["Flour"], 50, "g"),
        (12, food_ingredient_map["Cheese"], 30, "g"),
        (12, food_ingredient_map["Onion"], 20, "g"),
        (12, food_ingredient_map["Spices"], 10, "g"),
        # Veg Burger (food_id=13)
        (13, food_ingredient_map["Flour"], 50, "g"),
        (13, food_ingredient_map["Vegetables Mix"], 80, "g"),
        (13, food_ingredient_map["Cheese"], 20, "g"),
        (13, food_ingredient_map["Onion"], 15, "g"),
        (13, food_ingredient_map["Spices"], 5, "g"),
        # Chocolate Brownie (food_id=14)
        (14, food_ingredient_map["Flour"], 100, "g"),
        (14, food_ingredient_map["Cheese"], 50, "g"),
        (14, food_ingredient_map["Spices"], 5, "g"),
        (14, food_ingredient_map["Curd"], 50, "g"),
        # Gulab Jamun (food_id=15)
        (15, food_ingredient_map["Curd"], 100, "g"),
        (15, food_ingredient_map["Spices"], 5, "g"),
        # Cold Coffee (food_id=16)
        (16, food_ingredient_map["Spices"], 5, "g"),
        # Mango Shake (food_id=17)
        (17, food_ingredient_map["Vegetables Mix"], 150, "g"),
        (17, food_ingredient_map["Spices"], 5, "g"),
    ]

    for fi in food_ingredients_data:
        food_item_id, ing_id, qty, unit = fi
        cur = conn.cursor()
        cur.execute(
            "INSERT IGNORE INTO food_ingredients (food_item_id, ingredient_id, quantity_required, unit) VALUES (%s, %s, %s, %s)",
            (food_item_id, ing_id, qty, unit)
        )
        conn.commit()

    print(f"Inserted {len(food_ingredients_data)} food ingredient mappings")

    # Users
    users_data = [
        ("Admin User", "admin@restaurant.com", "5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d15bc2", 2, "9876543210", "Restaurant Office", 1),
        ("Kitchen Manager", "kitchen@restaurant.com", "5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d15bc2", 3, "9876543211", "Kitchen Office", 1),
        ("Customer One", "customer1@restaurant.com", "5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d15bc2", 1, "9876543212", "Customer Address 1", 1),
        ("Customer Two", "customer2@restaurant.com", "5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d15bc2", 1, "9876543213", "Customer Address 2", 1),
    ]

    for user in users_data:
        name, email, pw_hash, role_id, phone, address, is_active = user
        cur = conn.cursor()
        cur.execute(
            "INSERT IGNORE INTO users (name, email, password_hash, role_id, phone, address, is_active) VALUES (%s, %s, %s, %s, %s, %s, %s)",
            (name, email, pw_hash, role_id, phone, address, is_active)
        )
        conn.commit()

    print(f"Inserted {len(users_data)} users")

    # Kitchen staff
    kitchen_staff_data = [
        ("Chef Rajesh", "North Indian", "AVAILABLE", 0, "2024-01-15"),
        ("Chef Pooja", "South Indian", "AVAILABLE", 0, "2024-02-20"),
        ("Chef Vikram", "Chinese", "AVAILABLE", 0, "2024-03-10"),
        ("Chef Anil", "Continental", "BUSY", 3, "2024-01-20"),
    ]

    for ks in kitchen_staff_data:
        name, spec, availability, workload, hire_date = ks
        # Map availability string to is_available tinyint
        is_avail = 1 if availability == "AVAILABLE" else 0
        # Map specialization to enum
        spec_map = {
            "North Indian": "GENERAL",
            "South Indian": "GENERAL",
            "Chinese": "GENERAL",
            "Continental": "GENERAL",
        }
        mapped_spec = spec_map.get(spec, "GENERAL")
        cur = conn.cursor()
        cur.execute(
            "INSERT IGNORE INTO kitchen_staff (specialization, is_available, max_concurrent_tasks, current_task_count, hire_date, is_active) VALUES (%s, %s, %s, %s, %s, %s)",
            (mapped_spec, is_avail, 3, 0, hire_date, 1)
        )
        conn.commit()

    print(f"Inserted {len(kitchen_staff_data)} kitchen staff")

    # Re-enable foreign key checks
    with conn.cursor() as cur:
        cur.execute("SET FOREIGN_KEY_CHECKS=1")
        conn.commit()

    conn.close()
    print("\nImport complete successfully!")

except Exception as e:
    print(f"Error: {e}")
    import traceback
    traceback.print_exc()
