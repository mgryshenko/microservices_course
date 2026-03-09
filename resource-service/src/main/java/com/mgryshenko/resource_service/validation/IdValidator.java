package com.mgryshenko.resource_service.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class IdValidator implements ConstraintValidator<ValidId, String> {

    // Any positive integer number without leading zeroes
    private static final String ID_PATTERN = "[1-9]\\d*|0";

    private final Pattern pattern;

    public IdValidator() {
        pattern = Pattern.compile(ID_PATTERN);
    }

    @Override
    public boolean isValid(String id, ConstraintValidatorContext constraintValidatorContext) {
        return id != null && !id.isEmpty() && pattern.matcher(id).matches();
    }
}