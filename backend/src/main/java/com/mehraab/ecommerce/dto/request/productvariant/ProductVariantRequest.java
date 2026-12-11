package com.mehraab.ecommerce.dto.request.productvariant;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.util.List;

public record ProductVariantRequest(
        @NotNull Long colorId,
        @NotBlank String colorName,
        @NotBlank @Pattern(regexp = "^#[0-9A-Fa-f]{6}$") String hexCode,
        BigDecimal priceAdjustment,
        Boolean isDefault,
        @NotEmpty @Valid List<VariantSizeInput> sizes) {

    public record VariantSizeInput(
            @NotNull Long sizeId,
            @NotBlank String sku,
            BigDecimal priceAdjustment) {
    }
}
