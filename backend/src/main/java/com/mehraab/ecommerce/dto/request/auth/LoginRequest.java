package com.mehraab.ecommerce.dto.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email")
        @Size(max = 255)
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 1, max = 128)
        String password) {
}
