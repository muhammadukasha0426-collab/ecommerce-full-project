package com.mehraab.ecommerce.dto.response.product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ProductResponse(
        Long id,
        String name,
        String slug,
        String shortDescription,
        String description,
        Long categoryId,
        String categoryName,
        Long brandId,
        String brandName,
        String fabric,
        BigDecimal basePrice,
        BigDecimal compareAtPrice,
        String status,
        boolean featured,
        boolean has3d,
        String seoTitle,
        String seoDescription,
        Instant createdAt,
        List<VariantDto> variants,
        List<MediaDto> media) {

    public record VariantDto(
            Long id,
            Long colorId,
            String colorName,
            String hexCode,
            BigDecimal priceAdjustment,
            boolean isDefault,
            boolean available,
            List<SizeSkuDto> sizes) {}

    public record SizeSkuDto(
            Long id,
            Long sizeId,
            String sizeCode,
            String sku,
            BigDecimal priceAdjustment,
            boolean available) {}

    public record MediaDto(
            Long id,
            Long variantId,
            String mediaType,
            String storageKey,
            String url,
            boolean primary,
            int sortOrder) {}
}
