package com.library.model;

import java.sql.Timestamp;

/**
 * Specialized student entity extending User for student-specific loan rules and metadata.
 */
public class StudentMember extends User {
    private static final long serialVersionUID = 1L;
    public static final int STUDENT_MAX_LOANS = 5;

    private int activeLoanCount;

    public StudentMember() {
        setRole("STUDENT");
    }

    public StudentMember(int userId, String username, String email, String passwordHash,
                         String fullName, String phone, Timestamp createdAt) {
        super(userId, username, email, passwordHash, fullName, phone, "STUDENT", createdAt);
    }

    public int getActiveLoanCount() {
        return activeLoanCount;
    }

    public void setActiveLoanCount(int activeLoanCount) {
        this.activeLoanCount = activeLoanCount;
    }

    public boolean canBorrowMore() {
        return activeLoanCount < getMaxAllowedLoans();
    }

    @Override
    public int getMaxAllowedLoans() {
        return STUDENT_MAX_LOANS;
    }

    @Override
    public String getDashboardRoute() {
        return "/dashboard";
    }
}
