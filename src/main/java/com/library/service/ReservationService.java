package com.library.service;

import com.library.exception.LibraryException;
import com.library.exception.PatronNotFoundException;
import com.library.model.Patron;
import com.library.model.Reservation;
import com.library.observer.BookAvailabilityObserver;
import com.library.observer.BookAvailabilitySubject;
import com.library.repository.PatronRepository;
import com.library.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Manages book reservations and availability notifications.
 *
 * Implements {@link BookAvailabilitySubject} — when LendingService returns a book,
 * it calls {@link #onBookReturned(String, String)} which triggers the Observer
 * pipeline and notifies the first patron in the reservation queue.
 *
 * Also implements {@link LendingService.ReturnCallback} so it can be wired
 * into LendingService without a circular dependency.
 *
 * Design Patterns used here:
 *  - Observer (Subject side): manages observer lists per ISBN
 *  - Queue-based FIFO reservation handling
 */
public class ReservationService implements BookAvailabilitySubject, LendingService.ReturnCallback {

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository reservationRepository;
    private final PatronRepository patronRepository;

    // isbn → ordered list of observers (one per pending reservation, FIFO)
    private final Map<String, List<BookAvailabilityObserver>> observersByIsbn = new HashMap<>();

    public ReservationService(ReservationRepository reservationRepository,
                              PatronRepository patronRepository) {
        this.reservationRepository = reservationRepository;
        this.patronRepository      = patronRepository;
    }

    // ── Reserve ────────────────────────────────────────────────────────────────

    /**
     * Places a reservation for a patron on a specific ISBN.
     * Registers an observer so the patron is notified when a copy becomes available.
     *
     * @param patronId  the patron making the reservation
     * @param isbn      the book to reserve
     * @param observer  the notification channel (email, SMS, etc.)
     * @return          the created Reservation
     */
    public Reservation reserve(String patronId, String isbn, BookAvailabilityObserver observer) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron not found: " + patronId));

        if (reservationRepository.existsPendingReservation(patronId, isbn)) {
            throw new LibraryException("Patron " + patronId + " already has a pending reservation for ISBN " + isbn);
        }

        Reservation reservation = new Reservation(patronId, isbn);
        reservationRepository.save(reservation);
        registerObserver(isbn, observer);

        log.info("RESERVATION placed — patron: {}, isbn: {}, reservationId: {}",
                patronId, isbn, reservation.getReservationId());
        return reservation;
    }

    public void cancelReservation(String reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new LibraryException("Reservation not found: " + reservationId));
        reservation.cancel();
        log.info("RESERVATION cancelled: {}", reservationId);
    }

    public List<Reservation> getReservationsForPatron(String patronId) {
        return reservationRepository.findByPatronId(patronId);
    }

    public List<Reservation> getPendingReservationsForIsbn(String isbn) {
        return reservationRepository.findPendingByIsbn(isbn);
    }

    // ── LendingService.ReturnCallback implementation ───────────────────────────

    /**
     * Called by LendingService when a copy is returned.
     * Finds the first pending reservation for this ISBN and notifies the patron.
     */
    @Override
    public void onBookReturned(String isbn, String copyId) {
        List<Reservation> pending = reservationRepository.findPendingByIsbn(isbn);
        if (pending.isEmpty()) {
            log.debug("No pending reservations for ISBN {}", isbn);
            return;
        }

        // FIFO: notify the patron who reserved first
        Reservation first = pending.get(0);
        first.fulfil();

        log.info("RESERVATION fulfilled — reservationId: {}, patron: {}, isbn: {}",
                first.getReservationId(), first.getPatronId(), isbn);

        notifyObservers(isbn, first.getPatronId());
    }

    // ── BookAvailabilitySubject implementation ─────────────────────────────────

    @Override
    public void registerObserver(String isbn, BookAvailabilityObserver observer) {
        observersByIsbn.computeIfAbsent(isbn, k -> new ArrayList<>()).add(observer);
    }

    @Override
    public void removeObserver(String isbn, BookAvailabilityObserver observer) {
        List<BookAvailabilityObserver> list = observersByIsbn.get(isbn);
        if (list != null) list.remove(observer);
    }

    @Override
    public void notifyObservers(String isbn, String patronId) {
        List<BookAvailabilityObserver> observers = observersByIsbn.getOrDefault(isbn, List.of());
        if (observers.isEmpty()) {
            log.debug("No observers registered for ISBN {}", isbn);
            return;
        }
        // Notify and remove the first observer (the one who reserved first)
        BookAvailabilityObserver first = observers.remove(0);
        first.onBookAvailable(isbn, patronId);
    }
}
