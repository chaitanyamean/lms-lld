package com.library.branch;

import com.library.enums.BookStatus;
import com.library.exception.BookNotFoundException;
import com.library.exception.LibraryException;
import com.library.model.BookCopy;
import com.library.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Top-level multi-branch library system.
 *
 * Responsibilities:
 *  - Register and manage library branches.
 *  - Transfer a BookCopy from one branch to another.
 *  - Provide a system-wide inventory view.
 *
 * Acts as the entry point / façade for branch-related operations.
 * Individual service classes (CatalogService, LendingService, etc.) are
 * composed inside this class so callers have a single object to interact with
 * in the demo — without coupling every service to every other (Law of Demeter).
 */
public class LibrarySystem {

    private static final Logger log = LoggerFactory.getLogger(LibrarySystem.class);

    private final Map<String, LibraryBranch> branches = new LinkedHashMap<>();
    private final BookRepository bookRepository;

    public LibrarySystem(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // ── Branch management ──────────────────────────────────────────────────────

    public LibraryBranch addBranch(String branchId, String name, String address) {
        if (branches.containsKey(branchId)) {
            throw new LibraryException("Branch already exists: " + branchId);
        }
        LibraryBranch branch = new LibraryBranch(branchId, name, address);
        branches.put(branchId, branch);
        log.info("Branch added: {}", branch);
        return branch;
    }

    public Optional<LibraryBranch> findBranch(String branchId) {
        return Optional.ofNullable(branches.get(branchId));
    }

    public List<LibraryBranch> getAllBranches() {
        return new ArrayList<>(branches.values());
    }

    public boolean removeBranch(String branchId) {
        boolean removed = branches.remove(branchId) != null;
        if (removed) log.info("Branch removed: {}", branchId);
        return removed;
    }

    // ── Book transfer between branches ─────────────────────────────────────────

    /**
     * Transfers a physical BookCopy from its current branch to a target branch.
     *
     * Rules:
     *  - Only AVAILABLE copies can be transferred (not borrowed or reserved).
     *  - Both source and target branches must be registered in this system.
     *
     * @param copyId         the unique ID of the copy to transfer
     * @param targetBranchId the destination branch
     */
    public void transferCopy(String copyId, String targetBranchId) {
        BookCopy copy = bookRepository.findCopyById(copyId)
                .orElseThrow(() -> new BookNotFoundException("BookCopy not found: " + copyId));

        if (!branches.containsKey(copy.getBranchId())) {
            throw new LibraryException("Source branch not registered: " + copy.getBranchId());
        }
        if (!branches.containsKey(targetBranchId)) {
            throw new LibraryException("Target branch not registered: " + targetBranchId);
        }
        if (copy.getBranchId().equals(targetBranchId)) {
            throw new LibraryException("Copy is already at branch: " + targetBranchId);
        }
        if (copy.getStatus() != BookStatus.AVAILABLE) {
            throw new LibraryException(
                    "Only AVAILABLE copies can be transferred. Current status: " + copy.getStatus());
        }

        String fromBranch = copy.getBranchId();
        copy.setStatus(BookStatus.TRANSFERRED);   // in-transit marker
        copy.setBranchId(targetBranchId);
        copy.setStatus(BookStatus.AVAILABLE);      // ready at new branch

        log.info("TRANSFER — copy: {}, isbn: '{}', from: {} → to: {}",
                copyId, copy.getBook().getIsbn(), fromBranch, targetBranchId);
    }

    // ── Inventory view ─────────────────────────────────────────────────────────

    /**
     * Returns all copies across all branches for a given ISBN.
     */
    public List<BookCopy> getSystemWideCopies(String isbn) {
        return bookRepository.findCopiesByIsbn(isbn);
    }

    /**
     * Returns all copies held at a specific branch.
     */
    public List<BookCopy> getCopiesAtBranch(String branchId) {
        return bookRepository.findCopiesByBranch(branchId);
    }
}
