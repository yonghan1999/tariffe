package com.tariffe.common.core.constants;

/**
 * Common constants for the Tariffe platform.
 */
public final class CommonConstants {

    private CommonConstants() {
        // Private constructor to prevent instantiation
    }

    /**
     * Default page size for pagination.
     */
    public static final int DEFAULT_PAGE_SIZE = 20;

    /**
     * Maximum page size for pagination.
     */
    public static final int MAX_PAGE_SIZE = 1000;

    /**
     * Default page number (1-indexed).
     */
    public static final int DEFAULT_PAGE_NUM = 1;

    /**
     * System user for audit fields.
     */
    public static final String SYSTEM_USER = "system";
}
