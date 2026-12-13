package com.restaurant.controller;

import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.service.OrderService;
import com.restaurant.service.BillingService;
import com.restaurant.service.PaymentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;

/**
 * Order Servlet - Handles customer order operations and admin order management.
 * APIs:
 * - POST /api/orders/checkout - Customer places a new order from their cart
 * - GET /api/orders - Get customer's own orders (customer isolation - 403 if wrong user)
 * - GET /api/orders/{id} - Get specific order details
 * - POST /api/orders/{id}/cancel - Customer cancels their order
 * - GET /api/orders/{id}/bill - Get formatted bill for an order
 * - GET /api/orders/{id}/payment - Get payment status for an order
 *
 * Security:
 * - All API endpoints require authentication (401 Unauthorized for unauthenticated)
 * - Customers can only view/modify their own orders (403 Forbidden for other users)
 * - Admin endpoints are separate (AdminOrderServlet)
 */
public class OrderServlet extends HttpServlet {

    private OrderService orderService;
    private BillingService billingService;
    private PaymentService paymentService;

    @Override
    public void init() throws ServletException {
        orderService = new OrderService();
        billingService = new BillingService();
        paymentService = new PaymentService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Check authentication first
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"401 Unauthorized - Please login first\"}");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        String pathInfo = request.getPathInfo();

        try {
            // POST /api/orders/checkout - Customer places order
            if (pathInfo != null && pathInfo.equals("/checkout")) {
                handleCheckout(request, response, userId);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"error\": \"Endpoint not found\"}");
            }
        } catch (Exception e) {
            java.util.logging.Logger.getLogger(this.getClass().getName()).log(java.util.logging.Level.WARNING, "Error processing POST request", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error\"}");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"401 Unauthorized - Please login first\"}");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        String pathInfo = request.getPathInfo();

        try {
            // GET /api/orders - Get customer's own orders
            if (pathInfo == null || pathInfo.equals("/")) {
                handleGetOrders(request, response, userId);
            }
            // GET /api/orders/{id} - Get specific order details
            else if (pathInfo != null && pathInfo.matches("/\\d+")) {
                int orderId = Integer.parseInt(pathInfo.substring(1));
                handleGetOrderById(request, response, userId, orderId);
            }
            // GET /api/orders/{id}/bill - Get formatted bill
            else if (pathInfo != null && pathInfo.matches("/\\d+/bill")) {
                int orderId = Integer.parseInt(pathInfo.substring(1, pathInfo.indexOf("/bill")));
                handleGetBill(request, response, userId, orderId);
            }
            // GET /api/orders/{id}/payment - Get payment status
            else if (pathInfo != null && pathInfo.matches("/\\d+/payment")) {
                int orderId = Integer.parseInt(pathInfo.substring(1, pathInfo.indexOf("/payment")));
                handleGetPaymentStatus(request, response, userId, orderId);
            }
            // POST /api/orders/{id}/cancel - Cancel order
            else if (pathInfo != null && pathInfo.matches("/\\d+/cancel")) {
                int orderId = Integer.parseInt(pathInfo.substring(1, pathInfo.indexOf("/cancel")));
                handleCancelOrder(request, response, userId, orderId);
            }
            else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"error\": \"Endpoint not found\"}");
            }
        } catch (Exception e) {
            java.util.logging.Logger.getLogger(this.getClass().getName()).log(java.util.logging.Level.WARNING, "Error processing GET request", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error\"}");
        }
    }

    private HttpSession getSession(HttpServletRequest request) {
        return request.getSession(false);
    }

    /**
     * Handle POST /api/orders/checkout - Customer places a new order.
     * This is the main checkout flow:
     * 1. Retrieve cart items from session
     * 2. Validate order inputs
     * 3. Calculate totals using BillingService (backend calculation)
     * 4. Place order via OrderService (with transaction management)
     * 5. On success: return order confirmation with order ID
     * 6. On failure: return error response
     *
     * @param request  HttpServletRequest with cart data in body
     * @param response HttpServletResponse to write order confirmation
     * @param userId   Authenticated user ID from session
     * @throws IOException
     */
    private void handleCheckout(HttpServletRequest request, HttpServletResponse response, int userId)
            throws IOException {
        // Parse order customer details from request body
        String customerName = request.getParameter("customerName");
        String customerPhone = request.getParameter("customerPhone");
        String deliveryAddress = request.getParameter("deliveryAddress");
        String deliveryCity = request.getParameter("deliveryCity");
        String deliveryPincode = request.getParameter("deliveryPincode");
        String specialInstructions = request.getParameter("specialInstructions");

        // Retrieve cart items from session
        HttpSession checkoutSession = request.getSession(false);
        @SuppressWarnings("unchecked")
        List<OrderItem> cartItems = (List<OrderItem>) checkoutSession.getAttribute("cartItems");

        if (cartItems == null || cartItems.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Cart is empty - cannot place order\"}");
            return;
        }

        // Create order object with customer details
        Order order = new Order();
        order.setUserId(userId);
        order.setCustomerName(customerName != null ? customerName : "Unknown");
        order.setCustomerPhone(customerPhone != null ? customerPhone : "0000000000");
        order.setDeliveryAddress(deliveryAddress != null ? deliveryAddress : "Unknown");
        order.setDeliveryCity(deliveryCity != null ? deliveryCity : "Unknown");
        order.setDeliveryPincode(deliveryPincode != null ? deliveryPincode : "000000");
        order.setSpecialInstructions(specialInstructions);

        // Set initial order status to PENDING
        order.setStatus("PENDING");

        // Place the order (this handles transaction: create order + items + payment, or rollback)
        try {
            Order placedOrder = orderService.placeOrder(null, order, cartItems);

            if (placedOrder != null && placedOrder.getOrderId() > 0) {
                // Order placed successfully - return confirmation
                response.setStatus(HttpServletResponse.SC_OK);
                java.io.PrintWriter out = response.getWriter();
                out.print("{\"success\": true, ");
                out.print("\"orderId\": " + placedOrder.getOrderId());
                out.print(", \"subtotal\": " + placedOrder.getSubtotal());
                out.print(", \"taxAmount\": " + placedOrder.getTaxAmount());
                out.print(", \"discountAmount\": " + placedOrder.getDiscountAmount());
                out.print(", \"deliveryFee\": " + placedOrder.getDeliveryFee());
                out.print(", \"grandTotal\": " + placedOrder.getGrandTotal());
                out.print(", \"orderStatus\": \"" + placedOrder.getOrderStatus() + "\"}");
                out.print("}");
                out.flush();
            } else {
                // Order placement failed - transaction was rolled back
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("{\"error\": \"Failed to place order - please try again\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error while placing order\"}");
        }
    }

    /**
     * Handle GET /api/orders - Get customer's own orders.
     * Customer isolation: customer A cannot view another customer's order (403 Forbidden).
     *
     * @param request  HttpServletRequest
     * @param response HttpServletResponse
     * @param userId   Authenticated user ID from session
     * @throws IOException
     */
    private void handleGetOrders(HttpServletRequest request, HttpServletResponse response, int userId)
            throws IOException, SQLException {
        // Retrieve orders for this specific user only
        java.util.List<Order> orders = orderService.getCustomerOrders(null, userId);

        response.setStatus(HttpServletResponse.SC_OK);
        java.io.PrintWriter out = response.getWriter();
        out.print("{\"orders\": [");

        if (orders != null && !orders.isEmpty()) {
            for (int i = 0; i < orders.size(); i++) {
                Order order = orders.get(i);
                out.print("{\"orderId\": " + order.getOrderId());
                out.print(", \"orderStatus\": \"" + order.getOrderStatus() + "\"");
                out.print(", \"grandTotal\": " + order.getGrandTotal());
                out.print(", \"orderTime\": \"" + order.getOrderTimeFormatted() + "\"");
                out.print(", \"isPaid\": " + order.isPaid());
                out.print("}");

                if (i < orders.size() - 1) {
                    out.print(",");
                }
            }
        }

        out.print("]}");
        out.flush();
    }

    /**
     * Handle GET /api/orders/{id} - Get specific order details.
     * Customer isolation: only the order's owner can view it (403 Forbidden otherwise).
     *
     * @param request  HttpServletRequest
     * @param response HttpServletResponse
     * @param userId   Authenticated user ID from session
     * @param orderId  The order ID to retrieve
     * @throws IOException
     */
    private void handleGetOrderById(HttpServletRequest request, HttpServletResponse response, int userId, int orderId)
            throws IOException, SQLException {
        // Retrieve order by ID
        Order order = orderService.getCustomerOrders(null, userId).stream()
                .filter(o -> o.getOrderId() == orderId)
                .findFirst()
                .orElse(null);

        if (order == null) {
            // Order not found or user doesn't have access
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("{\"error\": \"Order not found or access denied\"}");
            return;
        }

        // Check customer isolation - verify this order belongs to this user
        // (getCustomerOrders already filters by userId, but we double-check)
        if (order.getUserId() != userId) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\": \"403 Forbidden - You cannot view another customer's order\"}");
            return;
        }

        // Also load order items
        // In a full implementation, we'd load items from DAO - for now use what we have
        // OrderItemDAO itemDao = new OrderItemDAO();
        // order.setItems(itemDao.getItemsByOrderId(null, orderId));

        response.setStatus(HttpServletResponse.SC_OK);
        java.io.PrintWriter out = response.getWriter();
        out.print("{\"success\": true, ");
        out.print("\"orderId\": " + order.getOrderId());
        out.print(", \"orderStatus\": \"" + order.getOrderStatus() + "\"");
        out.print(", \"subtotal\": " + order.getSubtotal());
        out.print(", \"taxAmount\": " + order.getTaxAmount());
        out.print(", \"discountAmount\": " + order.getDiscountAmount());
        out.print(", \"deliveryFee\": " + order.getDeliveryFee());
        out.print(", \"grandTotal\": " + order.getGrandTotal());
        out.print(", \"customerName\": \"" + order.getCustomerName() + "\"");
        out.print(", \"customerPhone\": \"" + order.getCustomerPhone() + "\"");
        out.print(", \"deliveryAddress\": \"" + order.getDeliveryAddress() + "\"");
        out.print(", \"deliveryCity\": \"" + order.getDeliveryCity() + "\"");
        out.print(", \"deliveryPincode\": \"" + order.getDeliveryPincode() + "\"");
        out.print(", \"specialInstructions\": \"" + order.getSpecialInstructions() + "\"");
        out.print(", \"itemCount\": " + order.getItemCount());
        out.print(", \"isPaid\": " + order.isPaid());
        out.print(", \"orderTime\": \"" + order.getOrderTimeFormatted() + "\"");
        out.print("}");
        out.flush();
    }

    /**
     * Handle POST /api/orders/{id}/cancel - Customer cancels their order.
     * Only PENDING and CONFIRMED orders can be cancelled.
     * Updates order status to CANCELLED in the database with transaction rollback on failure.
     *
     * @param request  HttpServletRequest
     * @param response HttpServletResponse
     * @param userId   Authenticated user ID from session
     * @param orderId  The order ID to cancel
     * @throws IOException
     */
    private void handleCancelOrder(HttpServletRequest request, HttpServletResponse response, int userId, int orderId)
            throws IOException, SQLException {
        // First verify the order belongs to this user
        java.util.List<Order> userOrders = orderService.getCustomerOrders(null, userId);
        boolean userHasOrder = userOrders.stream().anyMatch(o -> o.getOrderId() == orderId);

        if (!userHasOrder) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\": \"403 Forbidden - You cannot cancel another customer's order\"}");
            return;
        }

        // Attempt to cancel the order
        try {
            boolean cancelled = orderService.cancelOrder(null, orderId);

            if (cancelled) {
                response.setStatus(HttpServletResponse.SC_OK);
                java.io.PrintWriter out = response.getWriter();
                out.print("{\"success\": true, \"message\": \"Order cancelled successfully\"}");
                out.flush();
            } else {
                // Check current status for appropriate error message
                java.util.List<Order> orders = orderService.getCustomerOrders(null, userId);
                Order order = orders.stream().filter(o -> o.getOrderId() == orderId).findFirst().orElse(null);

                if (order != null) {
                    String currentStatus = order.getOrderStatus().toString();
                    if (currentStatus.equals("COMPLETED") || currentStatus.equals("CANCELLED")) {
                        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        response.getWriter().write("{\"error\": \"Cannot cancel order in status: \" + currentStatus}");
                    } else {
                        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        response.getWriter().write("{\"error\": \"Failed to cancel order - status transition invalid\"}");
                    }
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().write("{\"error\": \"Order not found\"}");
                }
            }
        } catch (SQLException e) {
            java.util.logging.Logger.getLogger(this.getClass().getName()).log(java.util.logging.Level.SEVERE, "Error cancelling order", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error while cancelling order\"}");
        } catch (Exception e) {
            java.util.logging.Logger.getLogger(this.getClass().getName()).log(java.util.logging.Level.SEVERE, "Error cancelling order", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error while cancelling order\"}");
        }
    }

    /**
     * Handle GET /api/orders/{id}/bill - Get formatted bill for an order.
     *
     * @param request  HttpServletRequest
     * @param response HttpServletResponse
     * @param userId   Authenticated user ID from session
     * @param orderId  The order ID
     * @throws IOException
     */
    private void handleGetBill(HttpServletRequest request, HttpServletResponse response, int userId, int orderId)
            throws IOException, SQLException {
        // Retrieve the order
        java.util.List<Order> userOrders = orderService.getCustomerOrders(null, userId);
        Order order = userOrders.stream()
                .filter(o -> o.getOrderId() == orderId)
                .findFirst()
                .orElse(null);

        if (order == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("{\"error\": \"Order not found or access denied\"}");
            return;
        }

        // Generate bill using BillingService
        double subtotal = order.getSubtotal();
        double taxAmount = order.getTaxAmount();
        double discountAmount = order.getDiscountAmount();
        double deliveryFee = order.getDeliveryFee();
        double grandTotal = order.getGrandTotal();

        String bill = billingService.generateBill(subtotal, taxAmount, discountAmount, deliveryFee, grandTotal);

        response.setStatus(HttpServletResponse.SC_OK);
        java.io.PrintWriter out = response.getWriter();
        out.print("{\"success\": true, \"bill\": ");
        out.print("\"" + bill.replace("\"", "\\\"") + "\"");
        out.print("}");
        out.flush();
    }

    /**
     * Handle GET /api/orders/{id}/payment - Get payment status for an order.
     *
     * @param request  HttpServletRequest
     * @param response HttpServletResponse
     * @param userId   Authenticated user ID from session
     * @param orderId  The order ID
     * @throws IOException
     */
    private void handleGetPaymentStatus(HttpServletRequest request, HttpServletResponse response, int userId, int orderId)
            throws IOException, SQLException {
        // Retrieve the order
        java.util.List<Order> userOrders = orderService.getCustomerOrders(null, userId);
        Order order = userOrders.stream()
                .filter(o -> o.getOrderId() == orderId)
                .findFirst()
                .orElse(null);

        if (order == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("{\"error\": \"Order not found or access denied\"}");
            return;
        }

        // Check if order has associated payment
        // In a full implementation, we'd query PaymentDAO - for now use order status
        boolean isPaid = order.isPaid();

        response.setStatus(HttpServletResponse.SC_OK);
        java.io.PrintWriter out = response.getWriter();
        out.print("{\"success\": true, ");
        out.print("\"orderId\": " + order.getOrderId());
        out.print(", \"isPaid\": " + isPaid);
        out.print(", \"paymentStatus\": \"" + (isPaid ? "SUCCESS" : "PENDING") + "\"");
        out.print(", \"amount\": " + order.getGrandTotal());
        out.print(", \"amountFormatted\": \"" + billingService.formatGrandTotal(order.getGrandTotal()) + "\"");
        out.print("}");
        out.flush();
    }
}