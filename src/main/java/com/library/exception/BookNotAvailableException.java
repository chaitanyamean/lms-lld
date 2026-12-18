package com.library.exception;

/** Thrown when all copies of a requested book are currently borrowed. */
public class BookNotAvailableException extends LibraryException {
    public BookNotAvailableException(String message) { super(message); }
}
