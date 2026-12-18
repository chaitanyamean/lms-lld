package com.library.repository;

import com.library.model.Reservation;

import java.util.*;
import java.util.stream.Collectors;

/**
 * In-memory implementation of {@link ReservationRepository}.
 */
public class InMemoryReservationRepository implements ReservationRepository {

    private final Map<String, Reservation> store = new LinkedHashMap<>(); // preserves insertion order

    @Override
    public void save(Reservation reservation) {
        store.put(reservation.getReservationId(), reservation);
    }

    @Override
    public Optional<Reservation> findById(String reservationId) {
        return Optional.ofNullable(store.get(reservationId));
    }

    @Override
    public List<Reservation> findPendingByIsbn(String isbn) {
        // LinkedHashMap preserves insertion order → natural FIFO for reservations
        return store.values().stream()
                .filter(r -> r.getIsbn().equals(isbn) && r.isPending())
                .collect(Collectors.toList());
    }

    @Override
    public List<Reservation> findByPatronId(String patronId) {
        return store.values().stream()
                .filter(r -> r.getPatronId().equals(patronId))
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsPendingReservation(String patronId, String isbn) {
        return store.values().stream()
                .anyMatch(r -> r.getPatronId().equals(patronId)
                        && r.getIsbn().equals(isbn)
                        && r.isPending());
    }
}
