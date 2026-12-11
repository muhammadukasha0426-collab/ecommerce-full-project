package com.mehraab.ecommerce.controller.admin.role;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.dto.response.role.PermissionResponse;
import com.mehraab.ecommerce.dto.response.role.RoleResponse;
import com.mehraab.ecommerce.service.role.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN)
@RequiredArgsConstructor
@Tag(name = "Admin Roles & Permissions", description = "System roles and permissions")
public class AdminRoleController {

    private final RoleService roleService;

    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('ROLE_MANAGE')")
    @Operation(summary = "List roles")
    public ApiResponse<List<RoleResponse>> listRoles() {
        return ApiResponse.ok(roleService.listRoles());
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasAuthority('ROLE_MANAGE')")
    @Operation(summary = "List permissions")
    public ApiResponse<List<PermissionResponse>> listPermissions() {
        return ApiResponse.ok(roleService.listPermissions());
    }
}
