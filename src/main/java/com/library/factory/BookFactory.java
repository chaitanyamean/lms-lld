package com.library.factory;

import com.library.enums.Genre;
import com.library.model.Book;

/**
 * Factory interface for creating {@link Book} instances.
 *
 * Design Pattern: Factory Method (GoF)
 *
 * Abstracts the construction logic so that callers depend on this interface
 * rather than on concrete constructors. New book types (e.g., EBook, AudioBook)
 * can be introduced by adding new factory implementations without changing
 * any existing code — satisfying the Open/Closed Principle.
 */
public interface BookFactory {

    /**
     * Creates a Book with the provided catalog details.
     *
     * @param isbn            unique identifier
     * @param title           book title
     * @param author          primary author
     * @param publicationYear year of publication
     * @param genre           genre classification
     * @return a fully constructed Book instance
     */
    Book createBook(String isbn, String title, String author, int publicationYear, Genre genre);
}
