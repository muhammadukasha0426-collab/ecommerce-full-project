package com.mehraab.ecommerce.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Optional first super-admin; created once at startup when no SUPER_ADMIN exists. */
@ConfigurationProperties(prefix = "app.bootstrap-admin")
public record BootstrapAdminProperties(String email, String password, String firstName, String lastName) {

    public boolean isConfigured() {
        return email != null && !email.isBlank() && password != null && !password.isBlank();
    }
}
