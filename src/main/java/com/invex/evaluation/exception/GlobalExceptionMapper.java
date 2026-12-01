package com.invex.evaluation.exception;

import com.invex.evaluation.dto.ErrorResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jboss.logging.Logger;

/**
 * Global exception mapper that converts exceptions to standardized JSON error responses.
 * Equivalent to @ServerExceptionMapper in Quarkus.
 * Handles both ConstraintViolationException (bean validation) and MethodConstraintViolationException (method validation).
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class);

    @Override
    public Response toResponse(Throwable exception) {
        LOG.error("Exception occurred", exception);

        if (exception instanceof AppException appException) {
            return buildResponse(appException.getStatusCode(), appException.getErrorCode(), appException.getMessage(), null);
        }

        // Handle bean validation exceptions (DTO field validation)
        if (exception instanceof ConstraintViolationException cve) {
            Map<String, List<String>> validationErrors = extractValidationErrors(cve.getConstraintViolations());
            return buildResponse(Response.Status.BAD_REQUEST.getStatusCode(), "VALIDATION_ERROR", "Validation failed", validationErrors);
        }

        // Handle method validation exceptions (controller parameter validation)
        if (exception.getClass().getSimpleName().contains("MethodConstraintViolationException")) {
            // Use reflection to handle this exception type which may not be available at compile time
            try {
                java.lang.reflect.Method getConstraintViolations = exception.getClass().getMethod("getConstraintViolations");
                @SuppressWarnings("unchecked")
                Set<ConstraintViolation<?>> violations = (Set<ConstraintViolation<?>>) getConstraintViolations.invoke(exception);
                Map<String, List<String>> validationErrors = extractValidationErrors(violations);
                return buildResponse(Response.Status.BAD_REQUEST.getStatusCode(), "VALIDATION_ERROR", "Validation failed", validationErrors);
            } catch (Exception e) {
                LOG.warn("Failed to extract method constraint violations", e);
            }
        }

        if (exception instanceof jakarta.persistence.EntityNotFoundException) {
            return buildResponse(Response.Status.NOT_FOUND.getStatusCode(), "NOT_FOUND", exception.getMessage(), null);
        }

        if (exception instanceof IllegalArgumentException) {
            return buildResponse(Response.Status.BAD_REQUEST.getStatusCode(), "BAD_REQUEST", exception.getMessage(), null);
        }

        // Generic server error
        return buildResponse(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), "INTERNAL_SERVER_ERROR", "An unexpected error occurred", null);
    }

    private Response buildResponse(int status, String error, String message, Map<String, List<String>> validationErrors) {
        ErrorResponse errorResponse = validationErrors != null
            ? ErrorResponse.of(status, error, message, validationErrors)
            : ErrorResponse.of(status, error, message);
        return Response.status(status).entity(errorResponse).build();
    }

    private Map<String, List<String>> extractValidationErrors(Set<ConstraintViolation<?>> violations) {
        Map<String, List<String>> errors = new LinkedHashMap<>();
        for (ConstraintViolation<?> violation : violations) {
            String propertyPath = violation.getPropertyPath().toString();
            String fieldName = propertyPath.substring(propertyPath.lastIndexOf('.') + 1);
            errors.computeIfAbsent(fieldName, k -> new ArrayList<>()).add(violation.getMessage());
        }
        return errors;
    }
}