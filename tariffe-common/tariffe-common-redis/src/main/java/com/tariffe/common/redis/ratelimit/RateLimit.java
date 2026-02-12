package com.tariffe.common.redis.ratelimit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation for rate limiting on methods.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    /**
     * Rate limit key prefix.
     */
    String key();

    /**
     * Maximum number of tokens (requests) allowed.
     */
    int maxTokens() default 100;

    /**
     * Expiration time in seconds for the rate limit window.
     */
    int expireSeconds() default 1;
}
