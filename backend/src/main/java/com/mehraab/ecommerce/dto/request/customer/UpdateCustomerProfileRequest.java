package com.mehraab.ecommerce.dto.request.customer;

import com.mehraab.ecommerce.validation.PkPhone;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateCustomerProfileRequest(
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        @PkPhone @Size(max = 20) String phone,
        LocalDate dateOfBirth,
        @Size(max = 10) String gender,
        Boolean marketingOptIn) {
}
