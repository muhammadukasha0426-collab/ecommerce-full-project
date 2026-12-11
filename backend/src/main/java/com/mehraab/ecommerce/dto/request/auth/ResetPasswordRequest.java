package com.mehraab.ecommerce.dto.request.auth;

import com.mehraab.ecommerce.validation.StrongPassword;
import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(
        @NotBlank(message = "Reset token is required")
        String token,

        @NotBlank(message = "New password is required")
        @StrongPassword
        String newPassword) {
}
