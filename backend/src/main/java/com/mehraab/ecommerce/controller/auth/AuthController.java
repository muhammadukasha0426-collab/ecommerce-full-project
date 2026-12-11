package com.mehraab.ecommerce.controller.auth;

import com.mehraab.ecommerce.config.JwtProperties;
import com.mehraab.ecommerce.constants.ApiPaths;
import com.mehraab.ecommerce.dto.request.auth.ForgotPasswordRequest;
import com.mehraab.ecommerce.dto.request.auth.LoginRequest;
import com.mehraab.ecommerce.dto.request.auth.RegisterRequest;
import com.mehraab.ecommerce.dto.request.auth.ResetPasswordRequest;
import com.mehraab.ecommerce.dto.response.auth.AuthResponse;
import com.mehraab.ecommerce.dto.response.auth.AuthSessionResult;
import com.mehraab.ecommerce.dto.response.auth.UserSummaryResponse;
import com.mehraab.ecommerce.dto.response.common.ApiResponse;
import com.mehraab.ecommerce.security.RefreshCookieFactory;
import com.mehraab.ecommerce.security.UserPrincipal;
import com.mehraab.ecommerce.service.auth.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.AUTH)
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Admin and customer authentication, refresh rotation, and account recovery")
public class AuthController {

    private final AuthService authService;
    private final RefreshCookieFactory refreshCookieFactory;
    private final JwtProperties jwtProperties;

    @PostMapping("/admin/login")
    @Operation(summary = "Staff login", description = "Authenticates a STAFF user and sets the HttpOnly refresh cookie.")
    public ApiResponse<AuthResponse> adminLogin(@Valid @RequestBody LoginRequest request,
                                                HttpServletRequest httpRequest,
                                                HttpServletResponse httpResponse) {
        AuthSessionResult result = authService.adminLogin(request, clientIp(httpRequest), userAgent(httpRequest));
        setRefreshCookie(httpResponse, result.rawRefreshToken());
        return ApiResponse.ok(result.response());
    }

    @PostMapping("/customer/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Customer registration")
    public ApiResponse<AuthResponse> customerRegister(@Valid @RequestBody RegisterRequest request,
                                                      HttpServletRequest httpRequest,
                                                      HttpServletResponse httpResponse) {
        AuthSessionResult result = authService.customerRegister(request, clientIp(httpRequest), userAgent(httpRequest));
        setRefreshCookie(httpResponse, result.rawRefreshToken());
        return ApiResponse.ok(result.response(), "Registration successful");
    }

    @PostMapping("/customer/login")
    @Operation(summary = "Customer login")
    public ApiResponse<AuthResponse> customerLogin(@Valid @RequestBody LoginRequest request,
                                                   HttpServletRequest httpRequest,
                                                   HttpServletResponse httpResponse) {
        AuthSessionResult result = authService.customerLogin(request, clientIp(httpRequest), userAgent(httpRequest));
        setRefreshCookie(httpResponse, result.rawRefreshToken());
        return ApiResponse.ok(result.response());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh token", description = "Reads the HttpOnly refresh cookie, rotates it, and issues a new access token.")
    public ApiResponse<AuthResponse> refresh(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        String rawToken = refreshCookieFactory.read(httpRequest).orElse(null);
        AuthSessionResult result = authService.refresh(rawToken, clientIp(httpRequest), userAgent(httpRequest));
        setRefreshCookie(httpResponse, result.rawRefreshToken());
        return ApiResponse.ok(result.response());
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Revokes the refresh token family and clears the refresh cookie.")
    public ApiResponse<Void> logout(@AuthenticationPrincipal UserPrincipal principal,
                                    HttpServletRequest httpRequest,
                                    HttpServletResponse httpResponse) {
        String rawToken = refreshCookieFactory.read(httpRequest).orElse(null);
        authService.logout(rawToken, principal == null ? null : principal.getId());
        httpResponse.addHeader(RefreshCookieFactory.headerName(), refreshCookieFactory.clear());
        return ApiResponse.message("Logged out");
    }

    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Request password reset")
    public ApiResponse<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ApiResponse.message("If an account exists for that email, a reset link has been sent");
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ApiResponse.message("Password has been reset");
    }

    @GetMapping("/activate")
    @Operation(summary = "Activate customer account")
    public ApiResponse<Void> activate(@RequestParam("token") String token) {
        authService.activateAccount(token);
        return ApiResponse.message("Account activated");
    }

    @GetMapping("/me")
    @Operation(summary = "Current authenticated user")
    public ApiResponse<UserSummaryResponse> me(@AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.ok(authService.currentUser(principal.getId()));
    }

    private void setRefreshCookie(HttpServletResponse response, String rawRefreshToken) {
        response.addHeader(RefreshCookieFactory.headerName(),
                refreshCookieFactory.issue(rawRefreshToken, jwtProperties.refreshTokenTtl()));
    }

    private static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private static String userAgent(HttpServletRequest request) {
        return request.getHeader(HttpHeaders.USER_AGENT);
    }
}
