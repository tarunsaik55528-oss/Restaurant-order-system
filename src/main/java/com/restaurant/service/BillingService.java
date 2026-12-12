package com.restaurant.service;

/**
 * Billing Service - Handles all price calculations for orders.
 * Demonstrates: Methods, encapsulation of business logic, backend price calculation.
 *
 * CRITICAL: All price calculations happen on the server side.
 * Never trust client-submitted prices, subtotals, tax, or grand totals.
 * The frontend may display prices, but all financial computations are done here.
 *
 * Tax rate: 5% (CartService.TAX_RATE = 0.05, matching Phase 3)
 * Delivery fee: Fixed based on order value
 * Discount: Calculated based on order subtotal
 * Grand total: subtotal + tax + delivery - discount
 */
public class BillingService {

    // Tax rate @ 5% - matching CartService.TAX_RATE from Phase 3
    // This ensures consistency across the application
    private static final double TAX_RATE = 0.05;

    // Minimum delivery fee for orders below threshold
    private static final double MINIMUM_DELIVERY_FEE = 10.00;

    // Free delivery threshold - orders above this get free delivery
    private static final double FREE_DELIVERY_THRESHOLD = 150.00;

    // Discount tiers based on subtotal
    // subtotal < 50: no discount
    // subtotal >= 50 and < 100: 5% discount
    // subtotal >= 100 and < 200: 10% discount
    // subtotal >= 200: 15% discount
    private static final double DISCOUNT_50 = 50.00;
    private static final double DISCOUNT_100 = 100.00;
    private static final double DISCOUNT_200 = 200.00;

    private static final double DISCOUNT_RATE_5 = 0.05;
    private static final double DISCOUNT_RATE_10 = 0.10;
    private static final double DISCOUNT_RATE_15 = 0.15;

    /**
     * Calculate subtotal from a list of cart/order items.
     * Sums up unitPrice * quantity for each item.
     * All prices come from the database (unitPrice field), never from client input.
     *
     * @param items List of OrderItem or CartItem objects
     * @return Calculated subtotal (rounded to 2 decimal places)
     */
    public double calculateSubtotal(java.util.List<?> items) {
        double subtotal = 0.0;
        for (Object item : items) {
            if (item instanceof com.restaurant.model.OrderItem) {
                com.restaurant.model.OrderItem orderItem = (com.restaurant.model.OrderItem) item;
                subtotal += orderItem.getUnitPrice() * orderItem.getQuantity();
            } else if (item instanceof com.restaurant.model.CartItem) {
                com.restaurant.model.CartItem cartItem = (com.restaurant.model.CartItem) item;
                subtotal += cartItem.getUnitPrice() * cartItem.getQuantity();
            }
        }
        return Math.round(subtotal * 100.0) / 100.0; // Round to 2 decimal places
    }

    /**
     * Calculate tax amount at 5% rate on the subtotal.
     *
     * @param subtotal The order subtotal
     * @return Tax amount rounded to 2 decimal places
     */
    public double calculateTax(double subtotal) {
        double tax = subtotal * TAX_RATE;
        return Math.round(tax * 100.0) / 100.0; // Round to 2 decimal places
    }

    /**
     * Calculate delivery fee based on order value.
     * - Orders >= FREE_DELIVERY_THRESHOLD: ₹0.00 (free delivery)
     * - Orders < FREE_DELIVERY_THRESHOLD: MINIMUM_DELIVERY_FEE
     *
     * @param subtotal The order subtotal (used to determine fee)
     * @return Delivery fee, either MINIMUM_DELIVERY_FEE or 0.00
     */
    public double calculateDeliveryFee(double subtotal) {
        if (subtotal >= FREE_DELIVERY_THRESHOLD) {
            return 0.00; // Free delivery
        } else {
            return MINIMUM_DELIVERY_FEE;
        }
    }

    /**
     * Calculate discount based on order subtotal tiers.
     * - subtotal < 50: no discount (0.00)
     * - subtotal >= 50 and < 100: 5% discount
     * - subtotal >= 100 and < 200: 10% discount
     * - subtotal >= 200: 15% discount
     *
     * @param subtotal The order subtotal
     * @return Discount amount rounded to 2 decimal places
     */
    public double calculateDiscount(double subtotal) {
        double discount = 0.0;

        if (subtotal >= DISCOUNT_200) {
            discount = subtotal * DISCOUNT_RATE_15; // 15%
        } else if (subtotal >= DISCOUNT_100) {
            discount = subtotal * DISCOUNT_RATE_10; // 10%
        } else if (subtotal >= DISCOUNT_50) {
            discount = subtotal * DISCOUNT_RATE_5; // 5%
        } else {
            discount = 0.00; // No discount below 50
        }

        return Math.round(discount * 100.0) / 100.0; // Round to 2 decimal places
    }

    /**
     * Calculate grand total: subtotal + tax + deliveryFee - discount.
     * All values are already rounded to 2 decimal places from individual calculations.
     *
     * @param subtotal       The order subtotal
     * @param taxAmount      The calculated tax amount
     * @param discountAmount The calculated discount amount
     * @param deliveryFee    The delivery fee
     * @return Grand total rounded to 2 decimal places
     */
    public double calculateGrandTotal(double subtotal, double taxAmount, double discountAmount, double deliveryFee) {
        double grandTotal = subtotal + taxAmount + deliveryFee - discountAmount;
        return Math.round(grandTotal * 100.0) / 100.0; // Final rounding to 2 decimal places
    }

    /**
     * Generate a formatted bill/text representation of the order.
     * Useful for receipts, display, or logging.
     *
     * @param subtotal       Order subtotal
     * @param taxAmount      Order tax amount
     * @param discountAmount Order discount amount
     * @param deliveryFee    Delivery fee
     * @param grandTotal     Grand total
     * @return Formatted bill string
     */
    public String generateBill(double subtotal, double taxAmount, double discountAmount,
                               double deliveryFee, double grandTotal) {
        StringBuilder bill = new StringBuilder();
        bill.append("=== RESTAURANT BILL ===\n");
        bill.append(String.format("Subtotal: ₹%.2f\n", subtotal));
        bill.append(String.format("Tax (5%%): ₹%.2f\n", taxAmount));
        bill.append(String.format("Delivery: ₹%.2f\n", deliveryFee));
        bill.append(String.format("Discount: ₹%.2f\n", discountAmount));
        bill.append("-----------------------\n");
        bill.append(String.format("Grand Total: ₹%.2f\n", grandTotal));
        bill.append("=== END BILL ===\n");
        return bill.toString();
    }

    /**
     * Get the tax rate used by this billing service.
     *
     * @return Tax rate as double (0.05 = 5%)
     */
    public double getTaxRate() {
        return TAX_RATE;
    }

    /**
     * Get formatted subtotal as currency string.
     *
     * @param subtotal Subtotal amount
     * @return Formatted as "₹XX.XX"
     */
    public String formatSubtotal(double subtotal) {
        return String.format("₹%.2f", subtotal);
    }

    /**
     * Get formatted tax amount as currency string.
     *
     * @param taxAmount Tax amount
     * @return Formatted as "₹XX.XX"
     */
    public String formatTax(double taxAmount) {
        return String.format("₹%.2f", taxAmount);
    }

    /**
     * Get formatted delivery fee as currency string.
     *
     * @param deliveryFee Delivery fee
     * @return Formatted as "₹XX.XX"
     */
    public String formatDeliveryFee(double deliveryFee) {
        return String.format("₹%.2f", deliveryFee);
    }

    /**
     * Get formatted discount amount as currency string.
     *
     * @param discountAmount Discount amount
     * @return Formatted as "₹XX.XX"
     */
    public String formatDiscount(double discountAmount) {
        return String.format("₹%.2f", discountAmount);
    }

    /**
     * Get formatted grand total as currency string.
     *
     * @param grandTotal Grand total
     * @return Formatted as "₹XX.XX"
     */
    public String formatGrandTotal(double grandTotal) {
        return String.format("₹%.2f", grandTotal);
    }
}