package com.invex.evaluation.constant;

/**
 * Application-wide constants.
 */
public final class AppConstants {

    private AppConstants() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Date pattern for birthDate: dd-MM-yyyy
     */
    public static final String BIRTH_DATE_PATTERN = "dd-MM-yyyy";

    /**
     * Default page size for pagination.
     */
    public static final int DEFAULT_PAGE_SIZE = 20;

    /**
     * Maximum page size for pagination.
     */
    public static final int MAX_PAGE_SIZE = 100;

    /**
     * Default value for active field.
     */
    public static final boolean DEFAULT_ACTIVE = true;

    /**
     * HTTP header names.
     */
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String CONTENT_TYPE_HEADER = "Content-Type";
}