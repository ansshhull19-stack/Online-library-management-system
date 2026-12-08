package com.library.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aggregated analytics DTO for Admin and Home dashboards.
 */
public class LibraryStats implements Serializable {
    private static final long serialVersionUID = 1L;

    private int totalTitles;
    private int totalCopies;
    private int availableCopies;
    private int issuedCopies;
    private int activeLoans;
    private int pendingRequests;
    private int overdueLoans;
    private int returnedLoans;
    private int totalStudents;
    private BigDecimal totalFinesCollected = BigDecimal.ZERO;
    private Map<String, Integer> categoryDistribution = new LinkedHashMap<>();

    public int getTotalTitles() { return totalTitles; }
    public void setTotalTitles(int totalTitles) { this.totalTitles = totalTitles; }

    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    public int getIssuedCopies() { return issuedCopies; }
    public void setIssuedCopies(int issuedCopies) { this.issuedCopies = issuedCopies; }

    public int getActiveLoans() { return activeLoans; }
    public void setActiveLoans(int activeLoans) { this.activeLoans = activeLoans; }

    public int getPendingRequests() { return pendingRequests; }
    public void setPendingRequests(int pendingRequests) { this.pendingRequests = pendingRequests; }

    public int getOverdueLoans() { return overdueLoans; }
    public void setOverdueLoans(int overdueLoans) { this.overdueLoans = overdueLoans; }

    public int getReturnedLoans() { return returnedLoans; }
    public void setReturnedLoans(int returnedLoans) { this.returnedLoans = returnedLoans; }

    public int getTotalStudents() { return totalStudents; }
    public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }

    public BigDecimal getTotalFinesCollected() { return totalFinesCollected; }
    public void setTotalFinesCollected(BigDecimal totalFinesCollected) { this.totalFinesCollected = totalFinesCollected; }

    public Map<String, Integer> getCategoryDistribution() { return categoryDistribution; }
    public void setCategoryDistribution(Map<String, Integer> categoryDistribution) { this.categoryDistribution = categoryDistribution; }
}
