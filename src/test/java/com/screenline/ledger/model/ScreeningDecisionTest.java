package com.screenline.ledger.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScreeningDecisionTest {

    @Test
    void appliesClearReviewAndBlockThresholds() {
        assertEquals(ScreeningDecision.CLEAR, ScreeningDecision.fromSimilarity(0.799999));
        assertEquals(ScreeningDecision.REVIEW, ScreeningDecision.fromSimilarity(0.80));
        assertEquals(ScreeningDecision.REVIEW, ScreeningDecision.fromSimilarity(0.919999));
        assertEquals(ScreeningDecision.BLOCK, ScreeningDecision.fromSimilarity(0.92));
    }
}
