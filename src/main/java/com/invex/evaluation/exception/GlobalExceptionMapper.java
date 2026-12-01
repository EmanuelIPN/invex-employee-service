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
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

/**
 * Global exception mapper that converts exceptions to standardized JSON error responses.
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

        if (exception instanceof ConstraintViolationException cve) {
            Map<String, List<String>> validationErrors = extractValidationErrors(cve.getConstraintViolations());
            return buildResponse(400, "VALIDATION_ERROR", "Validation failed", validationErrors);
        }

        if (exception instanceof jakarta.persistence.EntityNotFoundException) {
            return buildResponse(404, "NOT_FOUND", exception.getMessage(), null);
        }

        if (exception instanceof IllegalArgumentException) {
            return buildResponse(400, "BAD_REQUEST", exception.getMessage(), null);
        }

        // Generic server error
        return buildResponse(500, "INTERNAL_SERVER_ERROR", "An unexpected error occurred", null);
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
            errors.computeIfAbsent(fieldName, k -> new java.util.ArrayList<>()).add(violation.getMessage());
        }
        return errors;
    }
}