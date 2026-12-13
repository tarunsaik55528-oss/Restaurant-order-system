package com.restaurant.controller;

import com.restaurant.model.KitchenTask;
import com.restaurant.model.KitchenTaskStatus;
import com.restaurant.model.KitchenStaff;
import com.restaurant.service.KitchenTaskService;
import com.restaurant.service.KitchenAssignmentService;
import com.restaurant.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Servlet for displaying kitchen dashboard.
 * Shows kitchen queue, assigned tasks, priority queue, and staff workload.
 */
public class KitchenDashboardServlet extends HttpServlet {

    private final KitchenTaskService kitchenTaskService;
    private final KitchenAssignmentService assignmentService;

    public KitchenDashboardServlet() {
        this.kitchenTaskService = new KitchenTaskService();
        this.assignmentService = new KitchenAssignmentService();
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
        // Check if user has kitchen or admin role
        String userRole = (String) session.getAttribute("role");
        if (userRole == null || (!userRole.equals("KITCHEN") && !userRole.equals("ADMIN"))) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\": \"403 Forbidden - Kitchen access required\"}");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Get kitchen dashboard data
            Map<String, Object> dashboardData = kitchenTaskService.getKitchenDashboardData(conn);

            // Get queued tasks
            List<KitchenTask> queuedTasks = kitchenTaskService.getKitchenQueue(conn);

            // Get tasks for staff
            List<KitchenStaff> availableStaff = assignmentService.getAvailableStaff(conn);

            // Set request attributes for JSP
            request.setAttribute("dashboardData", dashboardData);
            request.setAttribute("queuedTasks", queuedTasks);
            request.setAttribute("availableStaff", availableStaff);
            request.setAttribute("pageTitle", "Kitchen Dashboard");

            request.getRequestDispatcher("/kitchen/dashboard.jsp").forward(request, response);

        } catch (Exception e) {
            throw new ServletException("Error rendering kitchen dashboard", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if (action == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Missing action parameter\"}");
            return;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"401 Unauthorized - Please login first\"}");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        String userRole = (String) session.getAttribute("role");
        if (userRole == null || (!userRole.equals("KITCHEN") && !userRole.equals("ADMIN"))) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\": \"403 Forbidden - Kitchen access required\"}");
            return;
        }

        try {
            switch (action) {
                case "assign":
                    handleAssignTask(request, response);
                    break;
                case "start":
                    handleStartTask(request, response);
                    break;
                case "complete":
                    handleCompleteTask(request, response);
                    break;
                case "cancel":
                    handleCancelTask(request, response);
                    break;
                default:
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    response.getWriter().write("{\"error\": \"Unknown action: \" + action}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error\"}");
        }
    }

    private void handleAssignTask(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int taskId = Integer.parseInt(request.getParameter("taskId"));

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Create a dummy task for assignment (in real app, task would already exist)
            // For now, just get available staff and return info
            KitchenAssignmentService assignmentService = new KitchenAssignmentService();
            List<KitchenStaff> availableStaff = assignmentService.getAvailableStaff(conn);

            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("availableStaff", availableStaff);
            result.put("taskId", taskId);

            response.setContentType("application/json");
            response.getWriter().write(toJson(result));
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error\"}");
        }
    }

    private void handleStartTask(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int taskId = Integer.parseInt(request.getParameter("taskId"));

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean success = kitchenTaskService.startTask(conn, taskId);

            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("success", success);
            result.put("message", success ? "Task started successfully" : "Could not start task");

            response.setContentType("application/json");
            response.getWriter().write(toJson(result));
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error\"}");
        }
    }

    private void handleCompleteTask(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int taskId = Integer.parseInt(request.getParameter("taskId"));

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean success = kitchenTaskService.completeTask(conn, taskId, 30); // 30 actual minutes

            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("success", success);
            result.put("message", success ? "Task completed successfully" : "Could not complete task");

            response.setContentType("application/json");
            response.getWriter().write(toJson(result));
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error\"}");
        }
    }

    private void handleCancelTask(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int taskId = Integer.parseInt(request.getParameter("taskId"));

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean success = kitchenTaskService.cancelTask(conn, taskId);

            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("success", success);
            result.put("message", success ? "Task cancelled successfully" : "Could not cancel task");

            response.setContentType("application/json");
            response.getWriter().write(toJson(result));
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal server error\"}");
        }
    }

    private String toJson(Object obj) {
        // Simple JSON conversion - in production, use Jackson/Gson
        String json = obj.toString();
        return json.replace("=", ":").replace("{", "{\"").replace("}", "}\"");
    }
}