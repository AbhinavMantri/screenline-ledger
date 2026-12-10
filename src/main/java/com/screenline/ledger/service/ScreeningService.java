package com.screenline.ledger.service;

import com.screenline.ledger.dto.ScreenRequest;
import com.screenline.ledger.dto.ScreenResponse;
import com.screenline.ledger.exception.InvalidScreeningRequestException;
import com.screenline.ledger.matching.NameNormalizer;
import com.screenline.ledger.matching.NormalizedLevenshteinSimilarity;
import com.screenline.ledger.model.AmountReasonCode;
import com.screenline.ledger.model.ScreeningDecision;
import com.screenline.ledger.model.WatchlistEntry;
import com.screenline.ledger.repository.WatchlistRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScreeningService {

    private final WatchlistRepository watchlistRepository;
    private final NameNormalizer nameNormalizer;
    private final NormalizedLevenshteinSimilarity similarityCalculator;

    public ScreeningService(
            WatchlistRepository watchlistRepository,
            NameNormalizer nameNormalizer,
            NormalizedLevenshteinSimilarity similarityCalculator) {
        this.watchlistRepository = watchlistRepository;
        this.nameNormalizer = nameNormalizer;
        this.similarityCalculator = similarityCalculator;
    }

    public ScreenResponse screen(ScreenRequest request) {
        String screenedName = nameNormalizer.normalize(request.name());
        if (screenedName.isEmpty()) {
            throw new InvalidScreeningRequestException("name must contain letters or digits");
        }

        Match bestMatch = null;
        for (WatchlistEntry entry : watchlistRepository.entries()) {
            double score = similarityCalculator.between(
                    screenedName, nameNormalizer.normalize(entry.name()));
            if (isBetterMatch(entry, score, bestMatch)) {
                bestMatch = new Match(entry, score);
            }
        }

        assert bestMatch != null;
        ScreeningDecision decision = ScreeningDecision.fromSimilarity(bestMatch.similarity());
        AmountReasonCode amountReasonCode = AmountReasonCode.from(request.amount());

        return new ScreenResponse(
                decision.name(),
                bestMatch.entry().id(),
                bestMatch.similarity(),
                List.of(amountReasonCode.name()),
                screenedName);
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
