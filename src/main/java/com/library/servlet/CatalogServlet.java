package com.library.servlet;

import com.google.gson.Gson;
import com.library.model.Book;
import com.library.service.BookService;
import com.library.service.BookServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "CatalogServlet", urlPatterns = {"/catalog"})
public class CatalogServlet extends HttpServlet {

    private final BookService bookService = new BookServiceImpl();
    private final Gson gson = new Gson();
    private static final int PAGE_SIZE = 12;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String query = req.getParameter("q");
        String category = req.getParameter("category");
        String availableParam = req.getParameter("available");
        String sortBy = req.getParameter("sort");
        boolean availableOnly = "1".equals(availableParam) || "true".equalsIgnoreCase(availableParam);

        String pageParam = req.getParameter("page");
        int page = 1;
        if (pageParam != null) {
            try {
                page = Math.max(1, Integer.parseInt(pageParam));
            } catch (NumberFormatException ignored) {}
        }

        List<Book> books = bookService.searchBooks(query, category, availableOnly, sortBy, page, PAGE_SIZE);
        int totalResults = bookService.countSearchResults(query, category, availableOnly);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalResults / PAGE_SIZE));
        List<String> categories = bookService.getAllCategories();

        String format = req.getParameter("format");
        if ("json".equalsIgnoreCase(format)) {
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("books", books);
            jsonMap.put("totalResults", totalResults);
            jsonMap.put("page", page);
            jsonMap.put("totalPages", totalPages);
            resp.getWriter().write(gson.toJson(jsonMap));
            return;
        }

        req.setAttribute("books", books);
        req.setAttribute("categories", categories);
        req.setAttribute("selectedCategory", category != null ? category : "ALL");
        req.setAttribute("selectedSort", sortBy != null ? sortBy : "title");
        req.setAttribute("searchQuery", query != null ? query : "");
        req.setAttribute("availableOnly", availableOnly);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalResults", totalResults);

        req.getRequestDispatcher("/WEB-INF/views/catalog.jsp").forward(req, resp);
    }
}
