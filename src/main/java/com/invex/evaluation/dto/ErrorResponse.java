package com.invex.evaluation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Standardized error response for all API errors.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime timestamp,

    int status,

    String error,

    String message,

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    Map<String, List<String>> validationErrors
) {

    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(LocalDateTime.now(), status, error, message, null);
    }

    public static ErrorResponse of(int status, String error, String message, Map<String, List<String>> validationErrors) {
        return new ErrorResponse(LocalDateTime.now(), status, error, message, validationErrors);
    }
}