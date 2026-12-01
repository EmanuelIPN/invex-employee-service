package com.invex.evaluation.exception;

import jakarta.validation.ConstraintViolation;
import java.util.Set;

/**
 * Exception thrown when validation fails.
 */
public class ValidationException extends AppException {

    private final Set<ConstraintViolation<?>> violations;

    public ValidationException(String message, Set<? extends ConstraintViolation<?>> violations) {
        super(message, 400, "VALIDATION_ERROR");
        this.violations = (Set<ConstraintViolation<?>>) violations;
    }

    public Set<ConstraintViolation<?>> getViolations() {
        return violations;
    }
}