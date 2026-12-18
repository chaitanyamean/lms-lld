package com.library.repository;

import com.library.model.Reservation;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Reservation operations.
 */
public interface ReservationRepository {

    void save(Reservation reservation);

    Optional<Reservation> findById(String reservationId);

    /** All pending reservations for a given ISBN, ordered by reservation date (FIFO). */
    List<Reservation> findPendingByIsbn(String isbn);

    /** All reservations (any status) placed by a patron. */
    List<Reservation> findByPatronId(String patronId);

    /** Whether a patron already has a pending reservation for a given ISBN. */
    boolean existsPendingReservation(String patronId, String isbn);
}
