package com.library.repository;

import com.library.model.BorrowRecord;

import java.util.*;
import java.util.stream.Collectors;

/**
 * In-memory implementation of {@link BorrowRecordRepository}.
 */
public class InMemoryBorrowRecordRepository implements BorrowRecordRepository {

    private final Map<String, BorrowRecord> store = new HashMap<>();

    @Override
    public void save(BorrowRecord record) {
        store.put(record.getRecordId(), record);
    }

    @Override
    public Optional<BorrowRecord> findById(String recordId) {
        return Optional.ofNullable(store.get(recordId));
    }

    @Override
    public List<BorrowRecord> findByPatronId(String patronId) {
        return store.values().stream()
                .filter(r -> r.getPatronId().equals(patronId))
                .collect(Collectors.toList());
    }

    @Override
    public List<BorrowRecord> findByCopyId(String copyId) {
        return store.values().stream()
                .filter(r -> r.getCopyId().equals(copyId))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<BorrowRecord> findActiveByCopyId(String copyId) {
        return store.values().stream()
                .filter(r -> r.getCopyId().equals(copyId) && r.isActive())
                .findFirst();
    }

    @Override
    public List<BorrowRecord> findAll() {
        return new ArrayList<>(store.values());
    }
}
