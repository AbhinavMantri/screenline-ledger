package com.screenline.ledger.model;

public enum ScreeningDecision {
    CLEAR,
    REVIEW,
    BLOCK;

    public static ScreeningDecision fromSimilarity(double similarity) {
        if (similarity >= 0.92) {
            return BLOCK;
        }
        if (similarity >= 0.80) {
            return REVIEW;
        }
        return CLEAR;
    }
}
