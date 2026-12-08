package com.library.servlet.admin;

import com.library.dao.BorrowingDAO;
import com.library.dao.UserDAO;
import com.library.model.Borrowing;
import com.library.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "AdminUserServlet", urlPatterns = {"/admin/users"})
public class AdminUserServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final BorrowingDAO borrowingDAO = new BorrowingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<User> students = userDAO.getAllStudents();
        List<Borrowing> allBorrowings = borrowingDAO.getAllBorrowings("ALL");

        // Compute active and total loan counts per student using Java Collections
        Map<Integer, Integer> activeLoanCounts = new HashMap<>();
        Map<Integer, Integer> totalLoanCounts = new HashMap<>();
        for (Borrowing b : allBorrowings) {
            totalLoanCounts.merge(b.getUserId(), 1, Integer::sum);
            if (b.isActiveLoan()) {
                activeLoanCounts.merge(b.getUserId(), 1, Integer::sum);
            }
        }

        req.setAttribute("students", students);
        req.setAttribute("studentCount", students.size());
        req.setAttribute("activeLoanCounts", activeLoanCounts);
        req.setAttribute("totalLoanCounts", totalLoanCounts);

        req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
    }
}
