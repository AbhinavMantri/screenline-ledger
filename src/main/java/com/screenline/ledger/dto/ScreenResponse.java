package com.screenline.ledger.dto;

import java.util.List;

public record ScreenResponse(
        String decision,
        String bestMatchId,
        double similarity,
        List<String> reasonCodes,
        String screenedName) {
}
