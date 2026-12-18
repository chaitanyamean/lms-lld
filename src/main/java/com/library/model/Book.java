package com.library.model;

import com.library.enums.Genre;

import java.util.Objects;

/**
 * Represents a book's catalog entry (the logical book, not a physical copy).
 * Encapsulates title, author, ISBN, publication year, and genre.
 *
 * A single Book can have multiple BookCopy instances spread across branches.
 */
public class Book {

    private final String isbn;        // unique identifier
    private String title;
    private String author;
    private int publicationYear;
    private Genre genre;

    public Book(String isbn, String title, String author, int publicationYear, Genre genre) {
        if (isbn == null || isbn.isBlank())   throw new IllegalArgumentException("ISBN cannot be blank");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title cannot be blank");
        if (author == null || author.isBlank()) throw new IllegalArgumentException("Author cannot be blank");

        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.genre = genre;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getPublicationYear() { return publicationYear; }
    public Genre getGenre() { return genre; }

    // ── Setters (update support) ──────────────────────────────────────────────

    public void setTitle(String title) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title cannot be blank");
        this.title = title;
    }

    public void setAuthor(String author) {
        if (author == null || author.isBlank()) throw new IllegalArgumentException("Author cannot be blank");
        this.author = author;
    }

    public void setPublicationYear(int publicationYear) { this.publicationYear = publicationYear; }
    public void setGenre(Genre genre) { this.genre = genre; }

    // ── Equality based on ISBN ────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book book)) return false;
        return isbn.equals(book.isbn);
    }

    @Override
    public int hashCode() { return Objects.hash(isbn); }

    @Override
    public String toString() {
        return String.format("Book{isbn='%s', title='%s', author='%s', year=%d, genre=%s}",
                isbn, title, author, publicationYear, genre);
    }
}
