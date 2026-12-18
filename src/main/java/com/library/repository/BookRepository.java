package com.library.repository;

import com.library.model.Book;
import com.library.model.BookCopy;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Book catalog and BookCopy inventory operations.
 *
 * Abstracts the data-access layer so the service layer is not coupled to any
 * specific storage mechanism (in-memory, database, file, etc.).
 * Satisfies the Dependency Inversion Principle — services depend on this
 * abstraction, not on a concrete class.
 */
public interface BookRepository {

    // ── Book catalog ───────────────────────────────────────────────────────────

    /** Persist a new book to the catalog. Throws if ISBN already exists. */
    void addBook(Book book);

    /** Remove a book from the catalog by ISBN. */
    boolean removeBook(String isbn);

    /** Update an existing book's metadata. */
    void updateBook(Book book);

    /** Find a book by its ISBN. */
    Optional<Book> findByIsbn(String isbn);

    /** Find all books whose title contains the given string (case-insensitive). */
    List<Book> findByTitle(String title);

    /** Find all books by a given author (case-insensitive partial match). */
    List<Book> findByAuthor(String author);

    /** Return all books in the catalog. */
    List<Book> findAll();

    // ── BookCopy inventory ─────────────────────────────────────────────────────

    /** Add a physical copy of a book to the inventory. */
    void addCopy(BookCopy copy);

    /** Remove a copy by its copyId. */
    boolean removeCopy(String copyId);

    /** Find a specific copy by its unique ID. */
    Optional<BookCopy> findCopyById(String copyId);

    /** Find all copies of a given ISBN. */
    List<BookCopy> findCopiesByIsbn(String isbn);

    /** Find all copies held at a specific branch. */
    List<BookCopy> findCopiesByBranch(String branchId);

    /** Find all available copies of a given ISBN. */
    List<BookCopy> findAvailableCopies(String isbn);
}
