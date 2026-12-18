package com.library.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Concrete Observer – simulates sending an email notification to a patron
 * when a reserved book becomes available.
 *
 * In a real system this would call an email/SMS service. Here it logs the event,
 * which is sufficient to demonstrate the Observer contract.
 */
public class EmailNotificationObserver implements BookAvailabilityObserver {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationObserver.class);

    private final String patronEmail;

    public EmailNotificationObserver(String patronEmail) {
        this.patronEmail = patronEmail;
    }

    @Override
    public void onBookAvailable(String isbn, String patronId) {
        log.info("[EMAIL NOTIFICATION] To: {} | Patron: {} | Book (ISBN: {}) is now available for pickup.",
                patronEmail, patronId, isbn);
        // Real implementation: emailService.send(patronEmail, subject, body)
    }

    public String getPatronEmail() { return patronEmail; }
}
