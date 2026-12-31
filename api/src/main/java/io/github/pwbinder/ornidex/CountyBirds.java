package io.github.pwbinder.ornidex;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Birds reported in one county in one week. {@code hasData} is false when there are no checklists. */
record CountyBirds(County county, LocalDate date, int week, boolean hasData, int checklistCount, List<Bird> birds) {

    record Bird(String id, String commonName, String scientificName,
            BigDecimal percentage, FrequencyLabel label, int checklistCount) {
    }
}
