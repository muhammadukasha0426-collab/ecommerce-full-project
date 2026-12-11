package com.mehraab.ecommerce.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.auth")
public record AuthProperties(
        @Min(1) int maxFailedAttempts,
        @NotNull Duration lockoutDuration,
        @NotNull Duration activationTokenTtl,
        @NotNull Duration passwordResetTokenTtl,
        boolean requireVerifiedEmail,
        boolean logTokens) {
}
