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
@RequestMapping("/api/v1/counties")
class CountyController {

    private final CountyRepository counties;
    private final Clock clock;

    CountyController(CountyRepository counties, Clock clock) {
        this.counties = counties;
        this.clock = clock;
    }

    @GetMapping
    List<County> list() {
        return counties.findAll();
    }

    @GetMapping("/{code}/birds")
    CountyBirds birds(@PathVariable String code,
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate date) {
        County county = counties.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "County not found"));
        LocalDate day = date != null ? date : LocalDate.now(clock);
        int week = WeekOfYear.from(day);
        int checklistCount = counties.checklistCount(code, week);
        if (checklistCount == 0) {
            return new CountyBirds(county, day, week, false, 0, List.of());
        }
        return new CountyBirds(county, day, week, true, checklistCount,
                counties.findBirds(code, week, checklistCount));
    }
}
