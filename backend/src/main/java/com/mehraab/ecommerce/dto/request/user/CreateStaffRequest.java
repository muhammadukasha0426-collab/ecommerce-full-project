package com.mehraab.ecommerce.dto.request.user;

import com.mehraab.ecommerce.validation.PkPhone;
import com.mehraab.ecommerce.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record CreateStaffRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @PkPhone @Size(max = 20) String phone,
        @NotBlank @StrongPassword String password,
        @NotEmpty(message = "At least one role is required") Set<String> roleCodes) {
}
