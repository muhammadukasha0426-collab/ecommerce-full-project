package com.mehraab.ecommerce.controller.store.order;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.security.UserPrincipal;
import com.mehraab.ecommerce.service.store.StorefrontService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.STORE)
@RequiredArgsConstructor
@Tag(name = "Storefront Checkout & Orders")
public class StoreOrderController {

    private final StorefrontService storefrontService;

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<StorefrontService.CheckoutResponse> checkout(
            @Valid @RequestBody StorefrontService.CheckoutRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long userId = principal == null ? null : principal.getId();
        return ApiResponse.ok(storefrontService.placeOrder(request, userId, idempotencyKey), "Order placed");
    }

    @GetMapping("/orders")
    public ApiResponse<List<StorefrontService.CustomerOrderDto>> myOrders(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.ok(storefrontService.listCustomerOrders(principal.getId()));
    }
}
