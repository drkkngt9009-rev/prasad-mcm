package com.mcm.service.validator;

import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NoScriptValidator implements ConstraintValidator<NoScript, String> {

    // Simple case-insensitive script pattern
    private static final Pattern SCRIPT_PATTERN = Pattern.compile("<\\s*script.*?>.*?<\\s*/\\s*script\\s*>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null)
            return true; // let @NotBlank/@NotNull handle nulls
        return !SCRIPT_PATTERN.matcher(value).find();
    }
}
