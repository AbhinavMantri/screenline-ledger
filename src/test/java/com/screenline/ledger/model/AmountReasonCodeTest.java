package com.screenline.ledger.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AmountReasonCodeTest {

    @Test
    void mapsAmountsToTheirReasonCodeBands() {
        assertEquals(AmountReasonCode.LOW_AMOUNT, AmountReasonCode.from(new BigDecimal("999.99")));
        assertEquals(AmountReasonCode.MEDIUM_AMOUNT, AmountReasonCode.from(new BigDecimal("1000.00")));
        assertEquals(AmountReasonCode.MEDIUM_AMOUNT, AmountReasonCode.from(new BigDecimal("9999.99")));
        assertEquals(AmountReasonCode.HIGH_AMOUNT, AmountReasonCode.from(new BigDecimal("10000.00")));
    }
}
