package com.mehraab.ecommerce.dto.response.auth;

public record AuthResponse(
        String accessToken,
        long expiresIn,
        UserSummaryResponse user) {
}
