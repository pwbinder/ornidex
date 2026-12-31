package io.github.pwbinder.ornidex;

import com.fasterxml.jackson.annotation.JsonValue;

/** How often a bird is reported. The cutoffs apply to the exact share, before rounding. */
enum FrequencyLabel {

    ABUNDANT("Abundant", 20),
    COMMON("Common", 5),
    UNCOMMON("Uncommon", 1),
    RARE("Rare", 0);

    private final String text;
    private final int minimumPercent;

    FrequencyLabel(String text, int minimumPercent) {
        this.text = text;
        this.minimumPercent = minimumPercent;
    }

    @JsonValue
    String text() {
        return text;
    }

    static FrequencyLabel of(int detectionCount, int checklistCount) {
        for (FrequencyLabel label : values()) {
            // Whole numbers, so results exactly on a cutoff are never affected by rounding.
            if (detectionCount * 100L >= (long) label.minimumPercent * checklistCount) {
                return label;
            }
        }
        throw new IllegalArgumentException("Counts must not be negative");
    }
}
