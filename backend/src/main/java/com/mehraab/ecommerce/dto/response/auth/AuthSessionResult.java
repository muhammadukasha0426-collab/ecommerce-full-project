package com.mehraab.ecommerce.dto.response.auth;

/** Internal result returned by AuthService so the controller can set the HttpOnly refresh cookie. */
public record AuthSessionResult(
        AuthResponse response,
        String rawRefreshToken) {
}
