package com.tariffe.common.database.optimistic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.tariffe.common.core.exception.OptimisticLockException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;

/**
 * Unit tests for OptimisticLockTemplate.
 */
@ExtendWith(MockitoExtension.class)
class OptimisticLockTemplateTest {

    private OptimisticLockTemplate template;

    @BeforeEach
    void setUp() {
        template = new OptimisticLockTemplate();
    }

    @Test
    @DisplayName("should execute operation successfully on first attempt")
    void should_executeOperationSuccessfully_onFirstAttempt() {
        // Given
        String expectedResult = "success";

        // When
        String result = template.executeWithRetry(() -> expectedResult);

        // Then
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    @DisplayName("should retry on optimistic lock failure")
    void should_retryOnOptimisticLockFailure() {
        // Given
        int[] attemptCount = {0};
        String expectedResult = "success";

        // When
        String result = template.executeWithRetry(3, () -> {
            attemptCount[0]++;
            if (attemptCount[0] < 3) {
                throw new OptimisticLockingFailureException("Version mismatch");
            }
            return expectedResult;
        });

        // Then
        assertThat(result).isEqualTo(expectedResult);
        assertThat(attemptCount[0]).isEqualTo(3);
    }

    @Test
    @DisplayName("should throw exception after max retries")
    void should_throwExceptionAfterMaxRetries() {
        // Given
        int maxRetries = 3;

        // When / Then
        assertThatThrownBy(() -> template.executeWithRetry(maxRetries, () -> {
            throw new OptimisticLockingFailureException("Version mismatch");
        }))
                .isInstanceOf(OptimisticLockException.class)
                .hasMessageContaining("attempt " + maxRetries);
    }

    @Test
    @DisplayName("should throw exception for null operation")
    void should_throwExceptionForNullOperation() {
        // When / Then
        assertThatThrownBy(() -> template.executeWithRetry(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Operation cannot be null");
    }

    @Test
    @DisplayName("should use default retry count when invalid max retries provided")
    void should_useDefaultRetryCount_when_invalidMaxRetriesProvided() {
        // Given
        int[] attemptCount = {0};

        // When / Then
        assertThatThrownBy(() -> template.executeWithRetry(0, () -> {
            attemptCount[0]++;
            throw new OptimisticLockingFailureException("Version mismatch");
        }))
                .isInstanceOf(OptimisticLockException.class);

        assertThat(attemptCount[0]).isEqualTo(3); // Default is 3
    }

    @Test
    @DisplayName("should use default retry count when negative max retries provided")
    void should_useDefaultRetryCount_when_negativeMaxRetriesProvided() {
        // Given
        int[] attemptCount = {0};

        // When / Then
        assertThatThrownBy(() -> template.executeWithRetry(-1, () -> {
            attemptCount[0]++;
            throw new OptimisticLockingFailureException("Version mismatch");
        }))
                .isInstanceOf(OptimisticLockException.class);

        assertThat(attemptCount[0]).isEqualTo(3); // Default is 3
    }

    @Test
    @DisplayName("should execute void operation successfully")
    void should_executeVoidOperationSuccessfully() {
        // Given
        boolean[] executed = {false};

        // When
        template.executeVoidWithRetry(() -> executed[0] = true);

        // Then
        assertThat(executed[0]).isTrue();
    }

    @Test
    @DisplayName("should retry void operation on failure")
    void should_retryVoidOperationOnFailure() {
        // Given
        int[] attemptCount = {0};

        // When
        template.executeVoidWithRetry(3, () -> {
            attemptCount[0]++;
            if (attemptCount[0] < 3) {
                throw new OptimisticLockingFailureException("Version mismatch");
            }
        });

        // Then
        assertThat(attemptCount[0]).isEqualTo(3);
    }

    @Test
    @DisplayName("should throw exception for void operation after max retries")
    void should_throwExceptionForVoidOperationAfterMaxRetries() {
        // When / Then
        assertThatThrownBy(() -> template.executeVoidWithRetry(2, () -> {
            throw new OptimisticLockingFailureException("Version mismatch");
        }))
                .isInstanceOf(OptimisticLockException.class);
    }

    @Test
    @DisplayName("should preserve original exception as cause")
    void should_preserveOriginalExceptionAsCause() {
        // Given
        OptimisticLockingFailureException originalException =
                new OptimisticLockingFailureException("Original error");

        // When / Then
        assertThatThrownBy(() -> template.executeWithRetry(1, () -> {
            throw originalException;
        }))
                .isInstanceOf(OptimisticLockException.class)
                .hasCauseInstanceOf(OptimisticLockingFailureException.class);
    }

    @Test
    @DisplayName("should execute with custom retry delay")
    void should_executeWithCustomRetryDelay() {
        // Given
        int[] attemptCount = {0};
        long startTime = System.currentTimeMillis();

        // When
        template.executeWithRetry(2, 10L, () -> {
            attemptCount[0]++;
            if (attemptCount[0] < 2) {
                throw new OptimisticLockingFailureException("Version mismatch");
            }
            return "success";
        });

        // Then
        long duration = System.currentTimeMillis() - startTime;
        assertThat(attemptCount[0]).isEqualTo(2);
        // Should have at least 10ms delay between retries
        assertThat(duration).isGreaterThanOrEqualTo(10L);
    }
}
