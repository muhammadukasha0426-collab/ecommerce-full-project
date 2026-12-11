package com.mehraab.ecommerce.controller.store.customer;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.request.customer.UpdateCustomerProfileRequest;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.dto.response.customer.CustomerResponse;
import com.mehraab.ecommerce.security.UserPrincipal;
import com.mehraab.ecommerce.service.customer.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.STORE + "/account")
@RequiredArgsConstructor
@Tag(name = "Storefront Account", description = "Customer profile endpoints")
public class StoreAccountController {

    private final CustomerService customerService;

    @GetMapping("/profile")
    @Operation(summary = "Get own profile")
    public ApiResponse<CustomerResponse> getProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.ok(customerService.getOwnProfile(principal.getId()));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update own profile")
    public ApiResponse<CustomerResponse> updateProfile(@AuthenticationPrincipal UserPrincipal principal,
                                                       @Valid @RequestBody UpdateCustomerProfileRequest request) {
        return ApiResponse.ok(customerService.updateOwnProfile(principal.getId(), request), "Profile updated");
    }
}
