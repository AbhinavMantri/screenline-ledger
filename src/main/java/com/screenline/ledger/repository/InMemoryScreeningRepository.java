package com.screenline.ledger.repository;

import com.screenline.ledger.model.ScreeningRecord;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class InMemoryScreeningRepository {

    private static final int RECENT_LIMIT = 50;

    // ConcurrentHashMap keeps saves and lookups safe across screening requests.
    private final ConcurrentMap<UUID, ScreeningRecord> records = new ConcurrentHashMap<>();

    public void save(ScreeningRecord record) {
        records.put(record.id(), record);
    }

    public List<ScreeningRecord> findRecent() {
        // Sort at read time; the repository retains all records but exposes only the latest 50.
        return records.values().stream()
                .sorted(Comparator.comparing(ScreeningRecord::createdAt).reversed()
                        .thenComparing(ScreeningRecord::id))
                .limit(RECENT_LIMIT)
                .toList();
    }

    public Optional<ScreeningRecord> findById(UUID id) {
        return Optional.ofNullable(records.get(id));
    }
}
