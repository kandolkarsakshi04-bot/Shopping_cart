-- Shopping Cart Database Schema
-- Run this script to create all necessary tables

-- Create database (if it doesn't exist)
CREATE DATABASE IF NOT EXISTS shopping_cart_db;
USE shopping_cart_db;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    role VARCHAR(20) DEFAULT 'customer'
);

-- Create products table with image_url
CREATE TABLE IF NOT EXISTS products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(100),
    price DECIMAL(10, 2) NOT NULL,
    stock_quantity INT DEFAULT 0,
    description TEXT,
    image_url VARCHAR(500)
);

-- Create orders table
CREATE TABLE IF NOT EXISTS orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10, 2) NOT NULL,
    discount_amount DECIMAL(10, 2) DEFAULT 0,
    final_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(50) DEFAULT 'Pending',
    FOREIGN KEY (customer_id) REFERENCES users(user_id)
);

-- Create order_details table
CREATE TABLE IF NOT EXISTS order_details (
    detail_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- Insert default users
INSERT IGNORE INTO users (username, password, email, role) 
VALUES 
    ('admin', 'admin123', 'admin@shoppingcart.com', 'admin'),
    ('customer', 'customer123', 'customer@shoppingcart.com', 'customer');

-- Sample products (optional - for testing)
INSERT IGNORE INTO products (name, category, price, stock_quantity, description, image_url) 
VALUES 
    ('Laptop', 'Electronics', 50000.00, 10, 'High-performance laptop', ''),
    ('Smartphone', 'Electronics', 25000.00, 20, 'Latest smartphone model', ''),
    ('Headphones', 'Electronics', 3000.00, 15, 'Wireless headphones', ''),
    ('T-Shirt', 'Clothing', 500.00, 50, 'Cotton t-shirt', ''),
    ('Jeans', 'Clothing', 1500.00, 30, 'Denim jeans', '');

