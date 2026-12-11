package com.mehraab.ecommerce.exception;

import com.mehraab.ecommerce.enums.ErrorCode;

public class ForbiddenOperationException extends ApiException {

    public ForbiddenOperationException(String message) {
        super(ErrorCode.FORBIDDEN, message);
    }
}
