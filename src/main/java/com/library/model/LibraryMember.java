package com.library.model;

/**
 * Abstract parent representing any authenticated library participant (Student or Administrator).
 * Demonstrates Inheritance and Polymorphism for role-specific routing and borrow limits.
 */
public abstract class LibraryMember extends BaseEntity {
    private static final long serialVersionUID = 1L;

    protected int userId;
    protected String username;
    protected String email;
    protected String fullName;
    protected String phone;
    protected String role;

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public abstract String getDashboardRoute();

    public abstract int getMaxAllowedLoans();

    public abstract String getRoleBadgeText();
}
