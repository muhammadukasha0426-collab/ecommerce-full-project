package com.mehraab.ecommerce.exception;

import com.mehraab.ecommerce.enums.ErrorCode;

public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(ErrorCode.CONFLICT, message);
    }
}
