package com.mehraab.ecommerce.dto.response.role;

public record PermissionResponse(
        Long id,
        String code,
        String module,
        String description) {
}
