package com.library.exception;

/**
 * Thrown when attempting to create a duplicate user, email, ISBN, or active loan request.
 */
public class DuplicateRecordException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public DuplicateRecordException(String message) {
        super(message);
    }
}
