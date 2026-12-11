package com.mehraab.ecommerce.controller.admin.analytics;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.service.commerce.AdminCommerceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN + "/dashboard")
@RequiredArgsConstructor
@Tag(name = "Admin Dashboard Analytics")
public class AdminAnalyticsController {

    private final AdminCommerceService commerceService;

    @GetMapping("/summary")
    @PreAuthorize("hasAuthority('REPORT_VIEW')")
    public ApiResponse<AdminCommerceService.DashboardSummaryDto> summary() {
        return ApiResponse.ok(commerceService.getDashboardSummary());
    }
}
