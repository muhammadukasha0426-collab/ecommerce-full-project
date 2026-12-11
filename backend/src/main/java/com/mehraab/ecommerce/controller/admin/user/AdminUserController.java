package com.mehraab.ecommerce.controller.admin.user;

import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.constants.Permissions;
import com.mehraab.ecommerce.dto.request.user.CreateStaffRequest;
import com.mehraab.ecommerce.dto.request.user.UpdateStaffRequest;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.dto.response.common.PageResponse;
import com.mehraab.ecommerce.dto.response.user.StaffResponse;
import com.mehraab.ecommerce.service.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN + "/staff")
@RequiredArgsConstructor
@Tag(name = "Admin Staff", description = "Staff account management")
public class AdminUserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasAuthority('USER_MANAGE')")
    @Operation(summary = "List staff accounts")
    public ApiResponse<PageResponse<StaffResponse>> list(Pageable pageable) {
        return ApiResponse.ok(userService.listStaff(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('USER_MANAGE')")
    @Operation(summary = "Get staff account")
    public ApiResponse<StaffResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(userService.getStaff(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('USER_MANAGE')")
    @Operation(summary = "Create staff account")
    public ApiResponse<StaffResponse> create(@Valid @RequestBody CreateStaffRequest request) {
        return ApiResponse.ok(userService.createStaff(request), "Staff user created");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('USER_MANAGE')")
    @Operation(summary = "Update staff account")
    public ApiResponse<StaffResponse> update(@PathVariable Long id, @Valid @RequestBody UpdateStaffRequest request) {
        return ApiResponse.ok(userService.updateStaff(id, request), "Staff user updated");
    }
}
