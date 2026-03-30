USE enterprise_canteen;

TRUNCATE TABLE dish_nutrition;
TRUNCATE TABLE ingredient_nutrition;
TRUNCATE TABLE dish_ingredient;
TRUNCATE TABLE ingredient;
TRUNCATE TABLE dish;
TRUNCATE TABLE dish_spec;
TRUNCATE TABLE dish_category;
TRUNCATE TABLE sys_role_menu;
TRUNCATE TABLE sys_menu;
TRUNCATE TABLE sys_user_role;
TRUNCATE TABLE sys_role;
TRUNCATE TABLE sys_user;

INSERT INTO sys_user (id, username, password, nickname, status, deleted)
VALUES
    (1, 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'System Admin', 1, 0),
    (2, 'operator', 'ec6e1c25258002eb1c67d15c7f45da7945fa4c58778fd7d88faa5e53e3b4698d', 'Operations User', 1, 0),
    (3, 'viewer', '65375049b9e4d7cad6c9ba286fdeb9394b28135a3e84136404cfccfdcc438894', 'Read Only User', 1, 0);

INSERT INTO sys_role (id, role_code, role_name, status)
VALUES
    (1, 'ADMIN', 'System Admin', 1),
    (2, 'OPERATOR', 'Operations User', 1),
    (3, 'VIEWER', 'Read Only User', 1);

INSERT INTO sys_user_role (id, user_id, role_id)
VALUES
    (1, 1, 1),
    (2, 2, 2),
    (3, 3, 3);

INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, route_path, permission_code, sort_no, status, deleted)
VALUES
    (1, 0, 'Dish View', 'BUTTON', '/api/dish/**', 'dish:view', 1, 1, 0),
    (2, 0, 'Dish Write', 'BUTTON', '/api/dish/**', 'dish:write', 2, 1, 0),
    (3, 0, 'Ingredient View', 'BUTTON', '/api/dish/ingredients/**', 'ingredient:view', 3, 1, 0),
    (4, 0, 'Ingredient Write', 'BUTTON', '/api/dish/ingredients/**', 'ingredient:write', 4, 1, 0),
    (5, 0, 'Import Execute', 'BUTTON', '/api/import/**', 'import:execute', 5, 1, 0),
    (6, 0, 'Export View', 'BUTTON', '/api/export/**', 'export:view', 6, 1, 0),
    (7, 0, 'Nutrition View', 'BUTTON', '/api/dish/items/*/nutrition', 'nutrition:view', 7, 1, 0),
    (8, 0, 'Nutrition Calculate', 'BUTTON', '/api/dish/items/*/nutrition/calculate', 'nutrition:calculate', 8, 1, 0),
    (9, 0, 'Upload Image', 'BUTTON', '/api/upload/**', 'upload:image', 9, 1, 0);

INSERT INTO sys_role_menu (id, role_id, menu_id)
VALUES
    (1, 1, 1),
    (2, 1, 2),
    (3, 1, 3),
    (4, 1, 4),
    (5, 1, 5),
    (6, 1, 6),
    (7, 1, 7),
    (8, 1, 8),
    (9, 1, 9),
    (10, 2, 1),
    (11, 2, 2),
    (12, 2, 3),
    (13, 2, 7),
    (14, 2, 8),
    (15, 2, 9),
    (16, 3, 1),
    (17, 3, 3),
    (18, 3, 7);

INSERT INTO dish_category (id, category_code, category_name, sort_no, status, remark, created_by, updated_by, deleted)
VALUES
    (1, 'HOT_DISH', 'Hot Dish', 1, 1, 'regular hot dish category', 1, 1, 0),
    (2, 'COLD_DISH', 'Cold Dish', 2, 1, 'regular cold dish category', 1, 1, 0),
    (3, 'SOUP', 'Soup', 3, 0, 'soup category', 1, 1, 0);

INSERT INTO dish_spec (id, spec_code, spec_name, portion_weight, sort_no, status, remark, created_by, updated_by, deleted)
VALUES
    (1, 'STANDARD', 'Standard', 250.00, 1, 1, 'default standard portion', 1, 1, 0),
    (2, 'SMALL', 'Small', 180.00, 2, 1, 'small portion for light meals', 1, 1, 0),
    (3, 'LARGE', 'Large', 350.00, 3, 0, 'large portion for extra meals', 1, 1, 0);

INSERT INTO dish (id, dish_code, dish_name, category_id, spec_id, price, description, image_url, status, deleted, created_by, updated_by)
VALUES
    (1, 'DISH_BRAISED_BEEF', 'Braised Beef', 1, 1, 28.00, 'classic beef dish', '/images/dish/braised-beef.jpg', 1, 0, 1, 1),
    (2, 'DISH_COLD_CUCUMBER', 'Cold Cucumber', 2, 2, 12.00, 'refreshing cold cucumber', '/images/dish/cold-cucumber.jpg', 1, 0, 1, 1),
    (3, 'DISH_TOMATO_SOUP', 'Tomato Soup', 3, 1, 10.00, 'daily tomato soup', '/images/dish/tomato-soup.jpg', 0, 0, 1, 1);

INSERT INTO ingredient (id, ingredient_code, ingredient_name, unit, status, deleted, created_by, updated_by)
VALUES
    (1, 'ING_BEEF', 'Beef', 'g', 1, 0, 1, 1),
    (2, 'ING_SOY_SAUCE', 'Soy Sauce', 'ml', 1, 0, 1, 1),
    (3, 'ING_CUCUMBER', 'Cucumber', 'g', 1, 0, 1, 1),
    (4, 'ING_GARLIC', 'Garlic', 'g', 1, 0, 1, 1),
    (5, 'ING_TOMATO', 'Tomato', 'g', 1, 0, 1, 1),
    (6, 'ING_EGG', 'Egg', 'g', 1, 0, 1, 1);

INSERT INTO dish_ingredient (id, dish_id, ingredient_id, weight, unit, remark, deleted, created_by, updated_by)
VALUES
    (1, 1, 1, 200.00, 'g', 'main protein', 0, 1, 1),
    (2, 1, 2, 20.00, 'ml', 'seasoning sauce', 0, 1, 1),
    (3, 2, 3, 180.00, 'g', 'main vegetable', 0, 1, 1),
    (4, 2, 4, 10.00, 'g', 'smashed garlic flavor', 0, 1, 1),
    (5, 3, 5, 150.00, 'g', 'soup base', 0, 1, 1),
    (6, 3, 6, 80.00, 'g', 'egg mixture', 0, 1, 1);

INSERT INTO ingredient_nutrition (id, ingredient_id, nutrition_basis, energy, protein, fat, carbohydrate, sodium, calcium, iron, vitamin_c, dietary_fiber, deleted, created_by, updated_by)
VALUES
    (1, 1, 'PER_100G', 250.0000, 26.0000, 15.0000, 0.0000, 72.0000, 18.0000, 2.6000, 0.0000, 0.0000, 0, 1, 1),
    (2, 2, 'PER_100G', 53.0000, 8.1000, 0.6000, 4.9000, 5493.0000, 33.0000, 1.5000, 0.0000, 0.8000, 0, 1, 1),
    (3, 3, 'PER_100G', 15.0000, 0.7000, 0.1000, 3.6000, 2.0000, 16.0000, 0.3000, 2.8000, 0.5000, 0, 1, 1),
    (4, 4, 'PER_100G', 149.0000, 6.4000, 0.5000, 33.1000, 17.0000, 181.0000, 1.7000, 31.2000, 2.1000, 0, 1, 1),
    (5, 5, 'PER_100G', 18.0000, 0.9000, 0.2000, 3.9000, 5.0000, 10.0000, 0.3000, 14.0000, 1.2000, 0, 1, 1),
    (6, 6, 'PER_100G', 144.0000, 13.3000, 8.8000, 2.8000, 131.0000, 56.0000, 2.0000, 0.0000, 0.0000, 0, 1, 1);