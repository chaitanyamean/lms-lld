package com.library.repository;

import com.library.enums.BookStatus;
import com.library.model.Book;
import com.library.model.BookCopy;

import java.util.*;
import java.util.stream.Collectors;

/**
 * In-memory implementation of {@link BookRepository}.
 *
 * Uses HashMap for O(1) ISBN lookups and ArrayList for iteration.
 * Thread-safety is intentionally left out to keep the LLD focused on design;
 * a production implementation would use ConcurrentHashMap or a database.
 */
public class InMemoryBookRepository implements BookRepository {

    // isbn → Book (catalog)
    private final Map<String, Book> bookCatalog = new HashMap<>();

    // copyId → BookCopy (inventory)
    private final Map<String, BookCopy> copyInventory = new HashMap<>();

    // ── Book catalog ───────────────────────────────────────────────────────────

    @Override
    public void addBook(Book book) {
        if (bookCatalog.containsKey(book.getIsbn())) {
            throw new IllegalArgumentException("Book with ISBN " + book.getIsbn() + " already exists.");
        }
        bookCatalog.put(book.getIsbn(), book);
    }

    @Override
    public boolean removeBook(String isbn) {
        return bookCatalog.remove(isbn) != null;
    }

    @Override
    public void updateBook(Book book) {
        if (!bookCatalog.containsKey(book.getIsbn())) {
            throw new NoSuchElementException("Book with ISBN " + book.getIsbn() + " not found.");
        }
        bookCatalog.put(book.getIsbn(), book);
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(bookCatalog.get(isbn));
    }

    @Override
    public List<Book> findByTitle(String title) {
        String lower = title.toLowerCase();
        return bookCatalog.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    @Override
    public List<Book> findByAuthor(String author) {
        String lower = author.toLowerCase();
        return bookCatalog.values().stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(bookCatalog.values());
    }

    // ── BookCopy inventory ─────────────────────────────────────────────────────

    @Override
    public void addCopy(BookCopy copy) {
        copyInventory.put(copy.getCopyId(), copy);
    }

    @Override
    public boolean removeCopy(String copyId) {
        return copyInventory.remove(copyId) != null;
    }

    @Override
    public Optional<BookCopy> findCopyById(String copyId) {
        return Optional.ofNullable(copyInventory.get(copyId));
    }

    @Override
    public List<BookCopy> findCopiesByIsbn(String isbn) {
        return copyInventory.values().stream()
                .filter(c -> c.getBook().getIsbn().equals(isbn))
                .collect(Collectors.toList());
    }

    @Override
    public List<BookCopy> findCopiesByBranch(String branchId) {
        return copyInventory.values().stream()
                .filter(c -> c.getBranchId().equals(branchId))
                .collect(Collectors.toList());
    }

    @Override
    public List<BookCopy> findAvailableCopies(String isbn) {
        return copyInventory.values().stream()
                .filter(c -> c.getBook().getIsbn().equals(isbn)
                        && c.getStatus() == BookStatus.AVAILABLE)
                .collect(Collectors.toList());
    }
}
