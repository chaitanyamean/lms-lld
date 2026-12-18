package com.library.repository;

import com.library.model.BorrowRecord;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for BorrowRecord (lending transaction) operations.
 */
public interface BorrowRecordRepository {

    /** Persist a new borrow record. */
    void save(BorrowRecord record);

    /** Find a specific record by its ID. */
    Optional<BorrowRecord> findById(String recordId);

    /** Find all records for a specific patron. */
    List<BorrowRecord> findByPatronId(String patronId);

    /** Find all records for a specific copy. */
    List<BorrowRecord> findByCopyId(String copyId);

    /** Find the currently active (not yet returned) record for a copy. */
    Optional<BorrowRecord> findActiveByCopyId(String copyId);

    /** Return all borrow records. */
    List<BorrowRecord> findAll();
}
