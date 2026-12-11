package com.mehraab.ecommerce.controller.admin.brand;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.request.brand.BrandRequest;
import com.mehraab.ecommerce.dto.response.brand.BrandResponse;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.service.commerce.AdminCommerceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.ADMIN + "/brands")
@RequiredArgsConstructor
@Tag(name = "Admin Brands")
public class AdminBrandController {

    private final AdminCommerceService commerceService;

    @GetMapping
    @PreAuthorize("hasAuthority('PRODUCT_VIEW')")
    public ApiResponse<List<BrandResponse>> list() {
        return ApiResponse.ok(commerceService.listBrands());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('PRODUCT_CREATE')")
    public ApiResponse<BrandResponse> create(@Valid @RequestBody BrandRequest request) {
        return ApiResponse.ok(commerceService.createBrand(request), "Brand created");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PRODUCT_DELETE')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        commerceService.deleteBrand(id);
        return ApiResponse.message("Brand deleted");
    }
}
