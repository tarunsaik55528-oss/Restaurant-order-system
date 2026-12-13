package com.restaurant.service;

import com.restaurant.model.Payment;

/**
 * Payment Service - Handles simulated payment processing.
 * Demonstrates: Methods, encapsulation of business logic, controlled state transitions.
 *
 * NOTE: This is a SIMULATED payment gateway - no real card numbers, OTP, or sensitive
 * data is processed. All payment methods simulate success for demo purposes.
 *
 * Payment processing rules:
 * - CASH: Success after order confirmation (paid on delivery)
 * - UPI: Simulated success (mock UPI transaction)
 * - CARD: Simulated success (mock card transaction - no real card data)
 * - NETBANKING: Simulated success
 *
 * Transaction reference pattern: TXN-YYYYMMDD-XXXXXX
 * (e.g., TXN-20261211-123456)
 */
public class PaymentService {

    // Payment reference prefix pattern
    private static final String TXN_PREFIX = "TXN-";

    /**
     * Process a payment simulation based on the payment method.
     * This simulates a payment gateway - in a real app, this would integrate
     * with Stripe, Razorpay, PayPal, etc. but for this demo, all methods
     * simulate success without handling real sensitive data.
     *
     * @param orderTotal   The order grand total amount to charge
     * @param paymentMethod The payment method (CASH, UPI, CARD, NETBANKING)
     * @return Payment object with simulated payment result
     *           - paymentStatus: "SUCCESS" or "FAILED"
     *           - transactionReference: Generated TXN-YYYYMMDD-XXXXXX pattern
     *           - amount: The charged amount
     *           - paidAt: Timestamp of payment completion
     */
    public Payment processPayment(double orderTotal, String paymentMethod) {
        Payment payment = new Payment();
        payment.setAmount(orderTotal);
        payment.setPaymentMethod(paymentMethod.toUpperCase());

        // Simulate payment processing based on method
        boolean success = false;

        switch (paymentMethod.toUpperCase()) {
            case "CASH":
                // CASH: Success - paid on delivery confirmation
                payment.setPaymentStatus("SUCCESS");
                success = true;
                break;

            case "UPI":
                // UPI: Simulated success (mock UPI/PhonePe/Google Pay transaction)
                payment.setPaymentStatus("SUCCESS");
                success = true;
                break;

            case "CARD":
                // CARD: Simulated success (mock Credit/Debit Card transaction)
                // NOTE: No actual card numbers, CVV, or OTP are processed.
                // This is purely a demo simulation.
                payment.setPaymentStatus("SUCCESS");
                success = true;
                break;

            case "NETBANKING":
                // NETBANKING: Simulated success (mock Internet Banking transaction)
                payment.setPaymentStatus("SUCCESS");
                success = true;
                break;

            default:
                // Unknown payment method - treat as failed
                payment.setPaymentStatus("FAILED");
                success = false;
                break;
        }

        if (success) {
            // Generate transaction reference: TXN-YYYYMMDD-XXXXXX
            String datePart = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
            // Generate a random-looking 6-digit suffix using order total as string
            String totalStr = Double.toString(orderTotal);
            int suffix = Math.abs(totalStr.hashCode() % 1000000);
            String suffixStr = String.format("%06d", suffix);
            payment.setTransactionId(TXN_PREFIX + datePart + "-" + suffixStr);

            // Set paid timestamp
            payment.setPaidAt(java.time.LocalDateTime.now());
        }

        return payment;
    }

    /**
     * Get the transaction reference prefix used by this service.
     *
     * @return "TXN-" prefix
     */
    public static String getTxnPrefix() {
        return TXN_PREFIX;
    }

    /**
     * Check if the payment status indicates success.
     *
     * @param paymentStatus The payment status string
     * @return true if "SUCCESS"
     */
    public boolean isSuccessful(String paymentStatus) {
        return "SUCCESS".equals(paymentStatus);
    }

    /**
     * Check if the payment status indicates failure.
     *
     * @param paymentStatus The payment status string
     * @return true if "FAILED"
     */
    public boolean isFailed(String paymentStatus) {
        return "FAILED".equals(paymentStatus);
    }

    /**
     * Get all available payment methods as a list of display names.
     *
     * @return List of payment method display names
     */
    public java.util.List<String> getPaymentMethods() {
        java.util.List<String> methods = new java.util.ArrayList<>();
        methods.add("CASH - Cash on Delivery");
        methods.add("UPI - UPI/PhonePe/Google Pay");
        methods.add("CARD - Credit/Debit Card");
        methods.add("NETBANKING - Internet Banking");
        return methods;
    }

    /**
     * Get display name for a payment method.
     *
     * @param paymentMethod The payment method code
     * @return Human-readable display name, or the method code if not recognized
     */
    public String getPaymentMethodDisplayName(String paymentMethod) {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        map.put("CASH", "Cash on Delivery");
        map.put("UPI", "UPI/PhonePe/Google Pay");
        map.put("CARD", "Credit/Debit Card");
        map.put("NETBANKING", "Internet Banking");

        return map.getOrDefault(paymentMethod.toUpperCase(), paymentMethod);
    }

    /**
     * Get description for a payment status.
     *
     * @param paymentStatus The payment status code
     * @return Human-readable description
     */
    public String getPaymentStatusDescription(String paymentStatus) {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        map.put("PENDING", "Payment is being processed");
        map.put("SUCCESS", "Payment completed successfully");
        map.put("FAILED", "Payment failed");
        map.put("REFUNDED", "Payment has been refunded");

        return map.getOrDefault(paymentStatus, paymentStatus);
    }
}