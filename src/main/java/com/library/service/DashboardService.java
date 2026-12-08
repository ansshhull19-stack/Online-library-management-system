package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.BorrowingDAO;
import com.library.dao.UserDAO;
import com.library.model.LibraryStats;

/**
 * Aggregates real-time library statistics and category metrics for dashboards.
 */
public class DashboardService {

    private final BookDAO bookDAO = new BookDAO();
    private final UserDAO userDAO = new UserDAO();
    private final BorrowingDAO borrowingDAO = new BorrowingDAO();

    public LibraryStats getLibraryStatistics() {
        borrowingDAO.updateOverdueStatuses();

        LibraryStats stats = new LibraryStats();
        int totalCopies = bookDAO.countTotalCopies();
        int availableCopies = bookDAO.countAvailableCopies();

        stats.setTotalTitles(bookDAO.countTotalTitles());
        stats.setTotalCopies(totalCopies);
        stats.setAvailableCopies(availableCopies);
        stats.setIssuedCopies(Math.max(0, totalCopies - availableCopies));
        stats.setActiveLoans(borrowingDAO.countActiveLoans());
        stats.setPendingRequests(borrowingDAO.countPendingRequests());
        stats.setOverdueLoans(borrowingDAO.countOverdueLoans());
        stats.setReturnedLoans(borrowingDAO.countReturnedLoans());
        stats.setTotalStudents(userDAO.countStudents());
        stats.setTotalFinesCollected(borrowingDAO.sumCollectedFines());
        stats.setCategoryDistribution(bookDAO.getCategoryCounts());

        return stats;
    }
}
