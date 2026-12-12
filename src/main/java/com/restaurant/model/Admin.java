package com.restaurant.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model class representing an Administrator in the system.
 * Inherits from User base class for authentication fields.
 * Demonstrates: Classes, Encapsulation, Methods, Objects
 * Extends User base class with admin-specific functionality.
 */
@Entity
@Table(name = "users")
public class Admin extends User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id", nullable = unique = true)
    private int adminId; // Admin-specific ID

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(name = "department", length = 50)
    private String department;

    @Column(name = "login_count")
    private int loginCount;

    @Column(name = "last_login_ip", length = 45)
    private String lastLoginIp;

    // Default constructor
    public Admin() {
        super();
        this.adminId = 0;
        this.fullName = "";
        this.department = "Management";
        this.loginCount = 0;
        this.lastLoginIp = "";
    }

    // Parameterized constructor - calls super with User fields
    public Admin(String name, String email, String passwordHash, String role) {
        // Set via User base class setters
        this.setName(name);
        this.setEmail(email);
        this.setPasswordHash(passwordHash);
        this.setRole(role);
        this.setActive(true);
        this.adminId = 0;
        this.fullName = name;
        this.department = "Management";
        this.loginCount = 0;
        this.lastLoginIp = "";
    }

    // Admin-specific GETTERS
    public int getAdminId() {
        return adminId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getDepartment() {
        return department;
    }

    public int getLoginCount() {
        return loginCount;
    }

    public String getLastLoginIp() {
        return lastLoginIp;
    }

    // Admin-specific SETTERS with validation
    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public void setFullName(String fullName) {
        if (fullName != null && !fullName.trim().isEmpty()) {
            this.fullName = fullName.trim();
        }
    }

    public void setDepartment(String department) {
        if (department != null && !department.trim().isEmpty()) {
            this.department = department.trim();
        }
    }

    public void setLoginCount(int loginCount) {
        this.loginCount = loginCount;
    }

    public void setLastLoginIp(String lastLoginIp) {
        this.lastLoginIp = lastLoginIp;
    }

    /**
     * Increment login count and update last login IP.
     * Demonstrates: Method with state modification and side effects
     */
    public void recordLogin(String ipAddress) {
        this.loginCount++;
        this.lastLoginIp = ipAddress;
    }

    /**
     * Check if admin has permission for a specific area.
     * Demonstrates: Method with business logic for authorization
     */
    public boolean hasPermission(String area) {
        // Admins have access to all areas by default
        // Could be extended with department-based permissions
        return true;
    }

    /**
     * Get admin details for display.
     * Demonstrates: Method returning admin-specific info
     */
    public String getAdminDetails() {
        return "Admin: " + getFullName() + ", Department: " + department
                + ", Login Count: " + loginCount + ", Role: " + getRoleFormatted();
    }

    /**
     * Validate if this admin can manage a specific restaurant section.
     * Demonstrates: Method with conditional business logic
     */
    public boolean canManageSection(String section) {
        String lowerSection = section.toLowerCase();
        // Admins can manage all sections
        return lowerSection != null && !lowerSection.isEmpty();
    }

    @Override
    public String toString() {
        return "Admin{" +
                "adminId=" + adminId +
                ", " + super.toString() +
                ", fullName='" + fullName + '\'' +
                ", department='" + department + '\'' +
                ", loginCount=" + loginCount +
                '}';
    }
}