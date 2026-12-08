package com.library.servlet.admin;

import com.library.dao.BorrowingDAO;
import com.library.model.Borrowing;
import com.library.model.User;
import com.library.service.BorrowingService;
import com.library.service.BorrowingServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Admin controller for managing Issue Requests (Approve/Reject), Active Borrowings,
 * Overdue Tracking, and Returned Books.
 */
@WebServlet(name = "AdminBorrowingServlet", urlPatterns = {"/admin/borrowings"})
public class AdminBorrowingServlet extends HttpServlet {

    private final BorrowingService borrowingService = new BorrowingServiceImpl();
    private final BorrowingDAO borrowingDAO = new BorrowingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        borrowingService.refreshOverdueStatuses();

        String statusFilter = req.getParameter("status");
        if (statusFilter == null || statusFilter.trim().isEmpty()) {
            statusFilter = "ALL";
        }

        List<Borrowing> borrowings = borrowingService.getAllBorrowings(statusFilter);

        req.setAttribute("borrowings", borrowings);
        req.setAttribute("selectedStatus", statusFilter);
        req.setAttribute("pendingRequestsCount", borrowingDAO.countPendingRequests());
        req.setAttribute("activeLoansCount", borrowingDAO.countActiveLoans());
        req.setAttribute("overdueLoansCount", borrowingDAO.countOverdueLoans());
        req.setAttribute("returnedLoansCount", borrowingDAO.countReturnedLoans());
        req.setAttribute("allCount", borrowingDAO.findAll().size());

        req.getRequestDispatcher("/WEB-INF/views/admin/borrowings.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        String borrowIdStr = req.getParameter("borrowId");
        String notes = req.getParameter("notes");
        String source = req.getParameter("source");
        String redirectBase = "dashboard".equalsIgnoreCase(source) ? "/admin/dashboard" : "/admin/borrowings";

        int borrowId;
        try {
            borrowId = Integer.parseInt(borrowIdStr != null ? borrowIdStr.trim() : "");
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + redirectBase + "?error=1&msg=" +
                    URLEncoder.encode("Invalid request ID.", StandardCharsets.UTF_8));
            return;
        }

        if ("approve".equalsIgnoreCase(action)) {
            BorrowingDAO.BorrowOperationStatus status = borrowingService.approveRequest(borrowId, notes);
            if (status.isSuccess()) {
                resp.sendRedirect(req.getContextPath() + redirectBase + "?success=1&msg=" +
                        URLEncoder.encode(status.message(), StandardCharsets.UTF_8));
            } else {
                resp.sendRedirect(req.getContextPath() + redirectBase + "?error=1&msg=" +
                        URLEncoder.encode(status.message(), StandardCharsets.UTF_8));
            }
            return;
        }

        if ("reject".equalsIgnoreCase(action)) {
            boolean rejected = borrowingService.rejectRequest(borrowId, notes);
            if (rejected) {
                resp.sendRedirect(req.getContextPath() + redirectBase + "?success=1&msg=" +
                        URLEncoder.encode("Issue request #" + borrowId + " has been rejected.", StandardCharsets.UTF_8));
            } else {
                resp.sendRedirect(req.getContextPath() + redirectBase + "?error=1&msg=" +
                        URLEncoder.encode("Could not reject request #" + borrowId + ". Only pending requests can be rejected.", StandardCharsets.UTF_8));
            }
            return;
        }

        if ("return".equalsIgnoreCase(action)) {
            HttpSession session = req.getSession(false);
            User admin = session != null ? (User) session.getAttribute("loggedUser") : null;
            int adminId = admin != null ? admin.getUserId() : 0;
            boolean returned = borrowingService.returnBook(borrowId, adminId, true);
            if (returned) {
                resp.sendRedirect(req.getContextPath() + redirectBase + "?success=1&msg=" +
                        URLEncoder.encode("Book return confirmed for Loan #" + borrowId + ".", StandardCharsets.UTF_8));
            } else {
                resp.sendRedirect(req.getContextPath() + redirectBase + "?error=1&msg=" +
                        URLEncoder.encode("Could not process return for Loan #" + borrowId + ".", StandardCharsets.UTF_8));
            }
            return;
        }

        resp.sendRedirect(req.getContextPath() + redirectBase);
    }
}
