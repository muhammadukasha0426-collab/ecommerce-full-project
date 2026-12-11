package com.mehraab.ecommerce.controller.admin.settings;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.service.commerce.AdminCommerceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.ADMIN + "/settings")
@RequiredArgsConstructor
@Tag(name = "Admin Settings")
public class AdminSettingsController {

    private final AdminCommerceService commerceService;

    @GetMapping("/{group}")
    @PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
    public ApiResponse<List<AdminCommerceService.SettingDto>> getGroup(@PathVariable String group) {
        return ApiResponse.ok(commerceService.getSettings(group));
    }

    @PutMapping("/{group}")
    @PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
    public ApiResponse<List<AdminCommerceService.SettingDto>> updateGroup(@PathVariable String group, @RequestBody Map<String, String> values) {
        return ApiResponse.ok(commerceService.updateSettings(group, values));
    }
}
