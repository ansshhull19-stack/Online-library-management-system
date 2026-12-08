package com.library.servlet;

import com.library.model.Book;
import com.library.model.LibraryStats;
import com.library.service.BookService;
import com.library.service.BookServiceImpl;
import com.library.service.DashboardService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "HomeServlet", urlPatterns = {"", "/home"})
public class HomeServlet extends HttpServlet {

    private final BookService bookService = new BookServiceImpl();
    private final DashboardService dashboardService = new DashboardService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Book> featuredBooks = bookService.getFeaturedBooks(6);
        LibraryStats stats = dashboardService.getLibraryStatistics();

        req.setAttribute("featuredBooks", featuredBooks);
        req.setAttribute("stats", stats);
        req.setAttribute("totalTitles", stats.getTotalTitles());
        req.setAttribute("totalCopies", stats.getTotalCopies());
        req.setAttribute("availableCopies", stats.getAvailableCopies());
        req.setAttribute("registeredStudents", stats.getTotalStudents());
        req.setAttribute("activeLoans", stats.getActiveLoans());

        req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
    }
}
