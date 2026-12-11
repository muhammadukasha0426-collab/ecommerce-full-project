package com.mehraab.ecommerce.exception;

import com.mehraab.ecommerce.enums.ErrorCode;
import lombok.Getter;

/** Base class for expected, client-facing errors. Mapped to the standard error envelope. */
@Getter
public class ApiException extends RuntimeException {

    private final ErrorCode errorCode;

    public ApiException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ApiException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}
