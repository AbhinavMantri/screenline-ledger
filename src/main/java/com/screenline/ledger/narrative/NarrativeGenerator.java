package com.screenline.ledger.narrative;

import com.screenline.ledger.model.ScreeningRecord;

public interface NarrativeGenerator {

    String summarize(ScreeningRecord record);
}
