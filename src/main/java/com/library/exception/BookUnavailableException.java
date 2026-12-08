package com.library.exception;

/**
 * Thrown when a requested book has zero available copies or does not exist.
 */
public class BookUnavailableException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public BookUnavailableException(String message) {
        super(message);
    }
}
