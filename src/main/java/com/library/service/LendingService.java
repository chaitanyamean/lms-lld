package com.library.service;

import com.library.enums.BookStatus;
import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.LibraryException;
import com.library.exception.PatronNotFoundException;
import com.library.model.BookCopy;
import com.library.model.BorrowRecord;
import com.library.model.Patron;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.PatronRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;

/**
 * Core lending service: manages book checkout and return transactions.
 *
 * Design decisions:
 *  - Checkout picks the first available copy of a given ISBN at a given branch.
 *  - On return, the ReservationService is notified (via a callback/interface)
 *    so it can fulfil any pending reservation — keeping LendingService decoupled
 *    from reservation concerns (Single Responsibility + Open/Closed).
 *  - Default lending period is 14 days.
 */
public class LendingService {

    private static final Logger log = LoggerFactory.getLogger(LendingService.class);
    private static final int DEFAULT_LENDING_DAYS = 14;

    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private final BorrowRecordRepository borrowRecordRepository;

    /**
     * Optional callback invoked after a book is returned.
     * Set by the application to wire in ReservationService without creating a
     * circular dependency between service classes.
     */
    private ReturnCallback returnCallback;

    public LendingService(BookRepository bookRepository,
                          PatronRepository patronRepository,
                          BorrowRecordRepository borrowRecordRepository) {
        this.bookRepository       = bookRepository;
        this.patronRepository     = patronRepository;
        this.borrowRecordRepository = borrowRecordRepository;
    }

    public void setReturnCallback(ReturnCallback callback) {
        this.returnCallback = callback;
    }

    // ── Checkout ───────────────────────────────────────────────────────────────

    /**
     * Checks out a book to a patron.
     *
     * @param patronId  the patron who wants to borrow
     * @param isbn      the ISBN of the desired book
     * @param branchId  the branch from which to borrow (must have an available copy)
     * @return          the created BorrowRecord
     */
    public BorrowRecord checkOut(String patronId, String isbn, String branchId) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron not found: " + patronId));

        // Find an available copy at the given branch
        BookCopy copy = bookRepository.findCopiesByBranch(branchId).stream()
                .filter(c -> c.getBook().getIsbn().equals(isbn) && c.isAvailable())
                .findFirst()
                .orElseThrow(() -> new BookNotAvailableException(
                        "No available copy of ISBN " + isbn + " at branch " + branchId));

        // Update copy status
        copy.setStatus(BookStatus.BORROWED);

        // Create and persist the borrow record
        LocalDate today   = LocalDate.now();
        LocalDate dueDate = today.plusDays(DEFAULT_LENDING_DAYS);
        BorrowRecord record = new BorrowRecord(patronId, copy, today, dueDate);
        borrowRecordRepository.save(record);

        // Update patron's borrow history and genre preferences
        patron.addBorrowRecord(record, copy.getBook().getGenre());

        log.info("CHECKOUT — patron: {}, copy: {}, due: {}", patronId, copy.getCopyId(), dueDate);
        return record;
    }

    // ── Return ─────────────────────────────────────────────────────────────────

    /**
     * Returns a borrowed copy back to the library.
     *
     * @param copyId  the unique ID of the physical copy being returned
     * @return        the updated BorrowRecord
     */
    public BorrowRecord returnBook(String copyId) {
        BookCopy copy = bookRepository.findCopyById(copyId)
                .orElseThrow(() -> new BookNotFoundException("BookCopy not found: " + copyId));

        BorrowRecord record = borrowRecordRepository.findActiveByCopyId(copyId)
                .orElseThrow(() -> new LibraryException("No active borrow record for copy: " + copyId));

        // Mark record as returned
        record.markReturned(LocalDate.now());

        // Mark copy as available again
        copy.setStatus(BookStatus.AVAILABLE);

        log.info("RETURN — copy: {}, isbn: {}, patron: {}",
                copyId, copy.getBook().getIsbn(), record.getPatronId());

        // Notify reservation system if wired up
        if (returnCallback != null) {
            returnCallback.onBookReturned(copy.getBook().getIsbn(), copyId);
        }

        return record;
    }

    // ── History queries ────────────────────────────────────────────────────────

    public List<BorrowRecord> getBorrowHistory(String patronId) {
        patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron not found: " + patronId));
        return borrowRecordRepository.findByPatronId(patronId);
    }

    public List<BorrowRecord> getActiveBorrows(String patronId) {
        return getBorrowHistory(patronId).stream()
                .filter(BorrowRecord::isActive)
                .toList();
    }

    // ── Inner callback interface ───────────────────────────────────────────────

    /**
     * Callback interface used to notify the ReservationService when a book
     * is returned, without creating a compile-time dependency from LendingService
     * on ReservationService.
     */
    @FunctionalInterface
    public interface ReturnCallback {
        void onBookReturned(String isbn, String copyId);
    }
}
