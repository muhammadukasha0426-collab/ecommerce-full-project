package com.mehraab.ecommerce.dto.response.customer;

import java.time.Instant;
import java.time.LocalDate;

public record CustomerResponse(
        Long id,
        Long userId,
        String email,
        String firstName,
        String lastName,
        String phone,
        LocalDate dateOfBirth,
        String gender,
        boolean marketingOptIn,
        boolean active,
        boolean emailVerified,
        Instant lastActiveAt,
        Instant createdAt) {
}
