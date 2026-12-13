package com.restaurant.controller;

import com.restaurant.model.FoodItem;
import com.restaurant.model.Cart;
import com.restaurant.service.MenuService;
import com.restaurant.service.CartService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet for Menu management operations.
 * Demonstrates: Controller pattern, handling menu requests,
 * communication with MenuService, role-based access control.
 * Public menu can be accessed by unauthenticated users (read-only).
 * Cart mutations require authentication.
 */
public class MenuServlet extends HttpServlet {

    private static final Logger logger = Logger.getLogger(MenuServlet.class.getName());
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
        String keyword = request.getParameter("search");
        Integer categoryId = null;

        if (request.getParameter("categoryId") != null) {
            try {
                categoryId = Integer.parseInt(request.getParameter("categoryId"));
            } catch (NumberFormatException e) {
                // Ignore invalid category ID
            }
        }

        // Public menu can be viewed without login (read-only)
        // But cart-related operations require authentication

        try {
            if (action == null || action.equals("list")) {
                // Display full menu
                List<FoodItem> menu = menuService.getMenu();
                request.setAttribute("menu", menu);
                request.setAttribute("activeSection", "menu");
                request.getRequestDispatcher("/menu.html")
                        .forward(request, response);

            } else if (action.equals("search")) {
                // Search menu
                if (keyword == null || keyword.trim().isEmpty()) {
                    response.sendRedirect(contextPath + "/menu.html?"
                            + "error=enter_search_term");
                    return;
                }
                List<FoodItem> results = menuService.searchFoodItems(keyword);
                request.setAttribute("menu", results);
                request.setAttribute("searchKeyword", keyword);
                request.setAttribute("activeSection", "menu");
                request.getRequestDispatcher("/menu.html")
                        .forward(request, response);

            } else if (action.equals("category")) {
                // Filter by category
                if (categoryId != null) {
                    List<FoodItem> categoryItems = menuService.getFoodItemsByCategory(categoryId);
                    request.setAttribute("menu", categoryItems);
                    request.setAttribute("categoryId", categoryId);
                    request.setAttribute("activeSection", "menu");
                }
                request.getRequestDispatcher("/menu.html")
                        .forward(request, response);

            } else {
                // Default: list menu
                List<FoodItem> menu = menuService.getMenu();
                request.setAttribute("menu", menu);
                request.setAttribute("activeSection", "menu");
                request.getRequestDispatcher("/menu.html")
                        .forward(request, response);
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error in MenuServlet doGet", e);
            response.sendRedirect(contextPath + "/menu.html?error=server_error");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        String contextPath = request.getContextPath();
        String itemIdParam = request.getParameter("foodItemId");
        String quantityParam = request.getParameter("quantity");

        // Check authentication for cart mutations
        HttpSession session = request.getSession(false);
        boolean isAuthenticated = session != null
                && session.getAttribute("loggedInUser") != null;

        // For API/cart operations, require authentication
        if ("addToCart".equals(action) || "updateCart".equals(action) || "removeFromCart".equals(action)) {
            if (!isAuthenticated) {
                // Return 401 Unauthorized for API, redirect for HTML
                if (request.getHeader("X-Requested-With") != null
                        && "XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
                    // AJAX request
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    try {
                        response.getWriter().write("{\"success\": false, \"message\": \"Unauthenticated\"}");
                    } catch (IOException ioe) {
                        // ignore
                    }
                    return;
                } else {
                    // Regular form submission - redirect to login
                    response.sendRedirect(contextPath + "/login.html?error=unauthenticated");
                    return;
                }
            }
        }

        try {
            if ("addToCart".equals(action)) {
                // Add item to cart
                if (itemIdParam == null) {
                    response.sendRedirect(contextPath + "/menu.html?"
                            + "error=invalid_item");
                    return;
                }
                int foodItemId = Integer.parseInt(itemIdParam);
                FoodItem foodItem = menuService.getFoodItemById(foodItemId);
                if (foodItem == null) {
                    response.sendRedirect(contextPath + "/menu.html?"
                            + "error=item_not_found");
                    return;
                }
                if (!foodItem.isOrderable()) {
                    response.sendRedirect(contextPath + "/menu.html?"
                            + "error=item_unavailable");
                    return;
                }

                CartService cartService = new CartService((Cart) session.getAttribute("cart"));
                boolean added = cartService.addItem(foodItem);

                if (added) {
                    session.setAttribute("cart", cartService.getCart());
                    // Update cart count in session
                    Integer cartCount = (Integer) session.getAttribute("cartCount");
                    if (cartCount == null) {
                        cartCount = 0;
                    }
                    cartCount = cartService.getItemCount();
                    session.setAttribute("cartCount", cartCount);
                    response.sendRedirect(contextPath + "/menu.html?"
                            + "success=item_added");
                } else {
                    response.sendRedirect(contextPath + "/menu.html?"
                            + "error=cart_full");
                }

            } else if ("updateCart".equals(action)) {
                // Update cart item quantity
                if (itemIdParam == null || quantityParam == null) {
                    response.sendRedirect(contextPath + "/cart.html?"
                            + "error=invalid_parameters");
                    return;
                }
                int foodItemId = Integer.parseInt(itemIdParam);
                int quantity = Integer.parseInt(quantityParam);
                FoodItem foodItem = menuService.getFoodItemById(foodItemId);
                if (foodItem == null) {
                    response.sendRedirect(contextPath + "/cart.html?"
                            + "error=item_not_found");
                    return;
                }

                CartService cartService = new CartService((Cart) session.getAttribute("cart"));
                boolean updated = cartService.updateQuantity(foodItem, quantity);

                if (updated) {
                    session.setAttribute("cart", cartService.getCart());
                    Integer cartCount = cartService.getItemCount();
                    session.setAttribute("cartCount", cartCount);
                    double grandTotal = cartService.calculateGrandTotal();
                    response.sendRedirect(contextPath + "/cart.html?"
                            + "success=quantity_updated"
                            + "&grandTotal=" + String.format("%.2f", grandTotal));
                } else {
                    response.sendRedirect(contextPath + "/cart.html?"
                            + "error=invalid_quantity");
                }

            } else if ("removeFromCart".equals(action)) {
                // Remove item from cart
                if (itemIdParam == null) {
                    response.sendRedirect(contextPath + "/cart.html?"
                            + "error=invalid_parameters");
                    return;
                }
                int foodItemId = Integer.parseInt(itemIdParam);
                FoodItem foodItem = menuService.getFoodItemById(foodItemId);
                if (foodItem == null) {
                    response.sendRedirect(contextPath + "/cart.html?"
                            + "error=item_not_found");
                    return;
                }

                CartService cartService = new CartService((Cart) session.getAttribute("cart"));
                cartService.removeItem(foodItem);
                session.setAttribute("cart", cartService.getCart());
                Integer cartCount = cartService.getItemCount();
                session.setAttribute("cartCount", cartCount);

                response.sendRedirect(contextPath + "/cart.html?"
                        + "success=item_removed");

            } else {
                response.sendRedirect(contextPath + "/menu.html?"
                        + "error=invalid_action");
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error in MenuServlet doPost", e);
            response.sendRedirect(contextPath + "/menu.html?"
                    + "error=server_error");
        }
    }
}