package com.mehraab.ecommerce.controller.admin.order;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.dto.response.common.PageResponse;
import com.mehraab.ecommerce.service.commerce.AdminCommerceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.ADMIN + "/orders")
@RequiredArgsConstructor
@Tag(name = "Admin Orders")
public class AdminOrderController {

    private final AdminCommerceService commerceService;

    public record UpdateOrderStatusRequest(@NotBlank String status) {}

    @GetMapping
    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    public ApiResponse<PageResponse<AdminCommerceService.OrderSummaryDto>> list(
            @RequestParam(required = false) String status, Pageable pageable) {
        return ApiResponse.ok(commerceService.listOrders(status, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    public ApiResponse<AdminCommerceService.OrderDetailDto> get(@PathVariable Long id) {
        return ApiResponse.ok(commerceService.getOrder(id));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ORDER_UPDATE')")
    public ApiResponse<AdminCommerceService.OrderSummaryDto> updateStatus(
            @PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest req) {
        return ApiResponse.ok(commerceService.updateOrderStatus(id, req.status()), "Order status updated");
    }
}
