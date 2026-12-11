package com.mehraab.ecommerce.exception;

import com.mehraab.ecommerce.enums.ErrorCode;

public class InvalidUploadException extends ApiException {

    public InvalidUploadException(ErrorCode code, String message) {
        super(code, message);
    }

    public static InvalidUploadException unsupportedType(String message) {
        return new InvalidUploadException(ErrorCode.UNSUPPORTED_MEDIA_TYPE, message);
    }

    public static InvalidUploadException tooLarge(String message) {
        return new InvalidUploadException(ErrorCode.PAYLOAD_TOO_LARGE, message);
    }

    public static InvalidUploadException invalid(String message) {
        return new InvalidUploadException(ErrorCode.BAD_REQUEST, message);
    }
}
