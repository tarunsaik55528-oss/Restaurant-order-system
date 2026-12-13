package com.restaurant.controller;

import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;
import com.restaurant.service.OrderService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Admin Order Servlet - Handles admin order management operations.
 * APIs:
 * - GET /api/admin/orders - Get all orders in the system (admin only)
 * - GET /api/admin/orders/{id} - Get specific order details (admin only)
 * - PUT /api/admin/orders/{id}/status - Update order status with backend validation (admin only)
 *
 * Security:
 * - All endpoints require admin authentication (401 for unauthenticated, 403 for non-admin)
 * - Regular customers cannot access admin endpoints
 */
public class AdminOrderServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AdminOrderServlet.class.getName());
    private OrderService orderService;

    @Override
    public void init() throws ServletException {
        orderService = new OrderService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Check authentication and admin role
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"401 Unauthorized - Please login first\"}");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        String role = (String) session.getAttribute("userRole");

        // Check if user is admin
        if (role == null || !role.equalsIgnoreCase("ADMIN")) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\": \"403 Forbidden - Admin access required\"}");
            return;
        }

        String pathInfo = request.getPathInfo();

        try {
            // GET /api/admin/orders - Get all orders
            if (pathInfo == null || pathInfo.equals("/")) {
                handleGetAllOrders(request, response);
            }
            // GET /api/admin/orders/{id} - Get specific order
            else if (pathInfo != null && pathInfo.matches("/\\d+")) {
                int orderId = Integer.parseInt(pathInfo.substring(1));
                handleGetOrderById(request, response, orderId);
            }
            else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"error\": \"Endpoint not found\"}");
            }
        } catch (Exception e) {
            LOG.warning("Error processing admin GET request: " + e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Check authentication and admin role
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"401 Unauthorized - Please login first\"}");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        String role = (String) session.getAttribute("userRole");

        if (role == null || !role.equalsIgnoreCase("ADMIN")) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\": \"403 Forbidden - Admin access required\"}");
            return;
        }

        String pathInfo = request.getPathInfo();

        try {
            // PUT /api/admin/orders/{id}/status - Update order status
            if (pathInfo != null && pathInfo.matches("/\\d+/status")) {
                int orderId = Integer.parseInt(pathInfo.substring(1, pathInfo.indexOf("/status")));
                handleUpdateOrderStatus(request, response, userId, orderId);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"error\": \"Endpoint not found\"}");
            }
        } catch (Exception e) {
            LOG.warning("Error processing admin PUT request: " + e.getMessage());
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error\"}");
        }
    }

    /**
     * Handle GET /api/admin/orders - Get all orders in the system.
     * Admin can view all orders regardless of user.
     *
     * @param request  HttpServletRequest
     * @param response HttpServletResponse
     * @throws IOException
     */
    private void handleGetAllOrders(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException {
        java.util.List<Order> orders = orderService.getAllOrders(null);

        response.setStatus(HttpServletResponse.SC_OK);
        java.io.PrintWriter out = response.getWriter();
        out.print("{\"orders\": [");

        if (orders != null && !orders.isEmpty()) {
            for (int i = 0; i < orders.size(); i++) {
                Order order = orders.get(i);
                out.print("{\"orderId\": " + order.getOrderId());
                out.print(", \"userId\": " + order.getUserId());
                out.print(", \"customerName\": \"" + order.getCustomerName() + "\"");
                out.print(", \"customerPhone\": \"" + order.getCustomerPhone() + "\"");
                out.print(", \"orderStatus\": \"" + order.getOrderStatus() + "\"");
                out.print(", \"grandTotal\": " + order.getGrandTotal());
                out.print(", \"itemCount\": " + order.getItemCount());
                out.print(", \"isPaid\": " + order.isPaid());
                out.print(", \"orderTime\": \"" + order.getOrderTimeFormatted() + "\"");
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
     * Handle GET /api/admin/orders/{id} - Get specific order details (admin view).
     *
     * @param request  HttpServletRequest
     * @param response HttpServletResponse
     * @param orderId  The order ID to retrieve
     * @throws IOException
     */
    private void handleGetOrderById(HttpServletRequest request, HttpServletResponse response, int orderId)
            throws IOException, SQLException {
        Order order = orderService.getAllOrders(null).stream()
                .filter(o -> o.getOrderId() == orderId)
                .findFirst()
                .orElse(null);

        if (order == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("{\"error\": \"Order not found\"}");
            return;
        }

        response.setStatus(HttpServletResponse.SC_OK);
        java.io.PrintWriter out = response.getWriter();
        out.print("{\"success\": true, ");
        out.print("\"orderId\": " + order.getOrderId());
        out.print(", \"userId\": " + order.getUserId());
        out.print(", \"customerName\": \"" + order.getCustomerName() + "\"");
        out.print(", \"customerPhone\": \"" + order.getCustomerPhone() + "\"");
        out.print(", \"orderStatus\": \"" + order.getOrderStatus() + "\"");
        out.print(", \"subtotal\": " + order.getSubtotal());
        out.print(", \"taxAmount\": " + order.getTaxAmount());
        out.print(", \"discountAmount\": " + order.getDiscountAmount());
        out.print(", \"deliveryFee\": " + order.getDeliveryFee());
        out.print(", \"grandTotal\": " + order.getGrandTotal());
        out.print(", \"itemCount\": " + order.getItemCount());
        out.print(", \"specialInstructions\": \"" + order.getSpecialInstructions() + "\"");
        out.print(", \"orderTime\": \"" + order.getOrderTimeFormatted() + "\"");
        out.print(", \"isPaid\": " + order.isPaid());
        out.print("}");
        out.flush();
    }

    /**
     * Handle PUT /api/admin/orders/{id}/status - Update order status with backend validation.
     * Only allows valid status transitions as defined in OrderStatus enum.
     * This is the admin's single point of truth for order status changes.
     *
     * @param request  HttpServletRequest with "status" parameter in body
     * @param response HttpServletResponse
     * @param userId   Authenticated admin user ID
     * @param orderId  The order ID to update
     * @throws IOException
     */
    private void handleUpdateOrderStatus(HttpServletRequest request, HttpServletResponse response, int userId, int orderId)
            throws IOException {
        // Get the new status from request parameters
        String newStatusName = request.getParameter("status");

        if (newStatusName == null || newStatusName.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Status parameter is required\"}");
            return;
        }

        // Parse the status name to OrderStatus enum
        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(newStatusName.toUpperCase().replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Invalid status: " + newStatusName + "\"}");
            return;
        }

        // Attempt to update the order status with backend validation
        try {
            boolean success = orderService.updateOrderStatus(orderId, newStatus);

            if (success) {
                response.setStatus(HttpServletResponse.SC_OK);
                java.io.PrintWriter out = response.getWriter();
                out.print("{\"success\": true, \"message\": \"Order status updated to " + newStatusName + "\"}");
                out.flush();
            } else {
                // Check current order status for meaningful error
                java.util.List<Order> orders = orderService.getAllOrders(null);
                Order order = orders.stream().filter(o -> o.getOrderId() == orderId).findFirst().orElse(null);

                if (order != null) {
                    String currentStatus = order.getOrderStatus().toString();
                    if (currentStatus.equals("COMPLETED") || currentStatus.equals("CANCELLED")) {
                        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        response.getWriter().write("{\"error\": \"Cannot update status - order is in terminal state: " + currentStatus + "\"}");
                    } else {
                        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        response.getWriter().write("{\"error\": \"Invalid status transition from: " + currentStatus + "\"}");
                    }
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().write("{\"error\": \"Order not found\"}");
                }
            }
        } catch (Exception e) {
            LOG.warning("Error updating order status: " + e.getMessage());
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error while updating order status\"}");
        }
    }
}