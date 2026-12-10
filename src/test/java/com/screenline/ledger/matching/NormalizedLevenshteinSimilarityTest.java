package com.screenline.ledger.matching;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NormalizedLevenshteinSimilarityTest {

    private final NormalizedLevenshteinSimilarity similarity = new NormalizedLevenshteinSimilarity();

    @Test
    void exactNamesHaveSimilarityOne() {
        assertEquals(1.0, similarity.between("john smith", "john smith"));
    }

    @Test
    void oneEditInTenCharactersHasSimilarityPointNine() {
        assertEquals(0.9, similarity.between("john smith", "jon smith"), 0.000001);
    }

    @Test
    void rejectsEmptyNames() {
        assertThrows(IllegalArgumentException.class, () -> similarity.between("", "john smith"));
    }
}
