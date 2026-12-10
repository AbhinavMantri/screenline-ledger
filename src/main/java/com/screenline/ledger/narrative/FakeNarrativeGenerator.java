package com.screenline.ledger.narrative;

import com.screenline.ledger.model.ScreeningRecord;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class FakeNarrativeGenerator implements NarrativeGenerator {

    @Override
    public String summarize(ScreeningRecord record) {
        return String.format(Locale.ROOT,
                "Screening resulted in %s with a similarity score of %.2f and reason codes %s.",
                record.decision(),
                record.similarity(),
                String.join(", ", record.reasonCodes()));
    }
}
