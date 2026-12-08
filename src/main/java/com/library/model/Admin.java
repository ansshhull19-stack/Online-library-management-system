package com.library.model;

import java.sql.Timestamp;

public class Admin extends LibraryMember {
    private static final long serialVersionUID = 1L;

    private int adminId;
    private String department;
    private String employeeCode;
    private String accessLevel;

    // Joined user details
    private User user;

    public Admin() {
        setRole("ADMIN");
    }

    public Admin(int adminId, int userId, String department, String employeeCode, String accessLevel, Timestamp createdAt) {
        this.adminId = adminId;
        this.userId = userId;
        this.department = department;
        this.employeeCode = employeeCode;
        this.accessLevel = accessLevel;
        this.createdAt = createdAt;
        this.role = "ADMIN";
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getAccessLevel() {
        return accessLevel;
    }

    public void setAccessLevel(String accessLevel) {
        this.accessLevel = accessLevel;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
        if (user != null) {
            this.userId = user.getUserId();
            this.username = user.getUsername();
            this.email = user.getEmail();
            this.fullName = user.getFullName();
            this.phone = user.getPhone();
        }
    }

    @Override
    public String getDashboardRoute() {
        return "/admin/dashboard";
    }

    @Override
    public int getMaxAllowedLoans() {
        return 20;
    }

    @Override
    public String getRoleBadgeText() {
        return "Administrator (" + (accessLevel != null ? accessLevel : "STAFF") + ")";
    }

    @Override
    public String getEntitySummary() {
        return "Admin #" + employeeCode + " [" + department + "]";
    }
}
