package com.library.exception;

/**
 * Base unchecked exception for all library domain errors.
 * Using a hierarchy of unchecked exceptions keeps service method signatures
 * clean while still allowing callers to catch specific error types.
 */
public class LibraryException extends RuntimeException {
    public LibraryException(String message) { super(message); }
    public LibraryException(String message, Throwable cause) { super(message, cause); }
}
