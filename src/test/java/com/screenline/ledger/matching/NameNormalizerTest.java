package com.screenline.ledger.matching;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NameNormalizerTest {

    private final NameNormalizer normalizer = new NameNormalizer();

    @Test
    void trimsCollapsesWhitespaceLowercasesAndRemovesPunctuation() {
        assertEquals("asterion harbor holdings ltd",
                normalizer.normalize("  Asterion   Harbor Holdings, Ltd.  "));
    }

    @Test
    void returnsEmptyWhenNameContainsOnlyPunctuationAndWhitespace() {
        assertEquals("", normalizer.normalize("  --...  "));
    }
}
