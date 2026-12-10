package com.screenline.ledger.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ScreeningRecord(
        UUID id,
        String screenedName,
        ScreeningDecision decision,
        double similarity,
        List<String> reasonCodes,
        BigDecimal amount,
        String currency,
        Instant createdAt) {

    public ScreeningRecord {
        reasonCodes = List.copyOf(reasonCodes);
    }
}
