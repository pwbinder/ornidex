package io.github.pwbinder.ornidex;

import java.time.Clock;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import({TestcontainersConfig.class, ApiTest.FixedClock.class})
@Sql(scripts = "/test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
class ApiTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClock {

        /** April 7 in Chicago (week 13), but already April 8 in UTC (week 14). */
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2027-04-08T03:00:00Z"), ClockConfig.ZONE);
        }
    }

    @Autowired
    RestTestClient client;

    @Test
    void listsCounties() {
        getOk("/api/v1/counties")
                .jsonPath("$.length()").isEqualTo(5)
                .jsonPath("$[0].code").isEqualTo("T-A")
                .jsonPath("$[0].name").isEqualTo("Alpha")
                .jsonPath("$[0].state").isEqualTo("MO")
                .jsonPath("$[0].centerLatitude").isEqualTo(38.5)
                .jsonPath("$[0].centerLongitude").isEqualTo(-90.5);
    }

    @Test
    void searchesCommonNamesIgnoringCase() {
        getOk("/api/v1/species?search=hAw")
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].id").isEqualTo("t-hawk");
    }

    @Test
    void searchesScientificNames() {
        getOk("/api/v1/species?search=troglo")
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].id").isEqualTo("t-wren");
    }

    @Test
    void searchTreatsWildcardsAsText() {
        getOk("/api/v1/species?search=_").jsonPath("$.length()").isEqualTo(0);
    }

    @Test
    void searchIgnoresNulCharacters() {
        client.get().uri("/api/v1/species?search={text}", "ha\0wk").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$[0].id").isEqualTo("t-hawk");
    }

    @Test
    void searchWithoutTextReturnsAllSpeciesInTaxonomicOrder() {
        getOk("/api/v1/species")
                .jsonPath("$.length()").isEqualTo(5)
                .jsonPath("$[0].id").isEqualTo("t-duck")
                .jsonPath("$[4].id").isEqualTo("t-gull");
    }

    @Test
    void listsBirdsInCountyMostFrequentFirst() {
        getOk("/api/v1/counties/T-A/birds?date=2027-04-01")
                .jsonPath("$.county.code").isEqualTo("T-A")
                .jsonPath("$.date").isEqualTo("2027-04-01")
                .jsonPath("$.week").isEqualTo(13)
                .jsonPath("$.hasData").isEqualTo(true)
                .jsonPath("$.checklistCount").isEqualTo(200)
                // The gull was never detected, so it is left out.
                .jsonPath("$.birds.length()").isEqualTo(4)
                .jsonPath("$.birds[0].id").isEqualTo("t-finch")
                .jsonPath("$.birds[0].percentage").isEqualTo(75.0)
                .jsonPath("$.birds[0].label").isEqualTo("Abundant")
                .jsonPath("$.birds[0].checklistCount").isEqualTo(200)
                // A tie at 5% is ordered by taxonomic order.
                .jsonPath("$.birds[1].id").isEqualTo("t-duck")
                .jsonPath("$.birds[1].label").isEqualTo("Common")
                .jsonPath("$.birds[2].id").isEqualTo("t-hawk")
                .jsonPath("$.birds[3].id").isEqualTo("t-wren")
                .jsonPath("$.birds[3].percentage").isEqualTo(0.5)
                .jsonPath("$.birds[3].label").isEqualTo("Rare");
    }

    @Test
    void ignoresTheYear() {
        getOk("/api/v1/counties/T-A/birds?date=1999-04-07")
                .jsonPath("$.week").isEqualTo(13)
                .jsonPath("$.birds.length()").isEqualTo(4);
    }

    @ParameterizedTest
    @ValueSource(strings = {"T-C", "T-D"})
    void saysWhenCountyHasNoChecklists(String code) {
        getOk("/api/v1/counties/" + code + "/birds?date=2027-04-01")
                .jsonPath("$.hasData").isEqualTo(false)
                .jsonPath("$.checklistCount").isEqualTo(0)
                .jsonPath("$.birds.length()").isEqualTo(0);
    }

    @Test
    void listsCountiesForSpeciesWithNoDataCountiesLast() {
        getOk("/api/v1/species/t-finch/counties?date=2027-04-01")
                .jsonPath("$.species.id").isEqualTo("t-finch")
                .jsonPath("$.week").isEqualTo(13)
                // Echo has checklists but no finches, so it is left out.
                .jsonPath("$.counties.length()").isEqualTo(4)
                // Bravo has fewer detections than Alpha, but a higher percentage.
                .jsonPath("$.counties[0].code").isEqualTo("T-B")
                .jsonPath("$.counties[0].hasData").isEqualTo(true)
                .jsonPath("$.counties[0].percentage").isEqualTo(90.0)
                .jsonPath("$.counties[0].label").isEqualTo("Abundant")
                .jsonPath("$.counties[0].checklistCount").isEqualTo(10)
                .jsonPath("$.counties[1].code").isEqualTo("T-A")
                .jsonPath("$.counties[1].percentage").isEqualTo(75.0)
                .jsonPath("$.counties[2].code").isEqualTo("T-C")
                .jsonPath("$.counties[2].hasData").isEqualTo(false)
                .jsonPath("$.counties[2].percentage").isEqualTo(null)
                .jsonPath("$.counties[2].label").isEqualTo(null)
                .jsonPath("$.counties[2].checklistCount").isEqualTo(0)
                .jsonPath("$.counties[3].code").isEqualTo("T-D")
                .jsonPath("$.counties[3].hasData").isEqualTo(false);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/v1/counties/T-A/birds", "/api/v1/species/t-finch/counties"})
    void missingDateMeansTodayInChicago(String path) {
        getOk(path)
                .jsonPath("$.date").isEqualTo("2027-04-07")
                .jsonPath("$.week").isEqualTo(13);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/v1/counties/nowhere/birds", "/api/v1/species/nothing/counties"})
    void unknownCountyOrSpeciesIsNotFound(String path) {
        client.get().uri(path).exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/v1/counties/T-A/birds?date=tomorrow",
            "/api/v1/counties/T-A/birds?date=2027-02-29",
            "/api/v1/species/t-finch/counties?date=04/20/2027",
            "/api/v1/species/t-finch/counties?date=2027-13-01"
    })
    void invalidDateIsBadRequest(String path) {
        client.get().uri(path).exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    void healthCheckIsUp() {
        getOk("/actuator/health").jsonPath("$.status").isEqualTo("UP");
    }

    private RestTestClient.BodyContentSpec getOk(String path) {
        return client.get().uri(path).exchange().expectStatus().isOk().expectBody();
    }
}
