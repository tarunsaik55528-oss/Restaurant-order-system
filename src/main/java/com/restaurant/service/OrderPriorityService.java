package com.restaurant.service;

import com.restaurant.model.Order;
import java.math.BigDecimal;
import java.util.List;

/**
 * Service for calculating order priority scores.
 * Priority calculation is deterministic and explainable.
 */
public class OrderPriorityService {

    /**
     * Calculate priority score for an order.
     * Base score: 0 (Normal order)
     * Additional rules applied on top:
     * - Waiting > 15 minutes: +30
     * - Waiting > 30 minutes: +50
     * - Large order (items >= 5): +10
     * - Urgent/emergency order: +50
     * - High-priority customer/order: +10
     * Anti-starvation: If order waits beyond threshold, priority increases
     * enough that it cannot remain permanently behind newer orders.
     *
     * @param order The order to calculate priority for
     * @return Priority score (0-100+)
     */
    public int calculatePriority(Order order) {
        int score = 0;

        // Base score remains 0 (Normal)
        // Add points based on waiting time
        int waitingMinutes = getWaitingMinutes(order);
        if (waitingMinutes > 30) {
            score += 50;
        } else if (waitingMinutes > 15) {
            score += 30;
        }

        // Add points for large order
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            if (order.getOrderItems().size() >= 5) {
                score += 10;
            }
        }

        // Add points for urgent/emergency order
        if ("URGENT".equals(order.getPriority())) {
            score += 50;
        }

        // Add points for high-priority customer
        if (order.isHighPriorityCustomer()) {
            score += 10;
        }

        // Anti-starvation: ensure older orders don't permanently lose
        // If waiting is very long, boost priority significantly
        if (waitingMinutes > 60) {
            score += 20;
        }

        return score;
    }

    /**
     * Calculate waiting time in minutes for an order.
     *
     * @param order The order to calculate waiting time for
     * @return Waiting time in minutes
     */
    public int calculateWaitingTime(Order order) {
        if (order.getOrderTime() == null) {
            return 0;
        }
        long minutes = java.time.Duration.between(order.getOrderTime(), java.time.LocalDateTime.now()).toMinutes();
        return Math.max(0, (int) minutes);
    }

    /**
     * Get priority label based on score.
     *
     * @param score The priority score
     * @return Priority label
     */
    public String calculatePriorityLabel(int score) {
        if (score >= 50) {
            return "URGENT";
        } else if (score >= 20) {
            return "HIGH";
        } else {
            return "NORMAL";
        }
    }

    /**
     * Check if priority should be escalated for an order.
     * Anti-starvation: escalate if order has waited too long.
     *
     * @param order The order to check
     * @return true if priority should be escalated
     */
    public boolean shouldEscalatePriority(Order order) {
        int waitingMinutes = calculateWaitingTime(order);
        // Escalate if waiting > 45 minutes and current priority is not already URGENT
        return waitingMinutes > 45 && calculatePriority(order) < 50;
    }

    /**
     * Check if order has a high-priority customer.
     * In a real implementation, this would check customer tier/rating.
     *
     * @param order The order to check
     * @return true if high-priority customer
     */
    public boolean isHighPriorityCustomer(Order order) {
        // Default: no high-priority customer unless explicitly marked
        // In real app, could check customer tier, loyalty status, etc.
        return false;
    }

    /**
     * Get the waiting minutes from order creation time.
     *
     * @param order The order
     * @return Waiting minutes
     */
    private int getWaitingMinutes(Order order) {
        if (order.getOrderTime() == null) {
            return 0;
        }
        long minutes = java.time.Duration.between(order.getOrderTime(), java.time.LocalDateTime.now()).toMinutes();
        return Math.max(0, (int) minutes);
    }
}