package com.mehraab.ecommerce.dto.request.user;

import java.util.Set;

public record UpdateStaffRequest(
        String firstName,
        String lastName,
        String phone,
        Boolean active,
        Set<String> roleCodes) {
}
