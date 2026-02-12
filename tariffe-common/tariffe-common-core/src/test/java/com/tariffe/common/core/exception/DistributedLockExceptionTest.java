package com.tariffe.common.core.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for DistributedLockException.
 */
class DistributedLockExceptionTest {

    @Test
    @DisplayName("should create exception with message")
    void should_createExceptionWithMessage() {
        // Given
        String message = "Failed to acquire lock";

        // When
        DistributedLockException exception = new DistributedLockException(message);

        // Then
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isNull();
    }

    @Test
    @DisplayName("should create exception with message and cause")
    void should_createExceptionWithMessageAndCause() {
        // Given
        String message = "Failed to acquire lock";
        Throwable cause = new RuntimeException("Connection timeout");

        // When
        DistributedLockException exception = new DistributedLockException(message, cause);

        // Then
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isEqualTo(cause);
    }
}
