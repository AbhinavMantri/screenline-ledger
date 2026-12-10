package com.screenline.ledger.matching;

import org.springframework.stereotype.Component;

@Component
public class NormalizedLevenshteinSimilarity {

    public double between(String first, String second) {
        if (first == null || second == null || first.isEmpty() || second.isEmpty()) {
            throw new IllegalArgumentException("Names must be non-empty normalized strings");
        }

        int longestLength = Math.max(first.length(), second.length());
        int distance = levenshteinDistance(first, second);
        return 1.0 - (double) distance / longestLength;
    }

    private static int levenshteinDistance(String first, String second) {
        String shorter = first.length() <= second.length() ? first : second;
        String longer = first.length() <= second.length() ? second : first;
        int[] previous = new int[shorter.length() + 1];
        int[] current = new int[shorter.length() + 1];

        for (int column = 0; column <= shorter.length(); column++) {
            previous[column] = column;
        }

        for (int row = 1; row <= longer.length(); row++) {
            current[0] = row;
            for (int column = 1; column <= shorter.length(); column++) {
                int substitutionCost = longer.charAt(row - 1) == shorter.charAt(column - 1) ? 0 : 1;
                current[column] = Math.min(
                        Math.min(current[column - 1] + 1, previous[column] + 1),
                        previous[column - 1] + substitutionCost);
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }

        return previous[shorter.length()];
    }
}
