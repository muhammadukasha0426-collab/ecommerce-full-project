package com.mehraab.ecommerce.dto.response.brand;

public record BrandResponse(
        Long id,
        String name,
        String slug,
        boolean active) {
}
