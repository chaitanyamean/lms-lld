package com.library.model;

import com.library.enums.BookStatus;

import java.util.Objects;
import java.util.UUID;

/**
 * Represents a physical copy of a {@link Book} held at a specific library branch.
 *
 * Design rationale: separating the logical Book (catalog entry) from the
 * physical BookCopy allows the same title to exist as multiple copies across
 * multiple branches, each with its own status lifecycle.
 */
public class BookCopy {

    private final String copyId;      // unique per physical copy
    private final Book book;          // logical book this copy belongs to
    private BookStatus status;
    private String branchId;          // which branch currently holds this copy

    public BookCopy(Book book, String branchId) {
        if (book == null)     throw new IllegalArgumentException("Book cannot be null");
        if (branchId == null) throw new IllegalArgumentException("BranchId cannot be null");

        this.copyId   = UUID.randomUUID().toString();
        this.book     = book;
        this.status   = BookStatus.AVAILABLE;
        this.branchId = branchId;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getCopyId()   { return copyId; }
    public Book   getBook()     { return book; }
    public BookStatus getStatus() { return status; }
    public String getBranchId() { return branchId; }

    // ── Status transitions ────────────────────────────────────────────────────

    public void setStatus(BookStatus status) { this.status = status; }
    public void setBranchId(String branchId) { this.branchId = branchId; }

    public boolean isAvailable() { return status == BookStatus.AVAILABLE; }

    // ── Equality based on copyId ──────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookCopy copy)) return false;
        return copyId.equals(copy.copyId);
    }

    @Override
    public int hashCode() { return Objects.hash(copyId); }

    @Override
    public String toString() {
        return String.format("BookCopy{copyId='%s', isbn='%s', title='%s', status=%s, branch='%s'}",
                copyId, book.getIsbn(), book.getTitle(), status, branchId);
    }
}
