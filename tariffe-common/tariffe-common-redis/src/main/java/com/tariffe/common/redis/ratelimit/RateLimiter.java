package com.tariffe.common.redis.ratelimit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Rate limiter implementation using token bucket algorithm with Lua scripts.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimiter {
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Lua script for rate limiting.
     * Returns 1 if token acquired, 0 if tokens exhausted.
     */
    private static final String RATE_LIMIT_SCRIPT =
            """
            local tokens = redis.call('get', KEYS[1])
            if tokens == false then
                redis.call('set', KEYS[1], ARGV[1] - 1, 'EX', ARGV[2])
                return 1
            end
            if tonumber(tokens) > 0 then
                redis.call('decr', KEYS[1])
                return 1
            end
            return 0
            """;

    /**
     * Try to acquire a token for rate limiting.
     *
     * @param key the rate limit key
     * @param maxTokens maximum number of tokens allowed
     * @param expireSeconds expiration time in seconds
     * @return true if token acquired, false if rate limit exceeded
     */
    public boolean tryAcquire(String key, int maxTokens, int expireSeconds) {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(RATE_LIMIT_SCRIPT, Long.class);
        Long result = redisTemplate.execute(
                script,
                java.util.Collections.singletonList(key),
                String.valueOf(maxTokens),
                String.valueOf(expireSeconds));

        boolean acquired = Long.valueOf(1L).equals(result);
        log.debug("Rate limit check for key: {}, maxTokens: {}, result: {}", key, maxTokens, acquired);
        return acquired;
    }

    /**
     * Try to acquire a token for merchant rate limiting.
     * Uses a default rate limit window of 1 second.
     *
     * @param merchantId the merchant ID
     * @param maxRequests maximum requests allowed per second
     * @return true if token acquired, false if rate limit exceeded
     */
    public boolean tryAcquireForMerchant(Long merchantId, int maxRequests) {
        String key = "rate:merchant:" + merchantId;
        return tryAcquire(key, maxRequests, 1);
    }
}
