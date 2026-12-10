package com.screenline.ledger.service;

import com.screenline.ledger.dto.ScreenRequest;
import com.screenline.ledger.dto.ScreenResponse;
import com.screenline.ledger.exception.InvalidScreeningRequestException;
import com.screenline.ledger.matching.NameNormalizer;
import com.screenline.ledger.matching.NormalizedLevenshteinSimilarity;
import com.screenline.ledger.model.WatchlistEntry;
import com.screenline.ledger.narrative.FakeNarrativeGenerator;
import com.screenline.ledger.repository.InMemoryScreeningRepository;
import com.screenline.ledger.repository.WatchlistRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ScreeningServiceTest {

    @Test
    void selectsHighestMatchAndUsesIdAsDeterministicTieBreaker() {
        ScreeningService service = service(List.of(
                new WatchlistEntry("WL-002", "Jon Smith", "SANCTIONS"),
                new WatchlistEntry("WL-001", "Jon Smith", "SANCTIONS")));

        ScreenResponse result = service.screen(new ScreenRequest("Jon Smith", new BigDecimal("1234.56"), "USD"));

        assertEquals("WL-001", result.bestMatchId());
        assertEquals("BLOCK", result.decision());
        assertEquals(1.0, result.similarity());
        assertEquals(List.of("MEDIUM_AMOUNT"), result.reasonCodes());
        assertEquals("jon smith", result.screenedName());
    }

    @Test
    void rejectsNamesThatNormalizeToEmpty() {
        ScreeningService service = service(List.of(
                new WatchlistEntry("WL-001", "Jon Smith", "SANCTIONS")));

        assertThrows(InvalidScreeningRequestException.class,
                () -> service.screen(new ScreenRequest("...", BigDecimal.ZERO, "USD")));
    }

    @Test
    void amountChangesReasonCodeButNotDecision() {
        ScreeningService service = service(List.of(
                new WatchlistEntry("WL-001", "Jon Smith", "SANCTIONS")));

        ScreenResponse lowAmount = service.screen(
                new ScreenRequest("Jon Smith", new BigDecimal("500"), "USD"));
        ScreenResponse highAmount = service.screen(
                new ScreenRequest("Jon Smith", new BigDecimal("15000"), "USD"));

        assertEquals("BLOCK", lowAmount.decision());
        assertEquals(lowAmount.decision(), highAmount.decision());
        assertEquals(List.of("LOW_AMOUNT"), lowAmount.reasonCodes());
        assertEquals(List.of("HIGH_AMOUNT"), highAmount.reasonCodes());
    }

    private static ScreeningService service(List<WatchlistEntry> entries) {
        WatchlistRepository watchlist = mock(WatchlistRepository.class);
        when(watchlist.entries()).thenReturn(entries);
        return new ScreeningService(
                watchlist,
                new InMemoryScreeningRepository(),
                new FakeNarrativeGenerator(),
                new NameNormalizer(),
                new NormalizedLevenshteinSimilarity());
    }
}
