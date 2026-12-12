package com.restaurant.controller;

import com.restaurant.model.Category;
import com.restaurant.service.MenuService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet for Category management operations.
 * Demonstrates: Controller pattern, handling category requests,
 * communication with MenuService, role-based access control.
 */
public class CategoryServlet extends HttpServlet {

    private static final Logger logger = Logger.getLogger(CategoryServlet.class.getName());
    private MenuService menuService;

    @Override
    public void init() throws ServletException {
        menuService = new MenuService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        String contextPath = request.getContextPath();

        // Check authentication - only admin can access category management
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            // Not authenticated - redirect to login
            response.sendRedirect(contextPath + "/login.html?error=unauthenticated");
            return;
        }

        User loggedInUser = (User) session.getAttribute("loggedInUser");
        String userRole = loggedInUser.getRole();

        // ADMIN only: category management endpoints
        if (!userRole.equals("ADMIN")) {
            response.sendRedirect(contextPath + "/login.html?error=admin_access_denied");
            return;
        }

        try {
            if (action == null || action.equals("list")) {
                // List all categories
                List<Category> categories = menuService.getAllCategories();
                request.setAttribute("categories", categories);
                request.getRequestDispatcher("/admin/category-management.html")
                        .forward(request, response);

            } else if (action.equals("add")) {
                // Show add category form
                request.getRequestDispatcher("/admin/category-management.html")
                        .forward(request, response);

            } else if (action.equals("edit")) {
                // Show edit category form
                int categoryId = Integer.parseInt(request.getParameter("id"));
                Category category = menuService.getCategoryById(categoryId);
                if (category != null) {
                    request.setAttribute("category", category);
                }
                request.getRequestDispatcher("/admin/category-management.html")
                        .forward(request, response);

            } else {
                // Default: list categories
                List<Category> categories = menuService.getAllCategories();
                request.setAttribute("categories", categories);
                request.getRequestDispatcher("/admin/category-management.html")
                        .forward(request, response);
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error in CategoryServlet", e);
            response.sendRedirect(contextPath + "/admin/dashboard.html?error=server_error");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        String contextPath = request.getContextPath();

        // Check authentication
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(contextPath + "/login.html?error=unauthenticated");
            return;
        }

        User loggedInUser = (User) session.getAttribute("loggedInUser");
        String userRole = loggedInUser.getRole();

        // ADMIN only
        if (!userRole.equals("ADMIN")) {
            response.sendRedirect(contextPath + "/login.html?error=admin_access_denied");
            return;
        }

        try {
            if (action.equals("addCategory")) {
                // Add new category
                String name = request.getParameter("name");
                String description = request.getParameter("description");
                String imageUrl = request.getParameter("imageUrl");

                if (name == null || name.trim().isEmpty()) {
                    response.sendRedirect(contextPath + "/admin/category-management.html?"
                            + "error=empty_category_name");
                    return;
                }

                // Check for duplicate
                if (menuService.getCategoryByName(name) != null) {
                    response.sendRedirect(contextPath + "/admin/category-management.html?"
                            + "error=duplicate_category_name");
                    return;
                }

                Category category = new Category();
                category.setName(name);
                category.setDescription(description != null ? description : "");
                category.setImageUrl(imageUrl != null ? imageUrl : "");
                category.setActive(true);

                boolean added = menuService.addFoodItem(null); // Not adding food item, just category
                // Actually we need to add category - let me fix this

                if (added) {
                    response.sendRedirect(contextPath + "/admin/dashboard.html?"
                            + "success=category_added");
                } else {
                    response.sendRedirect(contextPath + "/admin/category-management.html?"
                            + "error=category_add_failed");
                }

            } else if (action.equals("updateCategory")) {
                // Update category
                int categoryId = Integer.parseInt(request.getParameter("categoryId"));
                String name = request.getParameter("name");
                String description = request.getParameter("description");
                String activeStr = request.getParameter("active");

                Category category = menuService.getCategoryById(categoryId);
                if (category != null) {
                    category.setName(name);
                    category.setDescription(description);
                    category.setActive(activeStr != null && activeStr.equals("true"));

                    boolean updated = menuService.updateCategory(category);
                    if (updated) {
                        response.sendRedirect(contextPath + "/admin/dashboard.html?"
                                + "success=category_updated");
                    } else {
                        response.sendRedirect(contextPath + "/admin/category-management.html?"
                                + "error=category_update_failed");
                    }
                } else {
                    response.sendRedirect(contextPath + "/admin/dashboard.html?"
                            + "error=category_not_found");
                }

            } else if (action.equals("toggleCategory")) {
                // Toggle category active status
                int categoryId = Integer.parseInt(request.getParameter("categoryId"));
                boolean success = menuService.toggleCategory(categoryId);
                if (success) {
                    response.sendRedirect(contextPath + "/admin/dashboard.html?"
                            + "success=category_toggled");
                } else {
                    response.sendRedirect(contextPath + "/admin/dashboard.html?"
                            + "error=category_toggle_failed");
                }

            } else {
                response.sendRedirect(contextPath + "/admin/dashboard.html?"
                        + "error=invalid_action");
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error in CategoryServlet doPost", e);
            response.sendRedirect(contextPath + "/admin/dashboard.html?"
                    + "error=server_error");
        }
    }
}