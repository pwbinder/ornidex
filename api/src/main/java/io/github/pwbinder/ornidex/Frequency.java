package io.github.pwbinder.ornidex;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** The share of checklists that include a bird, rounded to one decimal, and its label. */
record Frequency(BigDecimal percentage, FrequencyLabel label) {

    static Frequency of(int detectionCount, int checklistCount) {
        if (checklistCount <= 0) {
            throw new IllegalArgumentException("A frequency needs at least one checklist");
        }
        BigDecimal percentage = BigDecimal.valueOf(detectionCount * 100L)
                .divide(BigDecimal.valueOf(checklistCount), 1, RoundingMode.HALF_UP);
        return new Frequency(percentage, FrequencyLabel.of(detectionCount, checklistCount));
    }
}
