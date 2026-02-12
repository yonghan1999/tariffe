package com.tariffe.common.api.response;

/**
 * Error code interface for API responses.
 * All error codes should implement this interface to provide consistent error handling.
 */
public interface ErrorCode {

    /**
     * Get the error code.
     *
     * @return the error code string
     */
    String getCode();

    /**
     * Get the error message.
     *
     * @return the error message
     */
    String getMessage();
}
