package io.github.pwbinder.ornidex;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class CountyRepository {

    private final JdbcClient jdbc;

    CountyRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<County> findAll() {
        return jdbc.sql("""
                select code, name, state, center_latitude, center_longitude
                from county
                order by name, state
                """)
                .query(County.class)
                .list();
    }

    Optional<County> findByCode(String code) {
        return jdbc.sql("""
                select code, name, state, center_latitude, center_longitude
                from county
                where code = :code
                """)
                .param("code", code)
                .query(County.class)
                .optional();
    }

    /** Returns 0 when there is no row for that week. */
    int checklistCount(String code, int week) {
        return jdbc.sql("""
                select checklist_count
                from county_week
                where county_code = :code and week = :week
                """)
                .param("code", code)
                .param("week", week)
                .query(Integer.class)
                .optional()
                .orElse(0);
    }

    /** Birds reported at least once, most frequent first. */
    List<CountyBirds.Bird> findBirds(String code, int week, int checklistCount) {
        return jdbc.sql("""
                select s.id, s.common_name, s.scientific_name, scw.detection_count
                from species_county_week scw
                join species s on s.id = scw.species_id
                where scw.county_code = :code
                  and scw.week = :week
                  and scw.detection_count > 0
                order by scw.detection_count desc, s.taxonomic_order
                """)
                .param("code", code)
                .param("week", week)
                .query((rs, rowNum) -> {
                    Frequency frequency = Frequency.of(rs.getInt("detection_count"), checklistCount);
                    return new CountyBirds.Bird(rs.getString("id"), rs.getString("common_name"),
                            rs.getString("scientific_name"), frequency.percentage(), frequency.label(),
                            checklistCount);
                })
                .list();
    }
}
