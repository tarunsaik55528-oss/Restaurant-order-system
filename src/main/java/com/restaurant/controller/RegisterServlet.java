package com.restaurant.controller;

import com.restaurant.model.User;
import com.restaurant.service.AuthenticationService;
import com.restaurant.util.PasswordUtil;
import com.restaurant.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet handling user registration.
 * Demonstrates: Controller pattern, input validation,
 * communication with AuthenticationService.
 */
public class RegisterServlet extends HttpServlet {

    private static final Logger logger = Logger.getLogger(RegisterServlet.class.getName());
    private AuthenticationService authService;

    @Override
    public void init() throws ServletException {
        authService = new AuthenticationService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        String contextPath = request.getContextPath();

        try {
            // Validate input fields
            if (name == null || name.trim().isEmpty()) {
                response.sendRedirect(contextPath + "/register.html?error=empty_name");
                return;
            }

            if (email == null || email.trim().isEmpty()) {
                response.sendRedirect(contextPath + "/register.html?error=empty_email");
                return;
            }

            if (password == null || password.isEmpty()) {
                response.sendRedirect(contextPath + "/register.html?error=empty_password");
                return;
            }

            if (confirmPassword == null || confirmPassword.isEmpty()) {
                response.sendRedirect(contextPath + "/register.html?error=empty_confirm_password");
                return;
            }

            // Validate email format
            if (!ValidationUtil.isValidEmail(email)) {
                response.sendRedirect(contextPath + "/register.html?error=invalid_email");
                return;
            }

            // Validate password match
            if (!password.equals(confirmPassword)) {
                response.sendRedirect(contextPath + "/register.html?error=password_mismatch");
                return;
            }

            // Validate password strength
            if (!PasswordUtil.isPasswordStrong(password)) {
                response.sendRedirect(contextPath + "/register.html?error=weak_password");
                return;
            }

            // Create User object
            User user = new User();
            user.setName(name.trim());
            user.setEmail(email.trim().toLowerCase());
            user.setPasswordHash(password); // AuthenticationService will hash it
            user.setRole("CUSTOMER"); // Self-registration always creates CUSTOMER

            // Register through service layer
            boolean registered = authService.registerUser(user);

            if (registered) {
                logger.info("User registered successfully: " + email);
                // Auto-login after successful registration
                loginUser(request, response, user);
            } else {
                // Check if it's a duplicate email
                if (authService.isEmailAvailable(user.getEmail())) {
                    response.sendRedirect(contextPath + "/register.html?error=registration_failed");
                } else {
                    response.sendRedirect(contextPath + "/register.html?error=duplicate_email");
                }
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error during registration", e);
            response.sendRedirect(contextPath + "/register.html?error=server_error");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String error = request.getParameter("error");
        request.setAttribute("error", error);
        request.getRequestDispatcher("/register.html").forward(request, response);
    }

    /**
     * Log in the user after registration.
     */
    private void loginUser(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        try {
            // Authenticate the user
            User authenticatedUser = authService.authenticateUser(user.getEmail(), user.getPasswordHash());

            if (authenticatedUser != null) {
                // Create session
                HttpSession session = request.getSession(true);
                session.setAttribute("loggedInUser", authenticatedUser);
                session.setAttribute("userRole", authenticatedUser.getRole());

                // Set session timeout (30 minutes)
                session.setMaxInactiveInterval(30 * 60);

                // Redirect based on role
                String redirectUrl;
                String role = authenticatedUser.getRole();
                switch (role) {
                    case "ADMIN":
                        redirectUrl = "admin/dashboard.html";
                        break;
                    case "KITCHEN":
                        redirectUrl = "kitchen/dashboard.html";
                        break;
                    case "CUSTOMER":
                    default:
                        redirectUrl = "index.html";
                }
                response.sendRedirect(request.getContextPath() + redirectUrl);
            } else {
                response.sendRedirect(request.getContextPath() + "/register.html?error=login_failed");
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error during auto-login", e);
            response.sendRedirect(request.getContextPath() + "/register.html?error=server_error");
        }
    }
}