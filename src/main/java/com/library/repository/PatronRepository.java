package com.library.repository;

import com.library.model.Patron;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Patron (library member) operations.
 *
 * Services depend on this interface, not on a concrete storage class,
 * keeping the data layer swappable without touching business logic.
 */
public interface PatronRepository {

    /** Persist a new patron. Throws if patronId already exists. */
    void addPatron(Patron patron);

    /** Remove a patron by their ID. */
    boolean removePatron(String patronId);

    /** Persist updated patron details. */
    void updatePatron(Patron patron);

    /** Find a patron by their unique ID. */
    Optional<Patron> findById(String patronId);

    /** Find patrons whose name contains the given string (case-insensitive). */
    List<Patron> findByName(String name);

    /** Find a patron by exact email address. */
    Optional<Patron> findByEmail(String email);

    /** Return all registered patrons. */
    List<Patron> findAll();
}
