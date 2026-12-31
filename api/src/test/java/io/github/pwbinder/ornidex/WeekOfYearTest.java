package io.github.pwbinder.ornidex;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WeekOfYearTest {

    @ParameterizedTest
    @CsvSource({
            "2027-01-01, 1",
            "2027-01-07, 1",
            "2027-01-08, 2",
            "2027-01-14, 2",
            "2027-01-15, 3",
            "2027-01-21, 3",
            "2027-01-22, 4",
            "2027-01-31, 4",
            "2027-02-01, 5",
            "2027-02-28, 8",
            "2028-02-29, 8",
            "2028-03-01, 9",
            "2027-12-21, 47",
            "2027-12-22, 48",
            "2027-12-31, 48"
    })
    void turnsDateIntoWeek(LocalDate date, int week) {
        assertThat(WeekOfYear.from(date)).isEqualTo(week);
    }
}
