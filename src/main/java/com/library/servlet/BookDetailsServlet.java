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
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Displays rich single-book details, availability metrics, and direct Issue Request action.
 */
@WebServlet(name = "BookDetailsServlet", urlPatterns = {"/book-details"})
public class BookDetailsServlet extends HttpServlet {

    private final BookService bookService = new BookServiceImpl();
    private final BorrowingService borrowingService = new BorrowingServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idParam = req.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/catalog");
            return;
        }

        int bookId;
        try {
            bookId = Integer.parseInt(idParam.trim());
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/catalog?error=1&msg=" +
                    URLEncoder.encode("Invalid book identifier.", StandardCharsets.UTF_8));
            return;
        }

        Book book = bookService.getBookById(bookId);
        if (book == null) {
            resp.sendRedirect(req.getContextPath() + "/catalog?error=1&msg=" +
                    URLEncoder.encode("Requested book was not found.", StandardCharsets.UTF_8));
            return;
        }

        HttpSession session = req.getSession(false);
        User loggedUser = (session != null) ? (User) session.getAttribute("loggedUser") : null;
        if (loggedUser != null) {
            List<Borrowing> userLoans = borrowingService.getUserBorrowings(loggedUser.getUserId());
            for (Borrowing loan : userLoans) {
                if (loan.getBookId() == bookId && (loan.isPending() || loan.isActiveLoan())) {
                    req.setAttribute("activeLoanForBook", loan);
                    break;
                }
            }
        }

        List<Book> relatedBooks = bookService.searchBooks(null, book.getCategory(), false, "title", 1, 4)
                .stream()
                .filter(b -> b.getBookId() != bookId)
                .limit(3)
                .collect(Collectors.toList());

        req.setAttribute("book", book);
        req.setAttribute("relatedBooks", relatedBooks);

        req.getRequestDispatcher("/WEB-INF/views/book-details.jsp").forward(req, resp);
    }
}
