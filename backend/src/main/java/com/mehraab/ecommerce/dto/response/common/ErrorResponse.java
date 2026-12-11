package com.mehraab.ecommerce.dto.response.common;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

/** Standard error envelope (documentation/API_CONTRACTS.md section 2). */
@Schema(description = "Standard error envelope returned for every non-2xx response")
public record ErrorResponse(boolean success, ErrorBody error, Instant timestamp) {

    public record ErrorBody(String code, String message, int status, List<FieldErrorDetail> details,
                            String path, String requestId) {
    }

    public record FieldErrorDetail(String field, String message) {
    }

    public static ErrorResponse of(String code, String message, int status, List<FieldErrorDetail> details,
                                   String path, String requestId) {
        return new ErrorResponse(false,
                new ErrorBody(code, message, status, details == null ? List.of() : details, path, requestId),
                Instant.now());
    }
}
