package com.restaurant.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet handling user logout.
 * Demonstrates: Session invalidation, proper logout flow.
 */
public class LogoutServlet extends HttpServlet {

    private static final Logger logger = Logger.getLogger(LogoutServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        processLogout(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        processLogout(request, response);
    }

    /**
     * Process the logout request.
     * Demonstrates: Session invalidation, session cleanup.
     */
    private void processLogout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session != null) {
            // Invalidate the session completely
            session.invalidate();

            logger.info("User session invalidated successfully");
        }

        // Redirect to login page with success message
        String contextPath = request.getContextPath();
        response.sendRedirect(contextPath + "/login.html?message=logged_out");
    }
}