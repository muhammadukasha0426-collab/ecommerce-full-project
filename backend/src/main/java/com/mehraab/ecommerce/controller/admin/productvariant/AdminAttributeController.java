package com.mehraab.ecommerce.controller.admin.productvariant;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.service.commerce.AdminCommerceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.ADMIN)
@RequiredArgsConstructor
@Tag(name = "Admin Colors & Sizes")
public class AdminAttributeController {

    private final AdminCommerceService commerceService;

    public record ColorRequest(@NotBlank String name,
                               @NotBlank @Pattern(regexp = "^#[0-9A-Fa-f]{6}$") String hexCode) {}

    @GetMapping("/colors")
    @PreAuthorize("hasAuthority('PRODUCT_VIEW')")
    public ApiResponse<List<AdminCommerceService.ColorDto>> listColors() {
        return ApiResponse.ok(commerceService.listColors());
    }

    @PostMapping("/colors")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('PRODUCT_CREATE')")
    public ApiResponse<AdminCommerceService.ColorDto> createColor(@Valid @RequestBody ColorRequest request) {
        return ApiResponse.ok(commerceService.createColor(request.name(), request.hexCode()), "Color created");
    }

    @GetMapping("/sizes")
    @PreAuthorize("hasAuthority('PRODUCT_VIEW')")
    public ApiResponse<List<AdminCommerceService.SizeDto>> listSizes() {
        return ApiResponse.ok(commerceService.listSizes());
    }
}
