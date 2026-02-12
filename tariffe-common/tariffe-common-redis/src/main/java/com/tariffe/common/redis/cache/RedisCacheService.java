package com.tariffe.common.redis.cache;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.tariffe.common.redis.config.TariffeRedisProperties;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Redis cache service for caching operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisCacheService {
    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;
    private final TariffeRedisProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Set cache value with expiration time.
     *
     * @param key the cache key
     * @param value the value to cache
     * @param expireSeconds expiration time in seconds
     */
    public void set(String key, Object value, long expireSeconds) {
        if (!properties.getEnableCache()) {
            log.debug("Cache is disabled, skipping set for key: {}", key);
            return;
        }
        try {
            String jsonValue = objectMapper.writeValueAsString(value);
            redisTemplate.opsForValue().set(key, jsonValue, expireSeconds, TimeUnit.SECONDS);
            log.debug("Set cache for key: {} with expiry: {}s", key, expireSeconds);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize value for key: {}", key, e);
            throw new RuntimeException("Failed to serialize cache value", e);
        }
    }

    /**
     * Set cache value with default expiration time.
     *
     * @param key the cache key
     * @param value the value to cache
     */
    public void set(String key, Object value) {
        set(key, value, properties.getDefaultExpireSeconds());
    }

    /**
     * Get cached value as string.
     *
     * @param key the cache key
     * @return the cached value or null if not exists
     */
    public String get(String key) {
        if (!properties.getEnableCache()) {
            log.debug("Cache is disabled, returning null for key: {}", key);
            return null;
        }
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        return value.toString();
    }

    /**
     * Get cached value and deserialize to specified class.
     *
     * @param key the cache key
     * @param clazz the target class
     * @param <T> the type of the target class
     * @return the cached value or null if not exists
     */
    public <T> T get(String key, Class<T> clazz) {
        if (!properties.getEnableCache()) {
            log.debug("Cache is disabled, returning null for key: {}", key);
            return null;
        }
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.readValue(value.toString(), clazz);
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize value for key: {}", key, e);
            return null;
        }
    }

    /**
     * Delete a cache key.
     *
     * @param key the cache key
     * @return true if deleted, false otherwise
     */
    public boolean delete(String key) {
        Boolean result = redisTemplate.delete(key);
        boolean deleted = Boolean.TRUE.equals(result);
        log.debug("Delete cache for key: {}, result: {}", key, deleted);
        return deleted;
    }

    /**
     * Delete multiple cache keys.
     *
     * @param keys collection of cache keys
     * @return number of keys deleted
     */
    public long delete(Collection<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return 0;
        }
        Long result = redisTemplate.delete(keys);
        long deleted = result != null ? result : 0;
        log.debug("Deleted {} cache keys", deleted);
        return deleted;
    }

    /**
     * Get multiple cached values.
     *
     * @param keys collection of cache keys
     * @param clazz the target class
     * @param <T> the type of the target class
     * @return list of cached values
     */
    public <T> List<T> multiGet(Collection<String> keys, Class<T> clazz) {
        if (!properties.getEnableCache()) {
            log.debug("Cache is disabled, returning empty list for keys");
            return new ArrayList<>();
        }
        List<Object> values = redisTemplate.opsForValue().multiGet(keys);
        if (values == null) {
            return new ArrayList<>();
        }
        List<T> results = new ArrayList<>();
        for (Object value : values) {
            if (value != null) {
                try {
                    T deserialized = objectMapper.readValue(value.toString(), clazz);
                    results.add(deserialized);
                } catch (JsonProcessingException e) {
                    log.error("Failed to deserialize value", e);
                }
            }
        }
        return results;
    }

    /**
     * Set multiple cache values with expiration time.
     *
     * @param map map of key-value pairs
     * @param expireSeconds expiration time in seconds
     */
    public void multiSet(Map<String, Object> map, long expireSeconds) {
        if (!properties.getEnableCache()) {
            log.debug("Cache is disabled, skipping multi set");
            return;
        }
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            set(entry.getKey(), entry.getValue(), expireSeconds);
        }
    }

    /**
     * Check if key exists.
     *
     * @param key the cache key
     * @return true if exists, false otherwise
     */
    public boolean hasKey(String key) {
        Boolean result = redisTemplate.hasKey(key);
        return Boolean.TRUE.equals(result);
    }

    /**
     * Set expiration time for a key.
     *
     * @param key the cache key
     * @param expireSeconds expiration time in seconds
     * @return true if expiration was set, false otherwise
     */
    public boolean expire(String key, long expireSeconds) {
        Boolean result = redisTemplate.expire(key, expireSeconds, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(result);
    }

    /**
     * Get remaining expiration time for a key.
     *
     * @param key the cache key
     * @return remaining time in seconds, -1 if key does not exist, -2 if no expiration
     */
    public long getExpire(String key) {
        Long result = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        return result != null ? result : -1;
    }
}
