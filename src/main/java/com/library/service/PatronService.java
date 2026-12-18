package com.library.service;

import com.library.exception.PatronNotFoundException;
import com.library.model.Patron;
import com.library.repository.PatronRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

/**
 * Handles patron (library member) registration and profile management.
 *
 * Single Responsibility: patron CRUD only — borrowing is in {@link LendingService}.
 */
public class PatronService {

    private static final Logger log = LoggerFactory.getLogger(PatronService.class);

    private final PatronRepository patronRepository;

    public PatronService(PatronRepository patronRepository) {
        this.patronRepository = patronRepository;
    }

    // ── Registration ───────────────────────────────────────────────────────────

    /**
     * Creates and registers a new patron with an auto-generated ID.
     */
    public Patron registerPatron(String name, String email, String phone) {
        String id = UUID.randomUUID().toString();
        Patron patron = new Patron(id, name, email, phone);
        patronRepository.addPatron(patron);
        log.info("Patron registered: {}", patron);
        return patron;
    }

    public void updatePatron(Patron patron) {
        patronRepository.updatePatron(patron);
        log.info("Patron updated: {}", patron);
    }

    public boolean removePatron(String patronId) {
        boolean removed = patronRepository.removePatron(patronId);
        if (removed) log.info("Patron removed: {}", patronId);
        else log.warn("Remove failed — patron not found: {}", patronId);
        return removed;
    }

    // ── Lookup ─────────────────────────────────────────────────────────────────

    public Patron findById(String patronId) {
        return patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron not found: " + patronId));
    }

    public List<Patron> findByName(String name) {
        return patronRepository.findByName(name);
    }

    public Patron findByEmail(String email) {
        return patronRepository.findByEmail(email)
                .orElseThrow(() -> new PatronNotFoundException("Patron not found with email: " + email));
    }

    public List<Patron> findAllPatrons() {
        return patronRepository.findAll();
    }
}
