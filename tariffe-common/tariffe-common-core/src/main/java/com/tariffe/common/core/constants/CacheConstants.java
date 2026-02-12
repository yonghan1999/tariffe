package com.tariffe.common.core.constants;

/**
 * Redis cache key constants.
 */
public final class CacheConstants {

    private CacheConstants() {
        // Prevent instantiation
    }

    // Cache key prefixes
    public static final String CACHE_PREFIX = "tariffe:";

    // Entity caches
    public static final String MERCHANT_CACHE_KEY = CACHE_PREFIX + "merchant:";
    public static final String CHANNEL_CACHE_KEY = CACHE_PREFIX + "channel:";
    public static final String ORDER_CACHE_KEY = CACHE_PREFIX + "order:";
    public static final String ACCOUNT_CACHE_KEY = CACHE_PREFIX + "account:";

    // Lock keys
    public static final String LOCK_KEY_PREFIX = CACHE_PREFIX + "lock:";
    public static final String ACCOUNT_LOCK_KEY = LOCK_KEY_PREFIX + "account:";
    public static final String ORDER_LOCK_KEY = LOCK_KEY_PREFIX + "order:";
    public static final String STATUS_LOCK_KEY = LOCK_KEY_PREFIX + "status:";

    // Idempotent keys
    public static final String IDEMPOTENT_KEY_PREFIX = CACHE_PREFIX + "idempotent:";
    public static final String DEDUCT_IDEMPOTENT_KEY = IDEMPOTENT_KEY_PREFIX + "deduct:";
    public static final String REFUND_IDEMPOTENT_KEY = IDEMPOTENT_KEY_PREFIX + "refund:";

    // Rate limit keys
    public static final String RATE_LIMIT_KEY_PREFIX = CACHE_PREFIX + "ratelimit:";
    public static final String MERCHANT_RATE_LIMIT_KEY = RATE_LIMIT_KEY_PREFIX + "merchant:";

    // Channel health keys
    public static final String CHANNEL_HEALTH_KEY = CACHE_PREFIX + "channel:health:";

    // Default TTL in seconds
    public static final long DEFAULT_CACHE_TTL = 3600; // 1 hour
    public static final long SHORT_CACHE_TTL = 300; // 5 minutes
    public static final long LONG_CACHE_TTL = 86400; // 24 hours

    // Lock TTL in seconds
    public static final long DEFAULT_LOCK_TTL = 30;
}
