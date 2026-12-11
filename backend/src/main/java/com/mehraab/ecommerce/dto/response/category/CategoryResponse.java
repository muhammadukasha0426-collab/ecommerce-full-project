package com.mehraab.ecommerce.dto.response.category;

public record CategoryResponse(
        Long id,
        Long parentId,
        String name,
        String slug,
        String description,
        String seoTitle,
        String seoDescription,
        int sortOrder,
        boolean active) {
}
