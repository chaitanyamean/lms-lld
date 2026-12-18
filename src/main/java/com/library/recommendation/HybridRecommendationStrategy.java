package com.library.recommendation;

import com.library.model.Book;
import com.library.model.Patron;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Concrete Strategy — combines genre-based and author-based recommendations
 * by interleaving results from both strategies and de-duplicating.
 *
 * This demonstrates the Strategy pattern's composability: a strategy can itself
 * delegate to other strategies, assembling a richer algorithm from simpler ones.
 */
public class HybridRecommendationStrategy implements RecommendationStrategy {

    private final RecommendationStrategy genreStrategy  = new GenreBasedRecommendationStrategy();
    private final RecommendationStrategy authorStrategy = new AuthorBasedRecommendationStrategy();

    @Override
    public List<Book> recommend(Patron patron, List<Book> allBooks, int limit) {
        List<Book> fromGenre  = genreStrategy.recommend(patron, allBooks, limit);
        List<Book> fromAuthor = authorStrategy.recommend(patron, allBooks, limit);

        // Interleave genre + author results, preserving insertion order and removing duplicates
        Set<String> seen = new LinkedHashSet<>();
        List<Book> merged = new ArrayList<>();

        int maxLen = Math.max(fromGenre.size(), fromAuthor.size());
        for (int i = 0; i < maxLen && merged.size() < limit; i++) {
            if (i < fromGenre.size()) {
                Book b = fromGenre.get(i);
                if (seen.add(b.getIsbn())) merged.add(b);
            }
            if (merged.size() < limit && i < fromAuthor.size()) {
                Book b = fromAuthor.get(i);
                if (seen.add(b.getIsbn())) merged.add(b);
            }
        }

        return merged;
    }
}
