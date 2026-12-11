package com.mehraab.ecommerce.dto.response.user;

import com.mehraab.ecommerce.enums.UserType;
import java.time.Instant;
import java.util.Set;

public record StaffResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phone,
        UserType userType,
        boolean active,
        Instant lastLoginAt,
        Set<String> roles,
        Instant createdAt) {
}
