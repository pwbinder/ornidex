package io.github.pwbinder.ornidex;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class SpeciesRepository {

    private final JdbcClient jdbc;

    SpeciesRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Matches any part of either name, ignoring case. Empty text matches every species. */
    List<Species> search(String text) {
        return jdbc.sql("""
                select id, common_name, scientific_name, taxonomic_order
                from species
                where strpos(lower(common_name), lower(:text)) > 0
                   or strpos(lower(scientific_name), lower(:text)) > 0
                order by taxonomic_order
                """)
                .param("text", text)
                .query(Species.class)
                .list();
    }

    Optional<Species> findById(String id) {
        return jdbc.sql("""
                select id, common_name, scientific_name, taxonomic_order
                from species
                where id = :id
                """)
                .param("id", id)
                .query(Species.class)
                .optional();
    }

    /**
     * Counties where the species was reported, most frequent first, followed by counties with no
     * checklists. Counties with checklists but no reports of the species are left out.
     */
    List<SpeciesCounties.CountyResult> findCounties(String id, int week) {
        return jdbc.sql("""
                select c.code, c.name, c.state,
                       coalesce(cw.checklist_count, 0) as checklist_count,
                       scw.detection_count
                from county c
                left join county_week cw
                       on cw.county_code = c.code and cw.week = :week
                left join species_county_week scw
                       on scw.county_code = c.code and scw.week = :week and scw.species_id = :id
                where coalesce(cw.checklist_count, 0) = 0
                   or scw.detection_count > 0
                order by scw.detection_count::numeric / nullif(cw.checklist_count, 0) desc nulls last,
                         c.name, c.state
                """)
                .param("id", id)
                .param("week", week)
                .query((rs, rowNum) -> {
                    String code = rs.getString("code");
                    String name = rs.getString("name");
                    String state = rs.getString("state");
                    int checklistCount = rs.getInt("checklist_count");
                    if (checklistCount == 0) {
                        return new SpeciesCounties.CountyResult(code, name, state, false, null, null, 0);
                    }
                    Frequency frequency = Frequency.of(rs.getInt("detection_count"), checklistCount);
                    return new SpeciesCounties.CountyResult(code, name, state, true,
                            frequency.percentage(), frequency.label(), checklistCount);
                })
                .list();
    }
}
