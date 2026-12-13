package com.restaurant.filter;

import com.restaurant.model.User;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Role Authorization Filter for granular permission control.
 * Demonstrates: Filter pattern, role-based authorization.
 * Built on top of AuthenticationFilter - checks specific role permissions.
 * Returns 403 Forbidden when user lacks required permission.
 */
public class RoleAuthorizationFilter implements Filter {

    private static final Logger logger = Logger.getLogger(RoleAuthorizationFilter.class.getName());

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization code
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain filterChain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        HttpSession session = request.getSession(false);

        String requestUri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String method = request.getMethod();

        // Get the authenticated user from session
        User loggedInUser = (session != null) ? (User) session.getAttribute("loggedInUser") : null;

        if (loggedInUser == null) {
            // Not authenticated - let AuthenticationFilter handle 401
            filterChain.doFilter(servletRequest, servletResponse);
            return;
        }

        String userRole = loggedInUser.getRole();

        // ==========================================
        // ROLE-BASED AUTHORIZATION RULES
        // ==========================================

        // CUSTOMER role rules
        if ("CUSTOMER".equals(userRole)) {
            // Customer can access customer-facing endpoints
            // Customer cannot access admin-only endpoints
            if (requestUri.startsWith("/admin/") || requestUri.contains("/api/admin")) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json");
                String errorJson = "{\"success\": false, \"message\": \"Customer cannot access admin resources\"}";
                response.getWriter().write(errorJson);
                return;
            }
            // Customer cannot access kitchen-only endpoints
            if (requestUri.startsWith("/kitchen/") || requestUri.contains("/api/kitchen")) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json");
                String errorJson = "{\"success\": false, \"message\": \"Customer cannot access kitchen resources\"}";
                response.getWriter().write(errorJson);
                return;
            }
        }

        // ADMIN role rules
        else if ("ADMIN".equals(userRole)) {
            // Admin can access everything - no restrictions needed
            // Admin has full access to admin, kitchen, and customer areas
        }

        // KITCHEN role rules
        else if ("KITCHEN".equals(userRole)) {
            // Kitchen staff cannot access admin-only endpoints
            if (requestUri.startsWith("/admin/") || requestUri.contains("/api/admin")) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json");
                String errorJson = "{\"success\": false, \"message\": \"Kitchen staff cannot access admin resources\"}";
                response.getWriter().write(errorJson);
                return;
            }
            // Kitchen staff can access kitchen endpoints
            // Kitchen staff can also view customer area for order tracking
        }

        // If no specific restriction matched, continue
        filterChain.doFilter(servletRequest, servletResponse);
    }

    @Override
    public void destroy() {
        // Cleanup code
    }

    /**
     * Enum for user roles.
     * Demonstrates: Enum usage with encapsulation
     */
    public enum UserRole {
        CUSTOMER,
        ADMIN,
        KITCHEN
    }
}