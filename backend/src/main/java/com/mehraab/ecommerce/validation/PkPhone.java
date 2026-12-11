package com.mehraab.ecommerce.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = PkPhoneValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface PkPhone {

    String message() default "Phone must be a valid Pakistani number (e.g. +923001234567 or 03001234567)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
