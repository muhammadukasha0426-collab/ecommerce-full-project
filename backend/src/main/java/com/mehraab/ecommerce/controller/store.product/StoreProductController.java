package com.mehraab.ecommerce.controller.store.product;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.dto.response.common.PageResponse;
import com.mehraab.ecommerce.service.store.StorefrontService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.STORE + "/products")
@RequiredArgsConstructor
@Tag(name = "Storefront Catalog")
public class StoreProductController {

    private final StorefrontService storefrontService;

    @GetMapping
    public ApiResponse<PageResponse<StorefrontService.StoreProductCardDto>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            Pageable pageable) {
        return ApiResponse.ok(storefrontService.listPublishedProducts(q, category, pageable));
    }

    @GetMapping("/{slug}")
    public ApiResponse<StorefrontService.StoreProductDetailDto> detail(@PathVariable String slug) {
        return ApiResponse.ok(storefrontService.getPublishedProduct(slug));
    }
}
