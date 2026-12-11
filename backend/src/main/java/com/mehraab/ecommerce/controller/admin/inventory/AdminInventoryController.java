package com.mehraab.ecommerce.controller.admin.inventory;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.dto.response.common.PageResponse;
import com.mehraab.ecommerce.security.UserPrincipal;
import com.mehraab.ecommerce.service.commerce.AdminCommerceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.ADMIN + "/inventory")
@RequiredArgsConstructor
@Tag(name = "Admin Inventory")
public class AdminInventoryController {

    private final AdminCommerceService commerceService;

    public record AdjustStockRequest(@NotNull Integer delta, String reason) {}

    @GetMapping
    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    public ApiResponse<PageResponse<AdminCommerceService.InventoryDto>> list(Pageable pageable) {
        return ApiResponse.ok(commerceService.listInventory(pageable));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    public ApiResponse<List<AdminCommerceService.InventoryDto>> lowStock() {
        return ApiResponse.ok(commerceService.listLowStock());
    }

    @GetMapping("/movements")
    @PreAuthorize("hasAuthority('INVENTORY_VIEW')")
    public ApiResponse<List<AdminCommerceService.MovementDto>> recentMovements() {
        return ApiResponse.ok(commerceService.recentMovements());
    }

    @PostMapping("/{id}/adjust")
    @PreAuthorize("hasAuthority('INVENTORY_UPDATE')")
    public ApiResponse<AdminCommerceService.InventoryDto> adjust(@PathVariable Long id,
                                                                   @Valid @RequestBody AdjustStockRequest request,
                                                                   @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.ok(commerceService.adjustStock(id, request.delta(), request.reason(),
                principal == null ? null : principal.getId()), "Stock adjusted");
    }
}
