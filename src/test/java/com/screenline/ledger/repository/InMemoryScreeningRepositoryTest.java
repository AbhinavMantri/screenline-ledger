package com.screenline.ledger.repository;

import com.screenline.ledger.model.ScreeningDecision;
import com.screenline.ledger.model.ScreeningRecord;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryScreeningRepositoryTest {

    @Test
    void returnsAtMostFiftyRecordsMostRecentFirst() {
        InMemoryScreeningRepository repository = new InMemoryScreeningRepository();
        for (int index = 1; index <= 51; index++) {
            repository.save(record(index));
        }

        List<ScreeningRecord> recent = repository.findRecent();

        assertEquals(50, recent.size());
        assertEquals(new UUID(0, 51), recent.getFirst().id());
        assertEquals(new UUID(0, 2), recent.getLast().id());
        assertTrue(repository.findById(new UUID(0, 1)).isPresent());
    }

    private static ScreeningRecord record(int index) {
        return new ScreeningRecord(
                new UUID(0, index),
                "synthetic counterparty " + index,
                ScreeningDecision.CLEAR,
                0.1,
                List.of("LOW_AMOUNT"),
                BigDecimal.ZERO,
                "USD",
                Instant.ofEpochSecond(index));
    }
}
