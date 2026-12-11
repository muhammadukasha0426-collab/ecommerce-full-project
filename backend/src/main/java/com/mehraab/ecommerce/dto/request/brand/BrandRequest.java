package com.mehraab.ecommerce.dto.request.brand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BrandRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 180) String slug,
        Boolean active) {
}
