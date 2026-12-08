package com.library.exception;

/**
 * Thrown when form or API parameters fail server-side validation rules.
 */
public class ValidationException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
