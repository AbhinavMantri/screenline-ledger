package com.screenline.ledger.matching;

import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class NameNormalizer {

    public String normalize(String name) {
        if (name == null) {
            return "";
        }

        return name.strip()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\p{P}", "")
                .replaceAll("\\s+", " ")
                .strip();
    }
}
