package com.library.observer;

/**
 * Subject interface for the Observer pattern.
 *
 * Implemented by any class that tracks book availability and needs to
 * broadcast notifications to registered observers (e.g., ReservationService).
 */
public interface BookAvailabilitySubject {

    /**
     * Register an observer to be notified when a book becomes available.
     *
     * @param isbn     the ISBN to watch
     * @param observer the observer to notify
     */
    void registerObserver(String isbn, BookAvailabilityObserver observer);

    /**
     * Remove an observer from the notification list for a given ISBN.
     *
     * @param isbn     the ISBN being watched
     * @param observer the observer to remove
     */
    void removeObserver(String isbn, BookAvailabilityObserver observer);

    /**
     * Notify all observers registered for a given ISBN that a copy is available.
     *
     * @param isbn     the ISBN that just became available
     * @param patronId the patron who reserved it (first in queue)
     */
    void notifyObservers(String isbn, String patronId);
}
