package com.library.branch;

import com.library.model.BookCopy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a single physical library branch.
 *
 * A branch holds a set of BookCopy instances. The actual copy objects live in
 * the shared BookRepository; this class provides branch-level metadata and a
 * convenience view of its inventory.
 */
public class LibraryBranch {

    private final String branchId;
    private String name;
    private String address;

    public LibraryBranch(String branchId, String name, String address) {
        if (branchId == null || branchId.isBlank()) throw new IllegalArgumentException("BranchId cannot be blank");
        if (name == null || name.isBlank())         throw new IllegalArgumentException("Branch name cannot be blank");
        this.branchId = branchId;
        this.name     = name;
        this.address  = address;
    }

    // ── Getters / Setters ──────────────────────────────────────────────────────

    public String getBranchId() { return branchId; }
    public String getName()     { return name; }
    public String getAddress()  { return address; }

    public void setName(String name)       { this.name = name; }
    public void setAddress(String address) { this.address = address; }

    // ── Equality on branchId ───────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LibraryBranch b)) return false;
        return branchId.equals(b.branchId);
    }

    @Override
    public int hashCode() { return Objects.hash(branchId); }

    @Override
    public String toString() {
        return String.format("LibraryBranch{id='%s', name='%s', address='%s'}", branchId, name, address);
    }
}
