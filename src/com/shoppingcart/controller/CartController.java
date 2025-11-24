package com.shoppingcart.controller;

import com.shoppingcart.model.CartItem;
import com.shoppingcart.model.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * CartController - Manages shopping cart business logic
 */
public class CartController {

    private ObservableList<CartItem> cartItems;

    public CartController() {
        this.cartItems = FXCollections.observableArrayList();
    }

    /**
     * Add product to cart
     * If product exists, increase quantity
     */
    public boolean addToCart(Product product) {
        if (product == null) {
            return false;
        }

        // Check stock
        if (product.getStockQuantity() <= 0) {
            System.out.println("Product out of stock!");
            return false;
        }

        // Check if product already in cart
        for (CartItem item : cartItems) {
            if (item.getProductId() == product.getProductId()) {
                item.setQuantity(item.getQuantity() + 1);
                item.setSubtotal(item.getPrice() * item.getQuantity());
                return true;
            }
        }

        // Add new item
        CartItem newItem = new CartItem(
                product.getProductId(),
                product.getProductName(),
                product.getPrice(),
                1,
                product.getPrice()
        );

        cartItems.add(newItem);
        return true;
    }

    /**
     * Remove item from cart
     */
    public boolean removeFromCart(CartItem item) {
        return cartItems.remove(item);
    }

    /**
     * Update item quantity
     */
    public void updateQuantity(CartItem item, int newQuantity) {
        if (newQuantity <= 0) {
            removeFromCart(item);
        } else {
            item.setQuantity(newQuantity);
            item.setSubtotal(item.getPrice() * newQuantity);
        }
    }

    /**
     * Clear all items from cart
     */
    public void clearCart() {
        cartItems.clear();
    }

    /**
     * Calculate total amount
     */
    public double calculateTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getSubtotal();
        }
        return total;
    }

    /**
     * Get cart items
     */
    public ObservableList<CartItem> getCartItems() {
        return cartItems;
    }

    /**
     * Check if cart is empty
     */
    public boolean isEmpty() {
        return cartItems.isEmpty();
    }

    /**
     * Get cart item count
     */
    public int getItemCount() {
        int total = 0;
        for (CartItem item : cartItems) {
            total += item.getQuantity();
        }
        return total;
    }
}