package com.mehraab.ecommerce.controller.admin.coupon;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.service.commerce.AdminCommerceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.ADMIN + "/coupons")
@RequiredArgsConstructor
@Tag(name = "Admin Coupons")
public class AdminCouponController {

    private final AdminCommerceService commerceService;

    public record CouponRequest(@NotBlank String code, @NotBlank String discountType,
                                @NotNull @DecimalMin("0.00") BigDecimal value,
                                BigDecimal minOrderTotal, BigDecimal maxDiscount,
                                Integer usageLimit, Instant startsAt, Instant endsAt, Boolean active) {}

    @GetMapping
    @PreAuthorize("hasAuthority('COUPON_MANAGE')")
    public ApiResponse<List<AdminCommerceService.CouponDto>> list() {
        return ApiResponse.ok(commerceService.listCoupons());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('COUPON_MANAGE')")
    public ApiResponse<AdminCommerceService.CouponDto> create(@Valid @RequestBody CouponRequest req) {
        return ApiResponse.ok(commerceService.createCoupon(req.code(), req.discountType(), req.value(),
                req.minOrderTotal(), req.maxDiscount(), req.usageLimit(), req.startsAt(), req.endsAt(), req.active()),
                "Coupon created");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('COUPON_MANAGE')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        commerceService.deleteCoupon(id);
        return ApiResponse.message("Coupon deleted");
    }
}
