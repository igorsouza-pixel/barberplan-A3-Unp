package com.barberplan;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Para o relógio na segunda-feira, 04/01/2027, às 09:10 em Fortaleza. */
@TestConfiguration(proxyBeanMethods = false)
public class RelogioParadoConfig {

    @Bean
    @Primary
    Clock relogioParado() {
        return Clock.fixed(Instant.parse("2027-01-04T12:10:00Z"), ZoneOffset.UTC);
    }
}
