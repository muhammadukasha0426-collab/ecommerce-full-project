package com.mehraab.ecommerce.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class PkPhoneValidator implements ConstraintValidator<PkPhone, String> {

    private static final Pattern PK_PHONE = Pattern.compile("^(\\+92|0)?3[0-9]{9}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return PK_PHONE.matcher(value.trim()).matches();
    }
}
