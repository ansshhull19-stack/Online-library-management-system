package com.library.model;

import java.sql.Timestamp;

public class User extends LibraryMember {
    private static final long serialVersionUID = 1L;

    private String passwordHash;

    public User() {
    }

    public User(int userId, String username, String email, String passwordHash, String fullName, String phone, String role, Timestamp createdAt) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.phone = phone;
        this.role = role;
        this.createdAt = createdAt;
    }

    public User(String username, String email, String passwordHash, String fullName, String phone, String role) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.phone = phone;
        this.role = role;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }

    public boolean isStudent() {
        return "STUDENT".equalsIgnoreCase(this.role);
    }

    @Override
    public String getDashboardRoute() {
        return isAdmin() ? "/admin/dashboard" : "/dashboard";
    }

    @Override
    public int getMaxAllowedLoans() {
        return isAdmin() ? 15 : 5;
    }

    @Override
    public String getRoleBadgeText() {
        return isAdmin() ? "Library Administrator" : "Student Member";
    }

    @Override
    public String getEntitySummary() {
        return fullName + " (@" + username + ") - " + getRoleBadgeText();
    }
}
