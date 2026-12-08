package com.library.servlet.admin;

import com.library.exception.DuplicateRecordException;
import com.library.exception.ValidationException;
import com.library.model.Book;
import com.library.service.BookService;
import com.library.service.BookServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet(name = "AdminBookServlet", urlPatterns = {"/admin/books"})
public class AdminBookServlet extends HttpServlet {

    private final BookService bookService = new BookServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String query = req.getParameter("q");
        String category = req.getParameter("category");

        List<Book> books = bookService.searchBooks(query, category, false, "title", 1, 200);
        List<String> categories = bookService.getAllCategories();

        req.setAttribute("books", books);
        req.setAttribute("categories", categories);
        req.setAttribute("searchQuery", query != null ? query : "");
        req.setAttribute("selectedCategory", category != null ? category : "ALL");

        req.getRequestDispatcher("/WEB-INF/views/admin/books.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("add".equalsIgnoreCase(action)) {
            handleAddBook(req, resp);
        } else if ("edit".equalsIgnoreCase(action)) {
            handleEditBook(req, resp);
        } else if ("delete".equalsIgnoreCase(action)) {
            handleDeleteBook(req, resp);
        } else {
            resp.sendRedirect(req.getContextPath() + "/admin/books");
        }
    }

    private void handleAddBook(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String isbn = req.getParameter("isbn");
        String title = req.getParameter("title");
        String author = req.getParameter("author");
        String category = req.getParameter("category");
        String publisher = req.getParameter("publisher");
        String yearStr = req.getParameter("publicationYear");
        String totalCopiesStr = req.getParameter("totalCopies");
        String shelf = req.getParameter("locationShelf");
        String description = req.getParameter("description");
        String coverUrl = req.getParameter("coverImageUrl");

        int totalCopies = 1;
        try {
            if (totalCopiesStr != null && !totalCopiesStr.trim().isEmpty()) {
                totalCopies = Integer.parseInt(totalCopiesStr.trim());
            }
        } catch (NumberFormatException e) {
            redirectWithError(req, resp, "Total copies must be a valid positive number.");
            return;
        }

        Integer pubYear = null;
        try {
            if (yearStr != null && !yearStr.trim().isEmpty()) {
                pubYear = Integer.parseInt(yearStr.trim());
            }
        } catch (NumberFormatException e) {
            redirectWithError(req, resp, "Publication year must be a valid numeric year.");
            return;
        }

        Book book = new Book();
        book.setIsbn(isbn != null ? isbn.trim() : "");
        book.setTitle(title != null ? title.trim() : "");
        book.setAuthor(author != null ? author.trim() : "");
        book.setCategory(category != null ? category.trim() : "");
        book.setPublisher(publisher != null ? publisher.trim() : "");
        book.setPublicationYear(pubYear);
        book.setTotalCopies(totalCopies);
        book.setAvailableCopies(totalCopies);
        book.setLocationShelf(shelf != null ? shelf.trim() : "");
        book.setDescription(description != null ? description.trim() : "");
        book.setCoverImageUrl(coverUrl != null ? coverUrl.trim() : "");

        try {
            Book created = bookService.createBook(book);
            redirectWithSuccess(req, resp, "Book '" + created.getTitle() + "' added to catalog successfully.");
        } catch (ValidationException | DuplicateRecordException e) {
            redirectWithError(req, resp, e.getMessage());
        }
    }

    private void handleEditBook(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String bookIdStr = req.getParameter("bookId");
        int bookId;
        try {
            bookId = Integer.parseInt(bookIdStr != null ? bookIdStr.trim() : "");
        } catch (NumberFormatException e) {
            redirectWithError(req, resp, "Invalid book ID.");
            return;
        }

        Book existing = bookService.getBookById(bookId);
        if (existing == null) {
            redirectWithError(req, resp, "Book not found.");
            return;
        }

        String isbn = req.getParameter("isbn");
        String title = req.getParameter("title");
        String author = req.getParameter("author");
        String category = req.getParameter("category");
        String publisher = req.getParameter("publisher");
        String yearStr = req.getParameter("publicationYear");
        String totalCopiesStr = req.getParameter("totalCopies");
        String availableCopiesStr = req.getParameter("availableCopies");
        String shelf = req.getParameter("locationShelf");
        String description = req.getParameter("description");
        String coverUrl = req.getParameter("coverImageUrl");

        int totalCopies = existing.getTotalCopies();
        int availableCopies = existing.getAvailableCopies();
        try {
            if (totalCopiesStr != null && !totalCopiesStr.trim().isEmpty()) {
                totalCopies = Integer.parseInt(totalCopiesStr.trim());
            }
            if (availableCopiesStr != null && !availableCopiesStr.trim().isEmpty()) {
                availableCopies = Integer.parseInt(availableCopiesStr.trim());
            }
        } catch (NumberFormatException e) {
            redirectWithError(req, resp, "Copy counts must be valid integers.");
            return;
        }

        Integer pubYear = existing.getPublicationYear();
        try {
            if (yearStr != null && !yearStr.trim().isEmpty()) {
                pubYear = Integer.parseInt(yearStr.trim());
            }
        } catch (NumberFormatException ignored) {}

        existing.setIsbn(isbn != null ? isbn.trim() : existing.getIsbn());
        existing.setTitle(title != null ? title.trim() : "");
        existing.setAuthor(author != null ? author.trim() : "");
        existing.setCategory(category != null ? category.trim() : "");
        existing.setPublisher(publisher != null ? publisher.trim() : "");
        existing.setPublicationYear(pubYear);
        existing.setTotalCopies(totalCopies);
        existing.setAvailableCopies(availableCopies);
        existing.setLocationShelf(shelf != null ? shelf.trim() : "");
        existing.setDescription(description != null ? description.trim() : "");
        existing.setCoverImageUrl(coverUrl != null ? coverUrl.trim() : "");

        try {
            bookService.updateBook(existing);
            redirectWithSuccess(req, resp, "Book '" + existing.getTitle() + "' updated successfully.");
        } catch (ValidationException e) {
            redirectWithError(req, resp, e.getMessage());
        }
    }

    private void handleDeleteBook(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String bookIdStr = req.getParameter("bookId");
        int bookId;
        try {
            bookId = Integer.parseInt(bookIdStr != null ? bookIdStr.trim() : "");
        } catch (NumberFormatException e) {
            redirectWithError(req, resp, "Invalid book ID.");
            return;
        }

        boolean success = bookService.deleteBook(bookId);
        if (success) {
            redirectWithSuccess(req, resp, "Book removed from library catalog.");
        } else {
            redirectWithError(req, resp, "Cannot remove book because it currently has active or pending loan transactions.");
        }
    }

    private void redirectWithSuccess(HttpServletRequest req, HttpServletResponse resp, String msg) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/admin/books?success=1&msg=" +
                URLEncoder.encode(msg, StandardCharsets.UTF_8));
    }

    private void redirectWithError(HttpServletRequest req, HttpServletResponse resp, String msg) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/admin/books?error=1&msg=" +
                URLEncoder.encode(msg, StandardCharsets.UTF_8));
    }
}
