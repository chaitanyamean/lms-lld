package com.library.recommendation;

import com.library.exception.PatronNotFoundException;
import com.library.model.Book;
import com.library.model.Patron;
import com.library.repository.BookRepository;
import com.library.repository.PatronRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Service that generates book recommendations for a patron.
 *
 * Holds a {@link RecommendationStrategy} reference and delegates all
 * algorithm logic to it. The strategy can be swapped at runtime without
 * modifying this class (Open/Closed Principle).
 *
 * Usage:
 * <pre>
 *   RecommendationService svc = new RecommendationService(bookRepo, patronRepo,
 *       new GenreBasedRecommendationStrategy());
 *   List&lt;Book&gt; picks = svc.recommend(patronId, 5);
 *
 *   // Switch algorithm:
 *   svc.setStrategy(new HybridRecommendationStrategy());
 * </pre>
 */
public class RecommendationService {

    private static final Logger log = LoggerFactory.getLogger(RecommendationService.class);
    private static final int DEFAULT_LIMIT = 5;

    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private RecommendationStrategy strategy;

    public RecommendationService(BookRepository bookRepository,
                                 PatronRepository patronRepository,
                                 RecommendationStrategy strategy) {
        this.bookRepository  = bookRepository;
        this.patronRepository = patronRepository;
        this.strategy         = strategy;
    }

    /** Swap the recommendation algorithm at runtime without touching other code. */
    public void setStrategy(RecommendationStrategy strategy) {
        this.strategy = strategy;
        log.info("Recommendation strategy switched to: {}", strategy.getClass().getSimpleName());
    }

    /**
     * Generate up to {@code DEFAULT_LIMIT} recommendations for a patron.
     */
    public List<Book> recommend(String patronId) {
        return recommend(patronId, DEFAULT_LIMIT);
    }

    /**
     * Generate up to {@code limit} recommendations for a patron.
     *
     * @param patronId the patron requesting recommendations
     * @param limit    maximum number of books to suggest
     * @return         ordered list of recommended books
     */
    public List<Book> recommend(String patronId, int limit) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron not found: " + patronId));

        List<Book> allBooks = bookRepository.findAll();
        List<Book> results  = strategy.recommend(patron, allBooks, limit);

        log.info("RECOMMENDATIONS for patron '{}' using {} — {} book(s) suggested",
                patron.getName(), strategy.getClass().getSimpleName(), results.size());
        results.forEach(b -> log.debug("  → {}", b));

        return results;
    }
}
