package com.library.factory;

import com.library.enums.Genre;
import com.library.model.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Concrete Factory – creates standard physical {@link Book} catalog entries.
 *
 * Adding an EBookFactory or AudioBookFactory in the future only requires
 * creating a new class that implements {@link BookFactory}; no existing
 * code needs to change.
 */
public class StandardBookFactory implements BookFactory {

    private static final Logger log = LoggerFactory.getLogger(StandardBookFactory.class);

    @Override
    public Book createBook(String isbn, String title, String author, int publicationYear, Genre genre) {
        Book book = new Book(isbn, title, author, publicationYear, genre);
        log.debug("Created book via StandardBookFactory: {}", book);
        return book;
    }
}
