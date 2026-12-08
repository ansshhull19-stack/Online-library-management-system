package com.library.service;

import com.library.exception.DuplicateRecordException;
import com.library.exception.ValidationException;
import com.library.model.Book;

import java.util.List;

public interface BookService {
    List<Book> searchBooks(String query, String category, boolean availableOnly, String sortBy, int page, int pageSize);
    int countSearchResults(String query, String category, boolean availableOnly);
    List<String> getAllCategories();
    List<Book> getFeaturedBooks(int limit);
    Book getBookById(int bookId);
    Book createBook(Book book) throws ValidationException, DuplicateRecordException;
    Book updateBook(Book book) throws ValidationException;
    boolean deleteBook(int bookId);
}
