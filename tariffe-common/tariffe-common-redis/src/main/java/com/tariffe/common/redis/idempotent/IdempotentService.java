package com.tariffe.common.redis.idempotent;

import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.tariffe.common.redis.config.TariffeRedisProperties;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for idempotency key management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IdempotentService {
    private final RedisTemplate<String, Object> redisTemplate;
    private final TariffeRedisProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String IDEMPOTENT_PREFIX = "idempotent:";
    private static final String IDEMPOTENT_RESULT_PREFIX = "idempotent:result:";

    /**
     * Check if an idempotent key exists.
     *
     * @param idempotentKey the idempotent key
     * @return true if exists, false otherwise
     */
    public boolean exists(String idempotentKey) {
        String key = IDEMPOTENT_PREFIX + idempotentKey;
        Boolean result = redisTemplate.hasKey(key);
        boolean exists = Boolean.TRUE.equals(result);
        log.debug("Check idempotent key: {}, exists: {}", idempotentKey, exists);
        return exists;
    }

    /**
     * Set idempotent key if absent.
     *
     * @param idempotentKey the idempotent key
     * @param value the value to store
     * @param expireSeconds expiration time in seconds
     * @return true if key was set (first time), false if key already exists
     */
    public boolean setIfAbsent(String idempotentKey, String value, long expireSeconds) {
        String key = IDEMPOTENT_PREFIX + idempotentKey;
        Boolean result = redisTemplate.opsForValue().setIfAbsent(key, value, expireSeconds, TimeUnit.SECONDS);
        boolean set = Boolean.TRUE.equals(result);
        log.debug("Set idempotent key: {}, result: {}", idempotentKey, set);
        return set;
    }

    /**
     * Get cached result for idempotent key.
     *
     * @param idempotentKey the idempotent key
     * @param clazz the target class
     * @param <T> the type of the target class
     * @return the cached result or null if not exists
     */
    public <T> T getResult(String idempotentKey, Class<T> clazz) {
        String key = IDEMPOTENT_RESULT_PREFIX + idempotentKey;
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            log.debug("No cached result found for idempotent key: {}", idempotentKey);
            return null;
        }
        try {
            return objectMapper.readValue(value.toString(), clazz);
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize result for idempotent key: {}", idempotentKey, e);
            return null;
        }
    }

    /**
     * Cache the result for an idempotent key.
     *
     * @param idempotentKey the idempotent key
     * @param result the result to cache
     * @param expireSeconds expiration time in seconds
     */
    public void cacheResult(String idempotentKey, Object result, long expireSeconds) {
        String key = IDEMPOTENT_RESULT_PREFIX + idempotentKey;
        try {
            String jsonResult = objectMapper.writeValueAsString(result);
            redisTemplate.opsForValue().set(key, jsonResult, expireSeconds, TimeUnit.SECONDS);
            log.debug("Cached result for idempotent key: {}", idempotentKey);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize result for idempotent key: {}", idempotentKey, e);
            throw new RuntimeException("Failed to cache idempotent result", e);
        }
    }
}
