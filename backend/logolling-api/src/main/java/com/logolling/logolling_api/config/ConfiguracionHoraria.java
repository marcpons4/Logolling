package com.logolling.logolling_api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ConfiguracionHoraria {
    @Bean
    Clock reloj(@Value("${logolling.zona-horaria}") String zona) {
        return Clock.system(ZoneId.of(zona));
    }
}
