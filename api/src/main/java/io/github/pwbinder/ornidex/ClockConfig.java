package io.github.pwbinder.ornidex;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ClockConfig {

    /** "Today" means today in St. Louis, wherever the server runs. */
    static final ZoneId ZONE = ZoneId.of("America/Chicago");

    @Bean
    Clock clock() {
        return Clock.system(ZONE);
    }
}
