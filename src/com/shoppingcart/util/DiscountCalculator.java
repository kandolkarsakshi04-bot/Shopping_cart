package com.shoppingcart.util;

/**
 * DiscountCalculator - Handles discount calculation logic
 */
public class DiscountCalculator {

    /**
     * Calculate discount based on total amount
     * Rules:
     * - 15% discount for orders > ₹50,000
     * - 10% discount for orders > ₹20,000
     * - 5% discount for orders > ₹10,000
     * - No discount otherwise
     */
    public static double calculateDiscount(double totalAmount) {
        if (totalAmount > 50000) {
            return totalAmount * 0.15;
        } else if (totalAmount > 20000) {
            return totalAmount * 0.10;
        } else if (totalAmount > 10000) {
            return totalAmount * 0.05;
        }
        return 0;
    }

    /**
     * Get discount percentage
     */
    public static double getDiscountPercentage(double totalAmount) {
        if (totalAmount > 50000) {
            return 15.0;
        } else if (totalAmount > 20000) {
            return 10.0;
        } else if (totalAmount > 10000) {
            return 5.0;
        }
        return 0;
    }

    /**
     * Calculate final amount after discount
     */
    public static double calculateFinalAmount(double totalAmount) {
        double discount = calculateDiscount(totalAmount);
        return totalAmount - discount;
    }
}