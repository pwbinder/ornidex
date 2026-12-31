package io.github.pwbinder.ornidex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FrequencyTest {

    @ParameterizedTest
    @CsvSource({
            "10000, 10000, ABUNDANT",
            "2000,  10000, ABUNDANT",
            "1999,  10000, COMMON",
            "500,   10000, COMMON",
            "499,   10000, UNCOMMON",
            "100,   10000, UNCOMMON",
            "99,    10000, RARE",
            "1,     10000, RARE"
    })
    void labelsUseTheCutoffs(int detections, int checklists, FrequencyLabel label) {
        assertThat(FrequencyLabel.of(detections, checklists)).isEqualTo(label);
    }

    @Test
    void labelUsesTheExactShareAndPercentageIsRounded() {
        Frequency frequency = Frequency.of(496, 10000);

        assertThat(frequency.percentage()).isEqualTo(new BigDecimal("5.0"));
        assertThat(frequency.label()).isEqualTo(FrequencyLabel.UNCOMMON);
    }

    @Test
    void rejectsZeroChecklists() {
        assertThatThrownBy(() -> Frequency.of(0, 0)).isInstanceOf(IllegalArgumentException.class);
    }
}
