package com.mehraab.ecommerce.dto.request.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 280) String slug,
        @Size(max = 500) String shortDescription,
        String description,
        Long categoryId,
        Long brandId,
        @Size(max = 150) String fabric,
        String careInstructions,
        @NotNull @DecimalMin("0.00") BigDecimal basePrice,
        @DecimalMin("0.00") BigDecimal compareAtPrice,
        String status,
        Boolean featured,
        @Size(max = 255) String seoTitle,
        @Size(max = 500) String seoDescription) {
}
