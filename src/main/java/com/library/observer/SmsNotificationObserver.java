package com.library.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Concrete Observer – simulates sending an SMS notification to a patron
 * when a reserved book becomes available.
 *
 * Demonstrates polymorphism: both EmailNotificationObserver and this class
 * implement BookAvailabilityObserver, and callers never need to know the
 * concrete type being used.
 */
public class SmsNotificationObserver implements BookAvailabilityObserver {

    private static final Logger log = LoggerFactory.getLogger(SmsNotificationObserver.class);

    private final String patronPhone;

    public SmsNotificationObserver(String patronPhone) {
        this.patronPhone = patronPhone;
    }

    @Override
    public void onBookAvailable(String isbn, String patronId) {
        log.info("[SMS NOTIFICATION] To: {} | Patron: {} | Book (ISBN: {}) is now available for pickup.",
                patronPhone, patronId, isbn);
        // Real implementation: smsService.send(patronPhone, message)
    }

    public String getPatronPhone() { return patronPhone; }
}
