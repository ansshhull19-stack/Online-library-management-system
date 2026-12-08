package com.library.servlet;

import com.library.model.Book;
import com.library.model.Borrowing;
import com.library.model.User;
import com.library.service.BookService;
import com.library.service.BookServiceImpl;
import com.library.service.BorrowingService;
import com.library.service.BorrowingServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Student / Member Dashboard Controller.
 * Displays active issued books, pending issue requests, due-date warnings, and quick catalog access.
 */
@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard"})
public class DashboardServlet extends HttpServlet {

    private final BorrowingService borrowingService = new BorrowingServiceImpl();
    private final BookService bookService = new BookServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User loggedUser = (session != null) ? (User) session.getAttribute("loggedUser") : null;

        if (loggedUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login?error=login_required");
            return;
        }

        if (loggedUser.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }

        List<Borrowing> userLoans = borrowingService.getUserBorrowings(loggedUser.getUserId());
        List<Borrowing> activeLoans = new ArrayList<>();
        List<Borrowing> pendingRequests = new ArrayList<>();
        List<Borrowing> historyLoans = new ArrayList<>();
        int overdueCount = 0;
        int dueSoonCount = 0;
        BigDecimal totalFines = BigDecimal.ZERO;

        for (Borrowing loan : userLoans) {
            if (loan.isPending()) {
                pendingRequests.add(loan);
            } else if (loan.isActiveLoan()) {
                activeLoans.add(loan);
                if (loan.isOverdue()) {
                    overdueCount++;
                } else if (loan.getDaysRemaining() <= 3) {
                    dueSoonCount++;
                }
            } else {
                historyLoans.add(loan);
            }
            totalFines = totalFines.add(loan.getEstimatedFine());
        }

        List<Book> recommendedBooks = bookService.searchBooks(null, null, true, "available", 1, 3);
        List<String> categories = bookService.getAllCategories();

        req.setAttribute("activeLoans", activeLoans);
        req.setAttribute("pendingRequests", pendingRequests);
        req.setAttribute("historyLoans", historyLoans);
        req.setAttribute("activeCount", activeLoans.size());
        req.setAttribute("pendingCount", pendingRequests.size());
        req.setAttribute("returnedCount", (int) historyLoans.stream().filter(Borrowing::isReturned).count());
        req.setAttribute("overdueCount", overdueCount);
        req.setAttribute("dueSoonCount", dueSoonCount);
        req.setAttribute("totalFines", totalFines);
        req.setAttribute("maxLoans", loggedUser.getMaxAllowedLoans());
        req.setAttribute("recommendedBooks", recommendedBooks);
        req.setAttribute("categories", categories);

        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
