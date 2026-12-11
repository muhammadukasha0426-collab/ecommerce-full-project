package com.mehraab.ecommerce.exception;

import com.mehraab.ecommerce.enums.ErrorCode;

/** Login / refresh / token failures. Messages are deliberately generic (no user enumeration). */
public class AuthenticationFailedException extends ApiException {

    public AuthenticationFailedException(String message) {
        super(ErrorCode.UNAUTHENTICATED, message);
    }

    public AuthenticationFailedException(ErrorCode code, String message) {
        super(code, message);
    }
}
