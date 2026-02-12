package com.tariffe.common.database.optimistic;

import com.tariffe.common.core.exception.OptimisticLockException;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

/**
 * Template for executing operations with optimistic lock retry logic.
 */
@Slf4j
@Component
public class OptimisticLockTemplate {

    /**
     * Default maximum retry attempts.
     */
    private static final int DEFAULT_MAX_RETRIES = 3;

    /**
     * Default delay between retries in milliseconds.
     */
    private static final long DEFAULT_RETRY_DELAY_MS = 100;

    /**
     * Execute an operation with default retry count.
     *
     * @param operation the operation to execute
     * @param <T>       the return type
     * @return the result of the operation
     * @throws OptimisticLockException if all retries fail
     */
    public <T> T executeWithRetry(Supplier<T> operation) {
        return executeWithRetry(DEFAULT_MAX_RETRIES, operation);
    }

    /**
     * Execute an operation with specified retry count.
     *
     * @param maxRetries the maximum number of retry attempts
     * @param operation  the operation to execute
     * @param <T>        the return type
     * @return the result of the operation
     * @throws OptimisticLockException if all retries fail
     */
    public <T> T executeWithRetry(int maxRetries, Supplier<T> operation) {
        return executeWithRetry(maxRetries, DEFAULT_RETRY_DELAY_MS, operation);
    }

    /**
     * Execute an operation with specified retry count and delay.
     *
     * @param maxRetries   the maximum number of retry attempts
     * @param retryDelayMs the delay between retries in milliseconds
     * @param operation    the operation to execute
     * @param <T>          the return type
     * @return the result of the operation
     * @throws OptimisticLockException if all retries fail
     */
    public <T> T executeWithRetry(int maxRetries, long retryDelayMs, Supplier<T> operation) {
        if (operation == null) {
            throw new IllegalArgumentException("Operation cannot be null");
        }

        if (maxRetries <= 0) {
            maxRetries = DEFAULT_MAX_RETRIES;
        }

        OptimisticLockException lastException = null;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                return operation.get();
            } catch (OptimisticLockingFailureException e) {
                log.warn("Optimistic lock failure on attempt {}/{}: {}",
                        attempt, maxRetries, e.getMessage());
                lastException = new OptimisticLockException(
                        "Optimistic lock failed on attempt " + attempt, e);

                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(retryDelayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new OptimisticLockException("Interrupted during retry delay", ie);
                    }
                }
            }
        }

        log.error("Optimistic lock failed after {} attempts", maxRetries);
        throw lastException != null ? lastException :
                new OptimisticLockException("Optimistic lock failed after " + maxRetries + " attempts");
    }

    /**
     * Execute a void operation with default retry count.
     *
     * @param operation the operation to execute
     * @throws OptimisticLockException if all retries fail
     */
    public void executeVoidWithRetry(Runnable operation) {
        executeVoidWithRetry(DEFAULT_MAX_RETRIES, operation);
    }

    /**
     * Execute a void operation with specified retry count.
     *
     * @param maxRetries the maximum number of retry attempts
     * @param operation  the operation to execute
     * @throws OptimisticLockException if all retries fail
     */
    public void executeVoidWithRetry(int maxRetries, Runnable operation) {
        executeWithRetry(maxRetries, () -> {
            operation.run();
            return null;
        });
    }
}
