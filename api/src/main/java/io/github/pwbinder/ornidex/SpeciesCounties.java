package io.github.pwbinder.ornidex;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Counties where one species is reported in one week. */
record SpeciesCounties(Species species, LocalDate date, int week, List<CountyResult> counties) {

    /** When a county has no checklists, {@code hasData} is false and the percentage and label are null. */
    record CountyResult(String code, String name, String state, boolean hasData,
            BigDecimal percentage, FrequencyLabel label, int checklistCount) {
    }
}
