package com.tariffe.common.core.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for OptimisticLockException.
 */
class OptimisticLockExceptionTest {

    @Test
    @DisplayName("should create exception with message")
    void should_createExceptionWithMessage() {
        // Given
        String message = "Optimistic lock failed";

        // When
        OptimisticLockException exception = new OptimisticLockException(message);

        // Then
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isNull();
    }

    @Test
    @DisplayName("should create exception with message and cause")
    void should_createExceptionWithMessageAndCause() {
        // Given
        String message = "Optimistic lock failed";
        Throwable cause = new RuntimeException("Version mismatch");

        // When
        OptimisticLockException exception = new OptimisticLockException(message, cause);

        // Then
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isEqualTo(cause);
    }
}
