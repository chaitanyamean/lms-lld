package com.library.observer;

/**
 * Observer interface for the reservation notification system.
 *
 * Any component interested in knowing when a specific book becomes available
 * implements this interface and registers with the {@link BookAvailabilitySubject}.
 *
 * Design Pattern: Observer (GoF)
 */
public interface BookAvailabilityObserver {

    /**
     * Called by the subject when a copy of the given ISBN becomes available.
     *
     * @param isbn      the ISBN of the book that is now available
     * @param patronId  the patron who had reserved it
     */
    void onBookAvailable(String isbn, String patronId);
}
