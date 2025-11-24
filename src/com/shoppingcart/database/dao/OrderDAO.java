package com.shoppingcart.database.dao;

import com.shoppingcart.database.DatabaseConnection;
import com.shoppingcart.model.CartItem;
import com.shoppingcart.model.Order;

import java.sql.*;
import java.util.List;

/**
 * OrderDAO - Data Access Object for Order operations
 * Handles all database operations for orders
 */
public class OrderDAO {

    /**
     * Create a new order with order details
     * Returns the generated order ID
     */
    public int createOrder(Order order, List<CartItem> cartItems) {
        Connection conn = null;
        int orderId = 0;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // Insert order
            String orderQuery = "INSERT INTO orders (customer_id, total_amount, discount_amount, final_amount, status) " +
                    "VALUES (?, ?, ?, ?, ?)";
            PreparedStatement orderStmt = conn.prepareStatement(orderQuery, Statement.RETURN_GENERATED_KEYS);

            orderStmt.setInt(1, order.getCustomerId());
            orderStmt.setDouble(2, order.getTotalAmount());
            orderStmt.setDouble(3, order.getDiscountAmount());
            orderStmt.setDouble(4, order.getFinalAmount());
            orderStmt.setString(5, "Completed");

            orderStmt.executeUpdate();

            // Get generated order ID
            ResultSet rs = orderStmt.getGeneratedKeys();
            if (rs.next()) {
                orderId = rs.getInt(1);
            }

            // Insert order details
            String detailQuery = "INSERT INTO order_details (order_id, product_id, quantity, price, subtotal) " +
                    "VALUES (?, ?, ?, ?, ?)";
            PreparedStatement detailStmt = conn.prepareStatement(detailQuery);

            for (CartItem item : cartItems) {
                detailStmt.setInt(1, orderId);
                detailStmt.setInt(2, item.getProductId());
                detailStmt.setInt(3, item.getQuantity());
                detailStmt.setDouble(4, item.getPrice());
                detailStmt.setDouble(5, item.getSubtotal());
                detailStmt.executeUpdate();
            }

            conn.commit(); // Commit transaction
            System.out.println("✓ Order created successfully! Order ID: " + orderId);

        } catch (SQLException e) {
            System.err.println("Error creating order: " + e.getMessage());
            try {
                if (conn != null) {
                    conn.rollback(); // Rollback on error
                    System.err.println("Transaction rolled back.");
                }
            } catch (SQLException ex) {
                System.err.println("Error rolling back transaction: " + ex.getMessage());
            }
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true); // Reset auto-commit
                }
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit: " + e.getMessage());
            }
        }

        return orderId;
    }

    /**
     * Get order by ID
     */
    public Order getOrderById(int orderId) {
        String query = "SELECT * FROM orders WHERE order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Order(
                        rs.getInt("order_id"),
                        rs.getInt("customer_id"),
                        rs.getTimestamp("order_date").toLocalDateTime(),
                        rs.getDouble("total_amount"),
                        rs.getDouble("discount_amount"),
                        rs.getDouble("final_amount"),
                        rs.getString("status")
                );
            }

        } catch (SQLException e) {
            System.err.println("Error fetching order: " + e.getMessage());
        }

        return null;
    }

    /**
     * Update order status
     */
    public boolean updateOrderStatus(int orderId, String status) {
        String query = "UPDATE orders SET status = ? WHERE order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, status);
            stmt.setInt(2, orderId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error updating order status: " + e.getMessage());
            return false;
        }
    }

    /**
     * List orders for a specific customer ordered by newest first.
     */
    public java.util.List<Order> getOrdersByCustomerId(int customerId) {
        java.util.List<Order> orders = new java.util.ArrayList<>();
        String query = "SELECT * FROM orders WHERE customer_id = ? ORDER BY order_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                orders.add(new Order(
                        rs.getInt("order_id"),
                        rs.getInt("customer_id"),
                        rs.getTimestamp("order_date").toLocalDateTime(),
                        rs.getDouble("total_amount"),
                        rs.getDouble("discount_amount"),
                        rs.getDouble("final_amount"),
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            System.err.println("Error fetching orders for customer: " + e.getMessage());
        }

        return orders;
    }
}