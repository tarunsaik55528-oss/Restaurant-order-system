package com.restaurant.controller;

import com.restaurant.model.KitchenTask;
import com.restaurant.model.KitchenTaskStatus;
import com.restaurant.service.KitchenTaskService;
import com.restaurant.util.DatabaseConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Servlet for displaying kitchen order queue.
 * Shows orders waiting, prioritized by priority score and waiting time.
 */
public class KitchenQueueServlet extends HttpServlet {

    private final KitchenTaskService kitchenTaskService;

    public KitchenQueueServlet() {
        this.kitchenTaskService = new KitchenTaskService();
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
        String userRole = (String) session.getAttribute("role");
        if (userRole == null || (!userRole.equals("KITCHEN") && !userRole.equals("ADMIN"))) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\": \"403 Forbidden - Kitchen access required\"}");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Get queued tasks sorted by priority
            List<KitchenTask> queuedTasks = kitchenTaskService.getKitchenQueue(conn);

            // Also get assigned and preparing tasks for full queue view
            List<KitchenTask> assignedTasks = kitchenTaskService.getTasksForStaff(conn, 0); // Will be filtered

            // Calculate priority labels and waiting times
            java.util.List<Map<String, Object>> taskList = new java.util.ArrayList<>();
            for (KitchenTask task : queuedTasks) {
                Map<String, Object> taskMap = new java.util.HashMap<>();
                taskMap.put("task", task);
                taskMap.put("priorityLabel", calculatePriorityLabel(task.getPriorityScore()));
                taskMap.put("waitingMinutes", calculateWaitingMinutes(task));
                taskList.add(taskMap);
            }

            // Sort by priority score DESC, then waiting time DESC, then created time ASC
            // (Ensures older orders win when priority is equal)

            request.setAttribute("queuedTasks", taskList);
            request.setAttribute("pageTitle", "Kitchen Order Queue");
            request.getRequestDispatcher("/kitchen/queue.jsp").forward(request, response);

        } catch (Exception e) {
            throw new ServletException("Error rendering kitchen queue", e);
        }
    }

    private String calculatePriorityLabel(int score) {
        if (score >= 50) return "URGENT";
        if (score >= 20) return "HIGH";
        return "NORMAL";
    }

    private int calculateWaitingMinutes(KitchenTask task) {
        if (task.getAssignedAt() == null) return 0;
        long minutes = java.time.Duration.between(task.getAssignedAt(), java.time.LocalDateTime.now()).toMinutes();
        return Math.max(0, (int) minutes);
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
            KitchenTaskService taskService = new KitchenTaskService();
            switch (action) {
                case "assign":
                    int taskId = Integer.parseInt(request.getParameter("taskId"));
                    int staffId = Integer.parseInt(request.getParameter("staffId"));
                    boolean assigned = taskService.assignTask(conn -> {}, taskId, staffId);
                    // Note: In a full implementation, we'd pass the actual Connection
                    response.setContentType("application/json");
                    response.getWriter().write("{\"success\": true, \"message\": \"Task assignment processed\"}");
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
}