package com.library.exception;

/** Thrown when a patron cannot be found by the given identifier. */
public class PatronNotFoundException extends LibraryException {
    public PatronNotFoundException(String message) { super(message); }
}
