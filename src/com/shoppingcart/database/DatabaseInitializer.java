package com.shoppingcart.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DatabaseInitializer - Creates database tables if they don't exist
 */
public class DatabaseInitializer {

    /**
     * Initialize database tables
     */
    public static void initializeDatabase() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Create users table
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "user_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "password VARCHAR(255) NOT NULL, " +
                    "email VARCHAR(100), " +
                    "role VARCHAR(20) DEFAULT 'customer'" +
                    ")";
            stmt.execute(createUsersTable);
            System.out.println("✓ Users table created/verified");

            // Create products table with image_url
            String createProductsTable = "CREATE TABLE IF NOT EXISTS products (" +
                    "product_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(255) NOT NULL, " +
                    "category VARCHAR(100), " +
                    "price DECIMAL(10, 2) NOT NULL, " +
                    "stock_quantity INT DEFAULT 0, " +
                    "description TEXT, " +
                    "image_url VARCHAR(500)" +
                    ")";
            stmt.execute(createProductsTable);
            System.out.println("✓ Products table created/verified");

            // Add image_url column if it doesn't exist (for existing databases)
            try {
                String alterProducts = "ALTER TABLE products ADD COLUMN image_url VARCHAR(500)";
                stmt.execute(alterProducts);
                System.out.println("✓ Added image_url column to products table");
            } catch (SQLException e) {
                // Column already exists, ignore
            }

            // Create orders table
            String createOrdersTable = "CREATE TABLE IF NOT EXISTS orders (" +
                    "order_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "customer_id INT NOT NULL, " +
                    "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "total_amount DECIMAL(10, 2) NOT NULL, " +
                    "discount_amount DECIMAL(10, 2) DEFAULT 0, " +
                    "final_amount DECIMAL(10, 2) NOT NULL, " +
                    "status VARCHAR(50) DEFAULT 'Pending', " +
                    "FOREIGN KEY (customer_id) REFERENCES users(user_id)" +
                    ")";
            stmt.execute(createOrdersTable);
            System.out.println("✓ Orders table created/verified");

            // Create order_details table
            String createOrderDetailsTable = "CREATE TABLE IF NOT EXISTS order_details (" +
                    "detail_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "order_id INT NOT NULL, " +
                    "product_id INT NOT NULL, " +
                    "quantity INT NOT NULL, " +
                    "price DECIMAL(10, 2) NOT NULL, " +
                    "subtotal DECIMAL(10, 2) NOT NULL, " +
                    "FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (product_id) REFERENCES products(product_id)" +
                    ")";
            stmt.execute(createOrderDetailsTable);
            System.out.println("✓ Order details table created/verified");

            // Insert default admin user if not exists
            String insertAdmin = "INSERT IGNORE INTO users (username, password, email, role) " +
                    "VALUES ('admin', 'admin123', 'admin@shoppingcart.com', 'admin')";
            stmt.execute(insertAdmin);

            // Insert default customer user if not exists
            String insertCustomer = "INSERT IGNORE INTO users (username, password, email, role) " +
                    "VALUES ('customer', 'customer123', 'customer@shoppingcart.com', 'customer')";
            stmt.execute(insertCustomer);

            System.out.println("✓ Default users created/verified");

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

