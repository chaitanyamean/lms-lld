package com.library.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a patron's reservation for a specific book (by ISBN).
 *
 * When a copy of that ISBN becomes available, the ReservationService
 * uses the Observer pattern to notify the patron.
 */
public class Reservation {

    public enum ReservationStatus { PENDING, FULFILLED, CANCELLED }

    private final String reservationId;
    private final String patronId;
    private final String isbn;
    private final LocalDate reservationDate;
    private ReservationStatus status;

    public Reservation(String patronId, String isbn) {
        this.reservationId   = UUID.randomUUID().toString();
        this.patronId        = patronId;
        this.isbn            = isbn;
        this.reservationDate = LocalDate.now();
        this.status          = ReservationStatus.PENDING;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String             getReservationId()   { return reservationId; }
    public String             getPatronId()         { return patronId; }
    public String             getIsbn()             { return isbn; }
    public LocalDate          getReservationDate()  { return reservationDate; }
    public ReservationStatus  getStatus()           { return status; }

    public boolean isPending() { return status == ReservationStatus.PENDING; }

    // ── Status transitions ────────────────────────────────────────────────────

    public void fulfil()  { this.status = ReservationStatus.FULFILLED; }
    public void cancel()  { this.status = ReservationStatus.CANCELLED; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reservation r)) return false;
        return reservationId.equals(r.reservationId);
    }

    @Override
    public int hashCode() { return Objects.hash(reservationId); }

    @Override
    public String toString() {
        return String.format("Reservation{id='%s', patron='%s', isbn='%s', status=%s}",
                reservationId, patronId, isbn, status);
    }
}
