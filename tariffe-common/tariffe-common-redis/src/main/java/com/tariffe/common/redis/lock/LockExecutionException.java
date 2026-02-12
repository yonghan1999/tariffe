package com.tariffe.common.redis.lock;

/**
 * Exception thrown when lock execution fails.
 */
public class LockExecutionException extends RuntimeException {

    public LockExecutionException(String message) {
        super(message);
    }

    public LockExecutionException(String message, Throwable cause) {
        super(message, cause);
    }

    public LockExecutionException(Throwable cause) {
        super("Failed to execute with lock", cause);
    }
}
