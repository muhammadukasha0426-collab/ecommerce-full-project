package com.mehraab.ecommerce.dto.request.auth;

import com.mehraab.ecommerce.validation.PkPhone;
import com.mehraab.ecommerce.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 100)
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 100)
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email")
        @Size(max = 255)
        String email,

        @PkPhone
        @Size(max = 20)
        String phone,

        @NotBlank(message = "Password is required")
        @StrongPassword
        String password) {
}
