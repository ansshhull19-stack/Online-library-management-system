package com.library.service;

import com.library.dao.BookDAO;
import com.library.exception.DuplicateRecordException;
import com.library.exception.ValidationException;
import com.library.model.Book;

import java.util.List;

public class BookServiceImpl implements BookService {

    private final BookDAO bookDAO;

    public BookServiceImpl() {
        this.bookDAO = new BookDAO();
    }

    public BookServiceImpl(BookDAO bookDAO) {
        this.bookDAO = bookDAO;
    }

    @Override
    public List<Book> searchBooks(String query, String category, boolean availableOnly, String sortBy, int page, int pageSize) {
        int safePage = Math.max(1, page);
        int safeSize = pageSize > 0 ? pageSize : 12;
        int offset = (safePage - 1) * safeSize;
        return bookDAO.searchBooks(query, category, availableOnly, sortBy, offset, safeSize);
    }

    @Override
    public int countSearchResults(String query, String category, boolean availableOnly) {
        return bookDAO.countSearchResults(query, category, availableOnly);
    }

    @Override
    public List<String> getAllCategories() {
        return bookDAO.getAllCategories();
    }

    @Override
    public List<Book> getFeaturedBooks(int limit) {
        return bookDAO.getFeaturedBooks(limit);
    }

    @Override
    public Book getBookById(int bookId) {
        return bookDAO.findById(bookId);
    }

    @Override
    public Book createBook(Book book) throws ValidationException, DuplicateRecordException {
        validateBookFields(book, true);

        if (bookDAO.findByIsbn(book.getIsbn()) != null) {
            throw new DuplicateRecordException("A book with ISBN '" + book.getIsbn() + "' already exists.");
        }

        if (book.getTotalCopies() < 1) {
            book.setTotalCopies(1);
        }
        book.setAvailableCopies(book.getTotalCopies());

        if (!bookDAO.addBook(book)) {
            throw new ValidationException("Failed to add book due to a database error.");
        }
        return book;
    }

    @Override
    public Book updateBook(Book book) throws ValidationException {
        validateBookFields(book, false);

        if (book.getTotalCopies() < 0) {
            book.setTotalCopies(0);
        }
        if (book.getAvailableCopies() < 0) {
            book.setAvailableCopies(0);
        }
        if (book.getAvailableCopies() > book.getTotalCopies()) {
            book.setAvailableCopies(book.getTotalCopies());
        }

        if (!bookDAO.updateBook(book)) {
            throw new ValidationException("Failed to update book details.");
        }
        return book;
    }

    @Override
    public boolean deleteBook(int bookId) {
        return bookDAO.deleteBook(bookId);
    }

    private void validateBookFields(Book book, boolean requireIsbn) throws ValidationException {
        if (book == null) {
            throw new ValidationException("Book data cannot be null.");
        }
        if (requireIsbn && (book.getIsbn() == null || book.getIsbn().trim().isEmpty())) {
            throw new ValidationException("ISBN is mandatory.");
        }
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new ValidationException("Book Title is mandatory.");
        }
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            throw new ValidationException("Author is mandatory.");
        }
        if (book.getCategory() == null || book.getCategory().trim().isEmpty()) {
            throw new ValidationException("Category is mandatory.");
        }
    }
}
