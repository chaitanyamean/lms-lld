package com.library.repository;

import com.library.model.Patron;

import java.util.*;
import java.util.stream.Collectors;

/**
 * In-memory implementation of {@link PatronRepository}.
 *
 * Stores patrons in a HashMap keyed by patronId for O(1) lookups.
 */
public class InMemoryPatronRepository implements PatronRepository {

    private final Map<String, Patron> store = new HashMap<>();

    @Override
    public void addPatron(Patron patron) {
        if (store.containsKey(patron.getPatronId())) {
            throw new IllegalArgumentException("Patron with ID " + patron.getPatronId() + " already exists.");
        }
        store.put(patron.getPatronId(), patron);
    }

    @Override
    public boolean removePatron(String patronId) {
        return store.remove(patronId) != null;
    }

    @Override
    public void updatePatron(Patron patron) {
        if (!store.containsKey(patron.getPatronId())) {
            throw new NoSuchElementException("Patron with ID " + patron.getPatronId() + " not found.");
        }
        store.put(patron.getPatronId(), patron);
    }

    @Override
    public Optional<Patron> findById(String patronId) {
        return Optional.ofNullable(store.get(patronId));
    }

    @Override
    public List<Patron> findByName(String name) {
        String lower = name.toLowerCase();
        return store.values().stream()
                .filter(p -> p.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Patron> findByEmail(String email) {
        return store.values().stream()
                .filter(p -> p.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public List<Patron> findAll() {
        return new ArrayList<>(store.values());
    }
}
