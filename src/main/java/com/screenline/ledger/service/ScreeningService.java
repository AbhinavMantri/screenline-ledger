package com.screenline.ledger.service;

import com.screenline.ledger.dto.ScreeningDetailResponse;
import com.screenline.ledger.dto.ScreenRequest;
import com.screenline.ledger.dto.ScreenResponse;
import com.screenline.ledger.exception.InvalidScreeningRequestException;
import com.screenline.ledger.exception.ScreeningNotFoundException;
import com.screenline.ledger.matching.NameNormalizer;
import com.screenline.ledger.matching.NormalizedLevenshteinSimilarity;
import com.screenline.ledger.model.AmountReasonCode;
import com.screenline.ledger.model.ScreeningDecision;
import com.screenline.ledger.model.ScreeningRecord;
import com.screenline.ledger.model.WatchlistEntry;
import com.screenline.ledger.narrative.NarrativeGenerator;
import com.screenline.ledger.repository.InMemoryScreeningRepository;
import com.screenline.ledger.repository.WatchlistRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ScreeningService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScreeningService.class);

    private final WatchlistRepository watchlistRepository;
    private final InMemoryScreeningRepository screeningRepository;
    private final NarrativeGenerator narrativeGenerator;
    private final NameNormalizer nameNormalizer;
    private final NormalizedLevenshteinSimilarity similarityCalculator;

    public ScreeningService(
            WatchlistRepository watchlistRepository,
            InMemoryScreeningRepository screeningRepository,
            NarrativeGenerator narrativeGenerator,
            NameNormalizer nameNormalizer,
            NormalizedLevenshteinSimilarity similarityCalculator) {
        this.watchlistRepository = watchlistRepository;
        this.screeningRepository = screeningRepository;
        this.narrativeGenerator = narrativeGenerator;
        this.nameNormalizer = nameNormalizer;
        this.similarityCalculator = similarityCalculator;
    }

    public ScreenResponse screen(ScreenRequest request) {
        // Normalize once so the same form is used for comparison, response, and audit.
        String screenedName = nameNormalizer.normalize(request.name());
        if (screenedName.isEmpty()) {
            throw new InvalidScreeningRequestException("name must contain letters or digits");
        }

        // Compare against every watchlist entry and keep the strongest match.
        Match bestMatch = null;
        for (WatchlistEntry entry : watchlistRepository.entries()) {
            double score = similarityCalculator.between(
                    screenedName, nameNormalizer.normalize(entry.name()));
            if (isBetterMatch(entry, score, bestMatch)) {
                bestMatch = new Match(entry, score);
            }
        }

        assert bestMatch != null;
        // Similarity determines the decision; amount contributes a separate reason code.
        ScreeningDecision decision = ScreeningDecision.fromSimilarity(bestMatch.similarity());
        AmountReasonCode amountReasonCode = AmountReasonCode.from(request.amount());
        List<String> reasonCodes = List.of(amountReasonCode.name());

        // Save each decision before returning it so it is available in audit history.
        ScreeningRecord record = new ScreeningRecord(
                UUID.randomUUID(),
                screenedName,
                decision,
                bestMatch.similarity(),
                reasonCodes,
                request.amount(),
                request.currency(),
                Instant.now());
        screeningRepository.save(record);

        // Keep logs free of counterparty names.
        LOGGER.info("Screening completed id={} decision={}", record.id(), record.decision());

        String bestMatchId = decision == ScreeningDecision.CLEAR
                ? null
                : bestMatch.entry().id();

        return new ScreenResponse(
                decision.name(),
                bestMatchId,
                BigDecimal.valueOf(bestMatch.similarity())
                        .setScale(2, RoundingMode.HALF_UP)
                        .doubleValue(),
                reasonCodes,
                screenedName);
    }

    public List<ScreeningRecord> recentScreenings() {
        return screeningRepository.findRecent();
    }

    public ScreeningDetailResponse screeningById(UUID id) {
        ScreeningRecord record = screeningRepository.findById(id)
                .orElseThrow(() -> new ScreeningNotFoundException(id));
        // Build the narrative from the saved decision; it is not part of the audit record.
        String narrative = narrativeGenerator.summarize(record);

        return new ScreeningDetailResponse(
                record.id(),
                record.screenedName(),
                record.decision(),
                record.similarity(),
                record.reasonCodes(),
                record.amount(),
                record.currency(),
                record.createdAt(),
                narrative);
    }

    private static boolean isBetterMatch(WatchlistEntry entry, double score, Match currentBest) {
        return currentBest == null
                || score > currentBest.similarity()
                || (Double.compare(score, currentBest.similarity()) == 0
                && entry.id().compareTo(currentBest.entry().id()) < 0);
    }

    private record Match(WatchlistEntry entry, double similarity) {
    }
}
