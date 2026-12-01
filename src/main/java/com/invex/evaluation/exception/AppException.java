package com.invex.evaluation.exception;

/**
 * Base exception for all application-specific exceptions.
 */
public abstract class AppException extends RuntimeException {

    private final int statusCode;
    private final String errorCode;

    protected AppException(String message, int statusCode, String errorCode) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }

    protected AppException(String message, Throwable cause, int statusCode, String errorCode) {
        super(message, cause);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}