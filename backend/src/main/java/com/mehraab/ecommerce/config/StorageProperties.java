package com.mehraab.ecommerce.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.storage")
public record StorageProperties(
        @NotBlank String provider,
        @NotBlank String localRoot,
        @NotBlank String publicBaseUrl,
        @Positive long maxImageBytes,
        @Positive long maxVideoBytes,
        @Positive long maxModelBytes,
        @Positive long maxTextureBytes) {
}
