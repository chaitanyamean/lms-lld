package com.library.service;

import com.library.exception.BookNotFoundException;
import com.library.factory.BookFactory;
import com.library.enums.Genre;
import com.library.model.Book;
import com.library.model.BookCopy;
import com.library.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Handles all book catalog and inventory management operations.
 *
 * Responsibilities:
 *  - Add / remove / update books in the catalog
 *  - Add physical copies to a branch
 *  - Search books by title, author, or ISBN
 *
 * Single Responsibility Principle: this class only deals with catalog concerns;
 * lending is handled by {@link LendingService}.
 */
public class CatalogService {

    private static final Logger log = LoggerFactory.getLogger(CatalogService.class);

    private final BookRepository bookRepository;
    private final BookFactory bookFactory;

    public CatalogService(BookRepository bookRepository, BookFactory bookFactory) {
        this.bookRepository = bookRepository;
        this.bookFactory    = bookFactory;
    }

    // ── Add / Remove / Update ──────────────────────────────────────────────────

    /**
     * Creates and persists a new book catalog entry using the injected factory.
     */
    public Book addBook(String isbn, String title, String author, int year, Genre genre) {
        Book book = bookFactory.createBook(isbn, title, author, year, genre);
        bookRepository.addBook(book);
        log.info("Book added to catalog: {}", book);
        return book;
    }

    /**
     * Adds a physical copy of an existing catalog book to the given branch.
     */
    public BookCopy addCopy(String isbn, String branchId) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Cannot add copy — book not found: " + isbn));
        BookCopy copy = new BookCopy(book, branchId);
        bookRepository.addCopy(copy);
        log.info("Copy added: {}", copy);
        return copy;
    }

    public boolean removeBook(String isbn) {
        boolean removed = bookRepository.removeBook(isbn);
        if (removed) log.info("Book removed from catalog: {}", isbn);
        else log.warn("Remove failed — book not found: {}", isbn);
        return removed;
    }

    public void updateBook(Book book) {
        bookRepository.updateBook(book);
        log.info("Book updated: {}", book);
    }

    // ── Search ─────────────────────────────────────────────────────────────────

    public Book findByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book not found with ISBN: " + isbn));
    }

    public List<Book> findByTitle(String title) {
        List<Book> results = bookRepository.findByTitle(title);
        log.debug("Search by title '{}' returned {} results", title, results.size());
        return results;
    }

    public List<Book> findByAuthor(String author) {
        List<Book> results = bookRepository.findByAuthor(author);
        log.debug("Search by author '{}' returned {} results", author, results.size());
        return results;
    }

    public List<Book> findAllBooks() {
        return bookRepository.findAll();
    }

    // ── Inventory queries ──────────────────────────────────────────────────────

    public List<BookCopy> findAvailableCopies(String isbn) {
        return bookRepository.findAvailableCopies(isbn);
    }

    public List<BookCopy> findCopiesByBranch(String branchId) {
        return bookRepository.findCopiesByBranch(branchId);
    }

    public List<BookCopy> findCopiesByIsbn(String isbn) {
        return bookRepository.findCopiesByIsbn(isbn);
    }
}
