package com.library.recommendation;

import com.library.model.Book;
import com.library.model.Patron;

import java.util.List;

/**
 * Strategy interface for the book recommendation engine.
 *
 * Design Pattern: Strategy (GoF)
 *
 * Each concrete strategy encapsulates a different algorithm for picking
 * books to recommend to a patron. The RecommendationService holds a
 * reference to this interface and delegates to whichever strategy is
 * configured at runtime — satisfying the Open/Closed Principle (new
 * algorithms can be added without modifying existing code).
 */
public interface RecommendationStrategy {

    /**
     * Recommend a list of books for the given patron.
     *
     * @param patron    the patron to recommend books for
     * @param allBooks  the full catalog to pick from
     * @param limit     maximum number of recommendations to return
     * @return          ordered list of recommended books (best first)
     */
    List<Book> recommend(Patron patron, List<Book> allBooks, int limit);
}
