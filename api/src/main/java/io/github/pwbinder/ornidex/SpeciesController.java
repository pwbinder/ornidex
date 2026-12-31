package io.github.pwbinder.ornidex;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/species")
class SpeciesController {

    private final SpeciesRepository species;
    private final Clock clock;

    SpeciesController(SpeciesRepository species, Clock clock) {
        this.species = species;
        this.clock = clock;
    }

    @GetMapping
    List<Species> search(@RequestParam(defaultValue = "") String search) {
        // PostgreSQL text cannot contain NUL characters.
        return species.search(search.replace("\0", "").strip());
    }

    @GetMapping("/{id}/counties")
    SpeciesCounties counties(@PathVariable String id,
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate date) {
        Species found = species.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Species not found"));
        LocalDate day = date != null ? date : LocalDate.now(clock);
        int week = WeekOfYear.from(day);
        return new SpeciesCounties(found, day, week, species.findCounties(id, week));
    }
}
