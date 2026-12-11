package com.mehraab.ecommerce.dto.request.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        Long parentId,
        @NotBlank @Size(max = 150) String name,
        @Size(max = 180) String slug,
        String description,
        @Size(max = 255) String seoTitle,
        @Size(max = 500) String seoDescription,
        Integer sortOrder,
        Boolean active) {
}
