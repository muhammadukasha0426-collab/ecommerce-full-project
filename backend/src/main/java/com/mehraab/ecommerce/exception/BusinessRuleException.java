package com.mehraab.ecommerce.exception;

import com.mehraab.ecommerce.enums.ErrorCode;

public class BusinessRuleException extends ApiException {

    public BusinessRuleException(String message) {
        super(ErrorCode.BUSINESS_RULE_VIOLATION, message);
    }
}
