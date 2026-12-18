package com.library.model;

import com.library.enums.Genre;

import java.util.*;

/**
 * Represents a library member (patron).
 *
 * Encapsulates personal information, borrowing history, and genre preferences.
 * Preferences are derived from borrowing history and used by the recommendation system.
 */
public class Patron {

    private final String patronId;
    private String name;
    private String email;
    private String phone;

    // full history of all borrow records (active + past)
    private final List<BorrowRecord> borrowHistory;

    // genre preference counts – updated each time a book is borrowed
    private final Map<Genre, Integer> genrePreferences;

    public Patron(String patronId, String name, String email, String phone) {
        if (patronId == null || patronId.isBlank()) throw new IllegalArgumentException("PatronId cannot be blank");
        if (name == null || name.isBlank())         throw new IllegalArgumentException("Name cannot be blank");
        if (email == null || email.isBlank())       throw new IllegalArgumentException("Email cannot be blank");

        this.patronId         = patronId;
        this.name             = name;
        this.email            = email;
        this.phone            = phone;
        this.borrowHistory    = new ArrayList<>();
        this.genrePreferences = new EnumMap<>(Genre.class);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getPatronId() { return patronId; }
    public String getName()     { return name; }
    public String getEmail()    { return email; }
    public String getPhone()    { return phone; }

    public List<BorrowRecord>   getBorrowHistory()    { return Collections.unmodifiableList(borrowHistory); }
    public Map<Genre, Integer>  getGenrePreferences() { return Collections.unmodifiableMap(genrePreferences); }

    // ── Updaters ──────────────────────────────────────────────────────────────

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be blank");
        this.name = name;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email cannot be blank");
        this.email = email;
    }

    public void setPhone(String phone) { this.phone = phone; }

    // ── Borrow history management ──────────────────────────────────────────────

    /**
     * Adds a borrow record and updates genre preference weight.
     */
    public void addBorrowRecord(BorrowRecord record, Genre genre) {
        borrowHistory.add(record);
        if (genre != null) {
            genrePreferences.merge(genre, 1, Integer::sum);
        }
    }

    /**
     * Returns only the currently active (not yet returned) borrow records.
     */
    public List<BorrowRecord> getActiveBorrows() {
        return borrowHistory.stream()
                .filter(BorrowRecord::isActive)
                .toList();
    }

    /**
     * Returns the patron's most preferred genre (highest borrow count).
     * Returns Optional.empty() if the patron has no history.
     */
    public Optional<Genre> getTopGenre() {
        return genrePreferences.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    // ── Equality based on patronId ────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patron p)) return false;
        return patronId.equals(p.patronId);
    }

    @Override
    public int hashCode() { return Objects.hash(patronId); }

    @Override
    public String toString() {
        return String.format("Patron{id='%s', name='%s', email='%s'}", patronId, name, email);
    }
}
