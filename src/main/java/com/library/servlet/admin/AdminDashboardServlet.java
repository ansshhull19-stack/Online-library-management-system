package com.library.servlet.admin;

import com.library.model.Borrowing;
import com.library.model.LibraryStats;
import com.library.service.BorrowingService;
import com.library.service.BorrowingServiceImpl;
import com.library.service.DashboardService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "AdminDashboardServlet", urlPatterns = {"/admin/dashboard", "/admin"})
public class AdminDashboardServlet extends HttpServlet {

    private final DashboardService dashboardService = new DashboardService();
    private final BorrowingService borrowingService = new BorrowingServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LibraryStats stats = dashboardService.getLibraryStatistics();

        List<Borrowing> pendingRequests = borrowingService.getAllBorrowings(Borrowing.STATUS_PENDING);
        List<Borrowing> recentLoans = borrowingService.getAllBorrowings("ALL");
        if (recentLoans.size() > 8) {
            recentLoans = recentLoans.subList(0, 8);
        }

        req.setAttribute("stats", stats);
        req.setAttribute("totalTitles", stats.getTotalTitles());
        req.setAttribute("totalCopies", stats.getTotalCopies());
        req.setAttribute("availableCopies", stats.getAvailableCopies());
        req.setAttribute("activeLoans", stats.getActiveLoans());
        req.setAttribute("pendingRequestsCount", stats.getPendingRequests());
        req.setAttribute("overdueLoans", stats.getOverdueLoans());
        req.setAttribute("totalStudents", stats.getTotalStudents());
        req.setAttribute("pendingRequests", pendingRequests);
        req.setAttribute("recentLoans", recentLoans);

        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
    }
}
