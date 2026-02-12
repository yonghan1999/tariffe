package com.tariffe.common.database.lock;

import com.tariffe.common.core.exception.DistributedLockException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.function.Supplier;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Database-based distributed lock implementation.
 * Uses PostgreSQL advisory locks or a dedicated lock table for distributed locking.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseDistributedLock {

    private static final String ACQUIRE_LOCK_SQL =
            "INSERT INTO tb_distributed_lock (lock_key, holder_id, expire_time, created_at) " +
            "VALUES (?, ?, ?, CURRENT_TIMESTAMP) " +
            "ON CONFLICT (lock_key) DO UPDATE " +
            "SET holder_id = EXCLUDED.holder_id, expire_time = EXCLUDED.expire_time " +
            "WHERE tb_distributed_lock.expire_time < CURRENT_TIMESTAMP " +
            "RETURNING holder_id";

    private static final String RELEASE_LOCK_SQL =
            "DELETE FROM tb_distributed_lock WHERE lock_key = ? AND holder_id = ?";

    private static final String CHECK_LOCK_SQL =
            "SELECT holder_id FROM tb_distributed_lock WHERE lock_key = ? AND expire_time > CURRENT_TIMESTAMP";

    private final DataSource dataSource;

    /**
     * Try to acquire a distributed lock.
     *
     * @param lockKey      the unique lock key
     * @param holderId     the holder identifier (should be unique per request/thread)
     * @param expireSeconds the lock expiration time in seconds
     * @return true if the lock was acquired successfully
     */
    public boolean tryLock(String lockKey, String holderId, int expireSeconds) {
        try (PreparedStatement ps = dataSource.getConnection().prepareStatement(ACQUIRE_LOCK_SQL)) {
            Timestamp expireTime = Timestamp.from(
                    Instant.now().plus(expireSeconds, ChronoUnit.SECONDS));

            ps.setString(1, lockKey);
            ps.setString(2, holderId);
            ps.setTimestamp(3, expireTime);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String acquiredHolder = rs.getString(1);
                    boolean acquired = holderId.equals(acquiredHolder);
                    if (acquired) {
                        log.debug("Successfully acquired lock: key={}, holder={}", lockKey, holderId);
                    } else {
                        log.debug("Failed to acquire lock: key={}, holder={}, currentHolder={}",
                                lockKey, holderId, acquiredHolder);
                    }
                    return acquired;
                }
            }
        } catch (Exception e) {
            log.error("Error acquiring lock: key={}, holder={}", lockKey, holderId, e);
            throw new DistributedLockException("Failed to acquire lock: " + lockKey, e);
        }
        return false;
    }

    /**
     * Release a distributed lock.
     *
     * @param lockKey  the lock key
     * @param holderId the holder identifier
     * @return true if the lock was released successfully
     */
    public boolean unlock(String lockKey, String holderId) {
        try (PreparedStatement ps = dataSource.getConnection().prepareStatement(RELEASE_LOCK_SQL)) {
            ps.setString(1, lockKey);
            ps.setString(2, holderId);

            int rows = ps.executeUpdate();
            boolean released = rows > 0;
            if (released) {
                log.debug("Successfully released lock: key={}, holder={}", lockKey, holderId);
            } else {
                log.warn("Failed to release lock (not held): key={}, holder={}", lockKey, holderId);
            }
            return released;
        } catch (Exception e) {
            log.error("Error releasing lock: key={}, holder={}", lockKey, holderId, e);
            throw new DistributedLockException("Failed to release lock: " + lockKey, e);
        }
    }

    /**
     * Execute a supplier with a distributed lock.
     * The lock is automatically released after execution.
     *
     * @param lockKey       the lock key
     * @param expireSeconds the lock expiration time in seconds
     * @param supplier      the supplier to execute
     * @param <T>           the return type
     * @return the result from the supplier
     * @throws DistributedLockException if the lock cannot be acquired
     */
    public <T> T executeWithLock(String lockKey, int expireSeconds, Supplier<T> supplier) {
        String holderId = UUID.randomUUID().toString();

        boolean acquired = tryLock(lockKey, holderId, expireSeconds);
        if (!acquired) {
            throw new DistributedLockException("Failed to acquire lock: " + lockKey);
        }

        try {
            return supplier.get();
        } finally {
            unlock(lockKey, holderId);
        }
    }

    /**
     * Execute a runnable with a distributed lock.
     * The lock is automatically released after execution.
     *
     * @param lockKey       the lock key
     * @param expireSeconds the lock expiration time in seconds
     * @param runnable      the runnable to execute
     * @throws DistributedLockException if the lock cannot be acquired
     */
    public void executeWithLock(String lockKey, int expireSeconds, Runnable runnable) {
        executeWithLock(lockKey, expireSeconds, () -> {
            runnable.run();
            return null;
        });
    }

    /**
     * Check if a lock is currently held.
     *
     * @param lockKey the lock key
     * @return true if the lock is held (not expired)
     */
    public boolean isLocked(String lockKey) {
        try (PreparedStatement ps = dataSource.getConnection().prepareStatement(CHECK_LOCK_SQL)) {
            ps.setString(1, lockKey);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            log.error("Error checking lock: key={}", lockKey, e);
            return false;
        }
    }

    /**
     * Try to acquire a lock with a generated holder ID.
     *
     * @param lockKey       the lock key
     * @param expireSeconds the lock expiration time in seconds
     * @return the holder ID if acquired, null otherwise
     */
    public String tryLockWithGeneratedHolder(String lockKey, int expireSeconds) {
        String holderId = UUID.randomUUID().toString();
        if (tryLock(lockKey, holderId, expireSeconds)) {
            return holderId;
        }
        return null;
    }
}
