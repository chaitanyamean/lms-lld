package com.library.recommendation;

import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Patron;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Concrete Strategy — recommends books by authors the patron has previously read.
 *
 * Algorithm:
 *  1. Identify authors from the patron's borrow history, ranked by read frequency.
 *  2. Return up to {@code limit} unread books by those authors, most-read author first.
 *  3. Fall back to genre-based logic if no author preferences exist.
 */
public class AuthorBasedRecommendationStrategy implements RecommendationStrategy {

    @Override
    public List<Book> recommend(Patron patron, List<Book> allBooks, int limit) {
        // ISBNs already borrowed
        Set<String> alreadyRead = patron.getBorrowHistory().stream()
                .map(BorrowRecord::getIsbn)
                .collect(Collectors.toSet());

        // Count how many books from each author the patron has read
        Map<String, Long> authorReadCount = patron.getBorrowHistory().stream()
                .map(BorrowRecord::getIsbn)
                .flatMap(isbn -> allBooks.stream()
                        .filter(b -> b.getIsbn().equals(isbn))
                        .map(Book::getAuthor))
                .collect(Collectors.groupingBy(a -> a, Collectors.counting()));

        if (authorReadCount.isEmpty()) {
            // Cold-start: return first N books
            return allBooks.stream()
                    .filter(b -> !alreadyRead.contains(b.getIsbn()))
                    .limit(limit)
                    .collect(Collectors.toList());
        }

        // Rank authors by read count descending
        List<String> rankedAuthors = authorReadCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        List<Book> recommendations = new ArrayList<>();
        for (String author : rankedAuthors) {
            if (recommendations.size() >= limit) break;

            allBooks.stream()
                    .filter(b -> b.getAuthor().equalsIgnoreCase(author)
                            && !alreadyRead.contains(b.getIsbn()))
                    .filter(b -> recommendations.stream().noneMatch(r -> r.getIsbn().equals(b.getIsbn())))
                    .limit(limit - recommendations.size())
                    .forEach(recommendations::add);
        }

        return recommendations;
    }
}
