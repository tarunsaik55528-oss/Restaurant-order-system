package com.restaurant.controller;

import com.restaurant.model.Customer;
import com.restaurant.model.User;
import com.restaurant.filter.AuthenticationFilter;
import com.restaurant.util.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Authentication Controller handling login, logout, and registration.
 * Demonstrates: Controller pattern, methods with business logic,
 * shows PreparedStatement usage, role-based access.
 */
public class AuthController extends HttpServlet {

    private com.restaurant.dao.UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new com.restaurant.dao.UserDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        String contextPath = request.getContextPath();

        try {
            if (action == null) {
                action = "login";
            }

            switch (action) {
                case "login":
                    login(request, response);
                    break;
                case "register":
                    register(request, response);
                    break;
                case "logout":
                    logout(request, response);
                    break;
                default:
                    response.sendRedirect(contextPath + "/login.html?error=invalid_action");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect(contextPath + "/login.html?error=database_error");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if (action == null || action.equals("login")) {
            // Show login page
            request.getRequestDispatcher("/login.html").forward(request, response);
        } else if (action.equals("logout")) {
            try {
                logout(request, response);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Handle user login.
     * Demonstrates: Method with authentication logic, PreparedStatement,
     * password verification, session management.
     */
    private void login(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/login.html?error=empty_fields");
            return;
        }

        // Validate email format
        if (!com.restaurant.util.ValidationUtil.isValidEmail(email)) {
            response.sendRedirect(request.getContextPath() + "/login.html?error=invalid_email");
            return;
        }

        // Authenticate user
        Customer customer = userDAO.login(email, password);

        if (customer != null) {
            // Login successful - create session
            HttpSession session = request.getSession(true);
            session.setAttribute("loggedInUser", customer);

            // Set role based on customer's role
            AuthenticationFilter.UserRole userRole;
            switch (customer.getRole()) {
                case "ADMIN":
                    userRole = AuthenticationFilter.UserRole.ADMIN;
                    break;
                case "KITCHEN":
                    userRole = AuthenticationFilter.UserRole.KITCHEN;
                    break;
                default:
                    userRole = AuthenticationFilter.UserRole.CUSTOMER;
            }
            session.setAttribute("userRole", userRole);

            // Redirect based on role
            String redirectUrl;
            switch (userRole) {
                case ADMIN:
                    redirectUrl = "admin/dashboard.html";
                    break;
                case KITCHEN:
                    redirectUrl = "kitchen/dashboard.html";
                    break;
                case CUSTOMER:
                default:
                    redirectUrl = "index.html";
            }
            response.sendRedirect(request.getContextPath() + redirectUrl);
        } else {
            // Login failed
            response.sendRedirect(request.getContextPath() + "/login.html?error=invalid_credentials");
        }
    }

    /**
     * Handle user registration.
     * Demonstrates: Method with INSERT, validation, duplicate email check
     */
    private void register(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");

        // Validation
        if (name == null || name.isEmpty() || email == null || email.isEmpty()
                || password == null || password.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/register.html?error=empty_fields");
            return;
        }

        // Validate email format
        if (!com.restaurant.util.ValidationUtil.isValidEmail(email)) {
            response.sendRedirect(request.getContextPath() + "/register.html?error=invalid_email");
            return;
        }

        // Validate password strength
        if (!com.restaurant.util.PasswordUtil.isPasswordStrong(password)) {
            response.sendRedirect(request.getContextPath() + "/register.html?error=weak_password");
            return;
        }

        // Hash the password
        String hashedPassword = com.restaurant.util.PasswordUtil.hashPassword(password);

        // Check for duplicate email
        User existingUser = userDAO.findByEmail(email);
        if (existingUser != null) {
            response.sendRedirect(request.getContextPath() + "/register.html?error=duplicate_email");
            return;
        }

        // Create new customer
        Customer newUser = new Customer();
        newUser.setName(name);
        newUser.setEmail(email);
        newUser.setPasswordHash(hashedPassword);
        newUser.setRole("CUSTOMER");
        newUser.setPhone(phone != null ? phone : "");
        newUser.setAddress(address != null ? address : "");
        newUser.setActive(true);

        // Save to database
        boolean registered = userDAO.createUser(newUser);

        if (registered) {
            // Auto-login after registration
            login(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/register.html?error=registration_failed");
        }
    }

    /**
     * Handle user logout.
     * Demonstrates: Method with session invalidation
     */
    private void logout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login.html");
    }
}