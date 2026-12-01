package com.invex.evaluation.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Validator for {@link ValidBirthDate} constraint.
 * Validates that the birth date string is in dd-MM-yyyy format, represents a valid calendar date,
 * and is in the past (not today or future).
 */
public class ValidBirthDateValidator implements ConstraintValidator<ValidBirthDate, String> {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // @NotNull handles null/empty validation
        }

        // Check format matches exactly dd-MM-yyyy (regex already validated by @Pattern)
        // Parse the date - this validates both format and calendar validity (e.g., rejects 31-04-2020)
        LocalDate birthDate;
        try {
            birthDate = LocalDate.parse(value, FORMATTER);
        } catch (DateTimeParseException e) {
            return false;
        }

        // Additional check: ensure the parsed date reformats to the same string
        // This catches cases where lenient parsing accepts invalid dates like 31-04-2020
        String reformatted = birthDate.format(FORMATTER);
        if (!reformatted.equals(value)) {
            return false;
        }

        // Check that date is in the past (strictly before today)
        LocalDate today = LocalDate.now();
        return birthDate.isBefore(today);
    }
}