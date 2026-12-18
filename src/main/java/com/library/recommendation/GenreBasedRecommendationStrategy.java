package com.library.recommendation;

import com.library.enums.Genre;
import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Patron;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Concrete Strategy — recommends books based on the patron's genre preferences.
 *
 * Algorithm:
 *  1. Build the set of ISBNs the patron has already borrowed (exclude repeats).
 *  2. Rank genres by how many times the patron has borrowed from each.
 *  3. Return up to {@code limit} books from those genres, ordered by genre weight
 *     (most-borrowed genre first), skipping already-read titles.
 */
public class GenreBasedRecommendationStrategy implements RecommendationStrategy {

    @Override
    public List<Book> recommend(Patron patron, List<Book> allBooks, int limit) {
        // ISBNs already borrowed — don't re-recommend them
        Set<String> alreadyRead = patron.getBorrowHistory().stream()
                .map(BorrowRecord::getIsbn)
                .collect(Collectors.toSet());

        Map<Genre, Integer> preferences = patron.getGenrePreferences();

        if (preferences.isEmpty()) {
            // Cold-start: no history → return first N books from catalog
            return allBooks.stream()
                    .filter(b -> !alreadyRead.contains(b.getIsbn()))
                    .limit(limit)
                    .collect(Collectors.toList());
        }

        // Sort genres by patron preference weight descending
        List<Genre> rankedGenres = preferences.entrySet().stream()
                .sorted(Map.Entry.<Genre, Integer>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // Build recommendations: iterate genres in rank order, pick unread books
        List<Book> recommendations = new ArrayList<>();
        for (Genre genre : rankedGenres) {
            if (recommendations.size() >= limit) break;

            allBooks.stream()
                    .filter(b -> b.getGenre() == genre && !alreadyRead.contains(b.getIsbn()))
                    .filter(b -> recommendations.stream().noneMatch(r -> r.getIsbn().equals(b.getIsbn())))
                    .limit(limit - recommendations.size())
                    .forEach(recommendations::add);
        }

        return recommendations;
    }
}
