package com.tariffe.common.redis.lock;

import java.util.UUID;
import java.util.function.Supplier;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import com.tariffe.common.redis.config.TariffeRedisProperties;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Redis distributed lock implementation using Lua scripts.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisDistributedLock {
    private final RedisTemplate<String, Object> redisTemplate;
    private final TariffeRedisProperties properties;

    /**
     * Lua script for acquiring lock.
     * Returns 1 if lock acquired, 0 otherwise.
     */
    private static final String LOCK_SCRIPT =
            """
            if redis.call('setnx', KEYS[1], ARGV[1]) == 1 then
                redis.call('expire', KEYS[1], ARGV[2])
                return 1
            else
                return 0
            end
            """;

    /**
     * Lua script for releasing lock.
     * Returns 1 if lock released, 0 otherwise.
     */
    private static final String UNLOCK_SCRIPT =
            """
            if redis.call('get', KEYS[1]) == ARGV[1] then
                return redis.call('del', KEYS[1])
            else
                return 0
            end
            """;

    /**
     * Try to acquire a lock.
     *
     * @param lockKey the lock key
     * @param requestId unique identifier for this lock request
     * @param expireSeconds lock expiration time in seconds
     * @return true if lock acquired, false otherwise
     */
    public boolean tryLock(String lockKey, String requestId, long expireSeconds) {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(LOCK_SCRIPT, Long.class);
        Long result = redisTemplate.execute(
                script, java.util.Collections.singletonList(lockKey), requestId, String.valueOf(expireSeconds));

        boolean acquired = Long.valueOf(1L).equals(result);
        log.debug("Try lock for key: {}, requestId: {}, result: {}", lockKey, requestId, acquired);
        return acquired;
    }

    /**
     * Try to acquire a lock with wait time.
     *
     * @param lockKey the lock key
     * @param requestId unique identifier for this lock request
     * @param expireSeconds lock expiration time in seconds
     * @param waitMs maximum wait time in milliseconds
     * @return true if lock acquired, false otherwise
     */
    public boolean tryLock(String lockKey, String requestId, long expireSeconds, long waitMs) {
        long startTime = System.currentTimeMillis();
        long endTime = startTime + waitMs;

        while (System.currentTimeMillis() < endTime) {
            if (tryLock(lockKey, requestId, expireSeconds)) {
                log.debug(
                        "Lock acquired for key: {} after waiting {}ms",
                        lockKey,
                        System.currentTimeMillis() - startTime);
                return true;
            }

            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Thread interrupted while waiting for lock: {}", lockKey);
                return false;
            }
        }

        log.debug(
                "Failed to acquire lock for key: {} after waiting {}ms",
                lockKey,
                System.currentTimeMillis() - startTime);
        return false;
    }

    /**
     * Release a lock.
     *
     * @param lockKey the lock key
     * @param requestId unique identifier used when acquiring lock
     * @return true if lock released, false otherwise
     */
    public boolean unlock(String lockKey, String requestId) {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(UNLOCK_SCRIPT, Long.class);
        Long result = redisTemplate.execute(script, java.util.Collections.singletonList(lockKey), requestId);

        boolean released = Long.valueOf(1L).equals(result);
        log.debug("Unlock for key: {}, requestId: {}, result: {}", lockKey, requestId, released);
        return released;
    }

    /**
     * Execute a supplier with lock.
     *
     * @param lockKey the lock key
     * @param expireSeconds lock expiration time in seconds
     * @param supplier the supplier to execute
     * @param <T> the return type
     * @return the result from supplier
     * @throws LockExecutionException if lock cannot be acquired or execution fails
     */
    public <T> T executeWithLock(String lockKey, long expireSeconds, Supplier<T> supplier) {
        String requestId = UUID.randomUUID().toString();

        if (!tryLock(lockKey, requestId, expireSeconds)) {
            throw new LockExecutionException("Failed to acquire lock for key: " + lockKey);
        }

        try {
            return supplier.get();
        } catch (Exception e) {
            log.error("Exception during locked execution for key: {}", lockKey, e);
            throw new LockExecutionException(e);
        } finally {
            unlock(lockKey, requestId);
        }
    }

    /**
     * Execute a runnable with lock.
     *
     * @param lockKey the lock key
     * @param expireSeconds lock expiration time in seconds
     * @param runnable the runnable to execute
     * @throws LockExecutionException if lock cannot be acquired or execution fails
     */
    public void executeWithLock(String lockKey, long expireSeconds, Runnable runnable) {
        executeWithLock(lockKey, expireSeconds, () -> {
            runnable.run();
            return null;
        });
    }
}
