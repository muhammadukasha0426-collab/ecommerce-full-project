package com.mehraab.ecommerce.config;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(
        List<String> allowedOrigins,
        List<String> allowedMethods,
        List<String> allowedHeaders,
        Duration maxAge) {

    public CorsProperties {
        allowedOrigins = allowedOrigins == null ? List.of() : allowedOrigins.stream().filter(s -> !s.isBlank()).toList();
        allowedMethods = allowedMethods == null ? List.of() : allowedMethods;
        allowedHeaders = allowedHeaders == null ? List.of() : allowedHeaders;
        maxAge = maxAge == null ? Duration.ofHours(1) : maxAge;
    }
}
