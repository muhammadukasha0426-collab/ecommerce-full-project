package com.mehraab.ecommerce.dto.response.auth;

import com.mehraab.ecommerce.enums.UserType;
import java.util.Set;

public record UserSummaryResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phone,
        UserType userType,
        boolean emailVerified,
        Set<String> roles,
        Set<String> permissions) {
}
