package com.library.exception;

/**
 * Thrown when an unauthenticated or unauthorized user attempts a protected operation.
 */
public class UnauthorizedAccessException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
