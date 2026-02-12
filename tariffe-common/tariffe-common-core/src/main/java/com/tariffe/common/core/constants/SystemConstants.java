package com.tariffe.common.core.constants;

/**
 * System-wide constants for Tariffe Platform.
 */
public final class SystemConstants {

    private SystemConstants() {
        // Prevent instantiation
    }

    // Order number prefixes
    public static final String ORDER_NO_PREFIX = "TF";
    public static final String FREEZE_NO_PREFIX = "FZ";
    public static final String TRANSACTION_NO_PREFIX = "TX";
    public static final String CALLBACK_TASK_NO_PREFIX = "CB";

    // Retry configuration
    public static final int MAX_RETRY_TIMES = 3;
    public static final long RETRY_DELAY_MS = 100;

    // Pagination
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 1000;

    // Deletion flag
    public static final String NOT_DELETED = "0";
    public static final String DELETED = "1";

    // Signature validation
    public static final long TIMESTAMP_TOLERANCE_MS = 5 * 60 * 1000; // 5 minutes

    // Circuit breaker
    public static final int CIRCUIT_BREAKER_FAILURE_THRESHOLD = 5;
    public static final long CIRCUIT_BREAKER_TIMEOUT_MS = 60 * 1000; // 60 seconds

    // Callback retry delays in minutes (exponential backoff)
    public static final int[] CALLBACK_RETRY_DELAYS = {1, 2, 4, 8, 16};
    public static final int MAX_CALLBACK_RETRY = 5;

    // Phone number patterns
    public static final String CHINA_MOBILE_PREFIX = "1";
    public static final int CHINA_PHONE_LENGTH = 11;
}
