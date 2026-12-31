package io.github.pwbinder.ornidex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(webEnvironment = WebEnvironment.NONE)
@Import(TestcontainersConfig.class)
@Transactional
class DatabaseConstraintsTest {

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void addCountyWithChecklistsInWeek13Only() {
        jdbc.sql("insert into county values ('T-X', 'Xray', 'MO', 38.5, -90.5)").update();
        jdbc.sql("insert into species values ('t-crow', 'Test Crow', 'Corvus testus', 1)").update();
        jdbc.sql("insert into county_week values ('T-X', 13, 10)").update();
    }

    @Test
    void acceptsDetectionsForWeekWithChecklistTotal() {
        assertThat(insertDetections(13)).isEqualTo(1);
    }

    @Test
    void rejectsDetectionsForWeekWithoutChecklistTotal() {
        assertThatThrownBy(() -> insertDetections(14))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("species_county_week_county_week_fkey");
    }

    private int insertDetections(int week) {
        return jdbc.sql("""
                insert into species_county_week (species_id, county_code, week, detection_count)
                values ('t-crow', 'T-X', :week, 5)
                """)
                .param("week", week)
                .update();
    }
}
