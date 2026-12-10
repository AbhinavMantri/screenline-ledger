package com.screenline.ledger.dto;

import com.screenline.ledger.model.ScreeningDecision;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ScreeningDetailResponse(
        UUID id,
        String screenedName,
        ScreeningDecision decision,
        double similarity,
        List<String> reasonCodes,
        BigDecimal amount,
        String currency,
        Instant createdAt,
        String narrative) {

    public ScreeningDetailResponse {
        reasonCodes = List.copyOf(reasonCodes);
    }
}
