CREATE DATABASE IF NOT EXISTS ecommerce_catalog_db;
USE ecommerce_catalog_db;

CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    description TEXT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    qty INT NOT NULL DEFAULT 0,
    image_url VARCHAR(600) NOT NULL,
    category_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    total_amount DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    payment_token VARCHAR(255) NOT NULL,
    status VARCHAR(50) DEFAULT 'COMPLETED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO categories (name) VALUES
('Electronics'),
('Fashion'),
('Footwear'),
('Home Appliances'),
('Books'),
('Accessories')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO products (name, description, price, qty, image_url, category_id)
SELECT 'AeroBook Slim Laptop', 'A lightweight productivity laptop with fast storage, clear display, and dependable battery life for students and professionals.', 54999.00, 8, 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=900&q=80', id FROM categories WHERE name='Electronics'
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO products (name, description, price, qty, image_url, category_id)
SELECT 'PulseFit Running Shoes', 'Comfortable running shoes with cushioned soles, breathable mesh, and durable grip for everyday workouts.', 1999.00, 4, 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80', id FROM categories WHERE name='Footwear'
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO products (name, description, price, qty, image_url, category_id)
SELECT 'Urban Denim Jacket', 'A modern denim jacket with a clean fit, sturdy stitching, and versatile styling for casual outfits.', 2499.00, 14, 'https://images.unsplash.com/photo-1543076447-215ad9ba6923?auto=format&fit=crop&w=900&q=80', id FROM categories WHERE name='Fashion'
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO products (name, description, price, qty, image_url, category_id)
SELECT 'Smart Home Blender', 'A powerful blender for smoothies, sauces, and daily kitchen prep with multiple speed controls.', 3299.00, 6, 'https://images.unsplash.com/photo-1570222094114-d054a817e56b?auto=format&fit=crop&w=900&q=80', id FROM categories WHERE name='Home Appliances'
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO products (name, description, price, qty, image_url, category_id)
SELECT 'Java Web Development Guide', 'A practical book covering servlet basics, JDBC, CRUD workflows, and project-based Java web application design.', 699.00, 20, 'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=900&q=80', id FROM categories WHERE name='Books'
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO products (name, description, price, qty, image_url, category_id)
SELECT 'Everyday Wireless Earbuds', 'Compact earbuds with balanced audio, quick pairing, and a portable charging case for daily listening.', 1499.00, 3, 'https://images.unsplash.com/photo-1606220945770-b5b6c2c55bf1?auto=format&fit=crop&w=900&q=80', id FROM categories WHERE name='Accessories'
ON DUPLICATE KEY UPDATE name = VALUES(name);
