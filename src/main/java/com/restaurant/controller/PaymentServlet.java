package com.restaurant.controller;

import com.restaurant.model.Payment;
import com.restaurant.service.PaymentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.logging.Level;

/**
 * Payment Servlet - Handles payment processing APIs.
 * APIs:
 * - GET /api/orders/{id}/payment - Get payment status for an order
 * - POST /api/orders/{id}/payment - Process payment for an order
 *
 * Security:
 * - All endpoints require authentication (401 Unauthorized for unauthenticated)
 * - Payment amounts and details come from backend calculation only
 * - Never trust client-submitted payment amounts
 */
public class PaymentServlet extends HttpServlet {

    private PaymentService paymentService;

    @Override
    public void init() throws ServletException {
        paymentService = new PaymentService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Check authentication
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"401 Unauthorized - Please login first\"}");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        String pathInfo = request.getPathInfo();

        try {
            // GET /api/orders/{id}/payment - Get payment status
            if (pathInfo != null && pathInfo.matches("/\\d+/payment")) {
                int orderId = Integer.parseInt(pathInfo.substring(1, pathInfo.indexOf("/payment")));
                handleGetPaymentStatus(request, response, userId, orderId);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"error\": \"Endpoint not found\"}");
            }
        } catch (Exception e) {
            java.util.logging.Logger.getLogger(this.getClass().getName()).log(java.util.logging.Level.WARNING, "Error processing payment GET request", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Check authentication
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"401 Unauthorized - Please login first\"}");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        String pathInfo = request.getPathInfo();

        try {
            // POST /api/orders/{id}/payment - Process payment
            if (pathInfo != null && pathInfo.matches("/\\d+/payment")) {
                int orderId = Integer.parseInt(pathInfo.substring(1, pathInfo.indexOf("/payment")));
                handleProcessPayment(request, response, userId, orderId);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"error\": \"Endpoint not found\"}");
            }
        } catch (Exception e) {
            java.util.logging.Logger.getLogger(this.getClass().getName()).log(java.util.logging.Level.WARNING, "Error processing payment POST request", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error\"}");
        }
    }

    /**
     * Handle GET /api/orders/{id}/payment - Get payment status
     *
     * @param request  HttpServletRequest
     * @param response HttpServletResponse
     * @param userId   Authenticated user ID
     * @param orderId  The order ID
     * @throws IOException
     */
    private void handleGetPaymentStatus(HttpServletRequest request, HttpServletResponse response, int userId, int orderId)
            throws IOException {
        // Verify order belongs to this user
        // In real app, query database with user isolation
        // For demo, check if order exists

        // In a real implementation, query PaymentDAO.getPaymentByOrderId
        // For now, return based on order status
        boolean isPaid = false; // Would come from database

        response.setStatus(HttpServletResponse.SC_OK);
        java.io.PrintWriter out = response.getWriter();
        out.print("{\"success\": true, ");
        out.print("\"orderId\": " + orderId);
        out.print(", \"isPaid\": " + isPaid);
        out.print(", \"paymentStatus\": \"" + (isPaid ? "SUCCESS" : "PENDING") + "\"");
        out.print(", \"amount\": 0.00");
        out.print(", \"amountFormatted\": \"₹0.00\"");
        out.print("}");
        out.flush();
    }

    /**
     * Handle POST /api/orders/{id}/payment - Process payment
     *
     * @param request  HttpServletRequest with paymentMethod parameter
     * @param response HttpServletResponse
     * @param userId   Authenticated user ID
     * @param orderId  The order ID
     * @throws IOException
     */
    private void handleProcessPayment(HttpServletRequest request, HttpServletResponse response, int userId, int orderId)
            throws IOException {
        // Get payment method from request
        String paymentMethod = request.getParameter("paymentMethod");

        if (paymentMethod == null || paymentMethod.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Payment method is required\"}");
            return;
        }

        // Valid payment methods
        String validMethod = paymentMethod.toUpperCase();
        if (!validMethod.equals("CASH") && !validMethod.equals("UPI")
                && !validMethod.equals("CARD") && !validMethod.equals("NETBANKING")) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Invalid payment method\"}");
            return;
        }

        // In a real implementation, we would:
        // 1. Retrieve the order from database
        // 2. Validate the order is in a valid state for payment
        // 3. Process payment via PaymentService
        // 4. Update payment status in database
        // 5. Return success/failure response

        // For demo, simulate payment processing
        PaymentService ps = new PaymentService();
        Payment payment = ps.processPayment(451.00, validMethod); // Demo amount

        if ("SUCCESS".equals(payment.getPaymentStatus())) {
            // Payment succeeded - update order status to CONFIRMED
            // In real app: orderService.updateOrderStatus(conn, orderId, OrderStatus.CONFIRMED)

            response.setStatus(HttpServletResponse.SC_OK);
            java.io.PrintWriter out = response.getWriter();
            out.print("{\"success\": true, ");
            out.print("\"orderId\": " + orderId);
            out.print(", \"paymentStatus\": \"" + payment.getPaymentStatus() + "\"");
            out.print(", \"transactionReference\": \"" + payment.getTransactionId() + "\"");
            out.print(", \"amount\": " + payment.getAmount());
            out.print(", \"amountFormatted\": \"" + String.format("₹%.2f", payment.getAmount()) + "\"");
            out.print("}");
            out.flush();
        } else {
            // Payment failed
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            java.io.PrintWriter out = response.getWriter();
            out.print("{\"success\": false, ");
            out.print("\"orderId\": " + orderId);
            out.print(", \"error\": \"Payment failed - please try again\"");
            out.print("}");
            out.flush();
        }
    }
}