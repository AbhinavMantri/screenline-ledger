package com.screenline.ledger.narrative;

import com.screenline.ledger.model.ScreeningDecision;
import com.screenline.ledger.model.ScreeningRecord;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FakeNarrativeGeneratorTest {

    private final FakeNarrativeGenerator generator = new FakeNarrativeGenerator();

    @Test
    void producesTheSameSentenceFromDecisionSimilarityAndReasonCodes() {
        ScreeningRecord first = record("Original Counterparty", new BigDecimal("100"));
        ScreeningRecord second = record("Different Counterparty", new BigDecimal("9000"));

        String expected = "Screening resulted in REVIEW with a similarity score of 0.86 and reason codes MEDIUM_AMOUNT.";
        assertEquals(expected, generator.summarize(first));
        assertEquals(expected, generator.summarize(second));
    }

    private static ScreeningRecord record(String name, BigDecimal amount) {
        return new ScreeningRecord(
                UUID.randomUUID(),
                name,
                ScreeningDecision.REVIEW,
                0.857142857,
                List.of("MEDIUM_AMOUNT"),
                amount,
                "USD",
                Instant.now());
    }
}
