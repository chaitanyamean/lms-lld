package com.library.exception;

/** Thrown when a book or book copy cannot be found in the inventory. */
public class BookNotFoundException extends LibraryException {
    public BookNotFoundException(String message) { super(message); }
}
