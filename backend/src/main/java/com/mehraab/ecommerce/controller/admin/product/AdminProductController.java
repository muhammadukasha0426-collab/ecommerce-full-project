package com.mehraab.ecommerce.controller.admin.product;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.request.product.ProductRequest;
import com.mehraab.ecommerce.dto.request.productvariant.ProductVariantRequest;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.dto.response.common.PageResponse;
import com.mehraab.ecommerce.dto.response.product.ProductResponse;
import com.mehraab.ecommerce.enums.MediaAssetType;
import com.mehraab.ecommerce.service.product.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(ApiPaths.ADMIN)
@RequiredArgsConstructor
@Tag(name = "Admin Products, Variants, Media & 3D")
public class AdminProductController {

    private final ProductService productService;

    @GetMapping("/products")
    @PreAuthorize("hasAuthority('PRODUCT_VIEW')")
    @Operation(summary = "List products")
    public ApiResponse<PageResponse<ProductResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long categoryId,
            Pageable pageable) {
        return ApiResponse.ok(productService.list(q, status, categoryId, pageable));
    }

    @GetMapping("/products/{id}")
    @PreAuthorize("hasAuthority('PRODUCT_VIEW')")
    @Operation(summary = "Get product detail")
    public ApiResponse<ProductResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(productService.get(id));
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('PRODUCT_CREATE')")
    @Operation(summary = "Create product")
    public ApiResponse<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok(productService.create(request), "Product created");
    }

    @PutMapping("/products/{id}")
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    @Operation(summary = "Update product")
    public ApiResponse<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok(productService.update(id, request), "Product updated");
    }

    @DeleteMapping("/products/{id}")
    @PreAuthorize("hasAuthority('PRODUCT_DELETE')")
    @Operation(summary = "Archive/soft-delete product")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ApiResponse.message("Product deleted");
    }

    @PostMapping("/products/{id}/variants")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    @Operation(summary = "Add color variant with size SKUs")
    public ApiResponse<ProductResponse> addVariant(@PathVariable Long id,
                                                   @Valid @RequestBody ProductVariantRequest request) {
        return ApiResponse.ok(productService.addVariant(id, request), "Variant added");
    }

    @PostMapping("/products/{id}/media")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    @Operation(summary = "Upload product image or video")
    public ApiResponse<ProductResponse.MediaDto> uploadMedia(
            @PathVariable Long id,
            @RequestParam(required = false) Long variantId,
            @RequestParam(defaultValue = "IMAGE") MediaAssetType type,
            @RequestParam(defaultValue = "false") boolean primary,
            @RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(productService.uploadMedia(id, variantId, type, file, primary), "Media uploaded");
    }

    @DeleteMapping("/media/{mediaId}")
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    @Operation(summary = "Delete media")
    public ApiResponse<Void> deleteMedia(@PathVariable Long mediaId) {
        productService.deleteMedia(mediaId);
        return ApiResponse.message("Media deleted");
    }

    @PostMapping("/variants/{variantId}/model3d")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    @Operation(summary = "Upload GLB/GLTF 3D model for a variant")
    public ApiResponse<ProductService.Model3dSummary> uploadModel3d(@PathVariable Long variantId,
                                                                   @RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(productService.uploadModel3d(variantId, file), "3D model uploaded");
    }

    @GetMapping("/3d-models")
    @PreAuthorize("hasAuthority('PRODUCT_VIEW')")
    @Operation(summary = "List 3D models")
    public ApiResponse<List<ProductService.Model3dSummary>> listModels3d() {
        return ApiResponse.ok(productService.listModels3d());
    }
}
