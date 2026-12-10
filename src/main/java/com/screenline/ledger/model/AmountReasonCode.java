package com.screenline.ledger.model;

import java.math.BigDecimal;

public enum AmountReasonCode {
    LOW_AMOUNT,
    MEDIUM_AMOUNT,
    HIGH_AMOUNT;

    private static final BigDecimal MEDIUM_AMOUNT_MINIMUM = new BigDecimal("1000");
    private static final BigDecimal HIGH_AMOUNT_MINIMUM = new BigDecimal("10000");

    public static AmountReasonCode from(BigDecimal amount) {
        if (amount.compareTo(MEDIUM_AMOUNT_MINIMUM) < 0) {
            return LOW_AMOUNT;
        }
        if (amount.compareTo(HIGH_AMOUNT_MINIMUM) < 0) {
            return MEDIUM_AMOUNT;
        }
        return HIGH_AMOUNT;
    }
}
