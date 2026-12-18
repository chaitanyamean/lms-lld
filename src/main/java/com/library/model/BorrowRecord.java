package com.library.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable record of a single checkout transaction.
 * Tracks who borrowed which copy, when, and when it was returned.
 *
 * returnDate is null while the book is still borrowed.
 */
public class BorrowRecord {

    private final String recordId;
    private final String patronId;
    private final String copyId;
    private final String isbn;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;      // set when book is returned

    public BorrowRecord(String patronId, BookCopy copy, LocalDate borrowDate, LocalDate dueDate) {
        this.recordId   = UUID.randomUUID().toString();
        this.patronId   = patronId;
        this.copyId     = copy.getCopyId();
        this.isbn       = copy.getBook().getIsbn();
        this.borrowDate = borrowDate;
        this.dueDate    = dueDate;
        this.returnDate = null;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String    getRecordId()   { return recordId; }
    public String    getPatronId()   { return patronId; }
    public String    getCopyId()     { return copyId; }
    public String    getIsbn()       { return isbn; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate()    { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    public boolean isActive() { return returnDate == null; }

    // ── Return action ──────────────────────────────────────────────────────────

    public void markReturned(LocalDate returnDate) {
        if (this.returnDate != null) throw new IllegalStateException("Book already returned");
        this.returnDate = returnDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BorrowRecord r)) return false;
        return recordId.equals(r.recordId);
    }

    @Override
    public int hashCode() { return Objects.hash(recordId); }

    @Override
    public String toString() {
        return String.format(
                "BorrowRecord{id='%s', patronId='%s', isbn='%s', borrow=%s, due=%s, return=%s}",
                recordId, patronId, isbn, borrowDate, dueDate,
                returnDate != null ? returnDate : "not yet returned");
    }
}
