package com.mehraab.ecommerce.controller.admin.warehouse;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.service.commerce.AdminCommerceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.ADMIN + "/warehouses")
@RequiredArgsConstructor
@Tag(name = "Admin Warehouses")
public class AdminWarehouseController {

    private final AdminCommerceService commerceService;

    public record WarehouseRequest(@NotBlank String code, @NotBlank String name, String city, String province, Integer priority) {}

    @GetMapping
    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    public ApiResponse<List<AdminCommerceService.WarehouseDto>> list() {
        return ApiResponse.ok(commerceService.listWarehouses());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('INVENTORY_UPDATE')")
    public ApiResponse<AdminCommerceService.WarehouseDto> create(@Valid @RequestBody WarehouseRequest request) {
        return ApiResponse.ok(commerceService.createWarehouse(request.code(), request.name(), request.city(), request.province(), request.priority()), "Warehouse created");
    }
}
