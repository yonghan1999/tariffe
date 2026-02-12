package com.tariffe.common.core.enums;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for OrderStatus enum.
 */
class OrderStatusTest {

    @Test
    @DisplayName("Should allow transition from CREATED to PENDING")
    void should_allow_transition_from_created_to_pending() {
        assertThat(OrderStatus.CREATED.canTransitionTo(OrderStatus.PENDING)).isTrue();
    }

    @Test
    @DisplayName("Should allow transition from CREATED to FAILED")
    void should_allow_transition_from_created_to_failed() {
        assertThat(OrderStatus.CREATED.canTransitionTo(OrderStatus.FAILED)).isTrue();
    }

    @Test
    @DisplayName("Should allow transition from CREATED to CANCELLED")
    void should_allow_transition_from_created_to_cancelled() {
        assertThat(OrderStatus.CREATED.canTransitionTo(OrderStatus.CANCELLED)).isTrue();
    }

    @Test
    @DisplayName("Should not allow transition from CREATED to SUCCESS")
    void should_not_allow_transition_from_created_to_success() {
        assertThat(OrderStatus.CREATED.canTransitionTo(OrderStatus.SUCCESS)).isFalse();
    }

    @Test
    @DisplayName("Should allow transition from PENDING to PROCESSING")
    void should_allow_transition_from_pending_to_processing() {
        assertThat(OrderStatus.PENDING.canTransitionTo(OrderStatus.PROCESSING)).isTrue();
    }

    @Test
    @DisplayName("Should allow transition from PROCESSING to SUCCESS")
    void should_allow_transition_from_processing_to_success() {
        assertThat(OrderStatus.PROCESSING.canTransitionTo(OrderStatus.SUCCESS)).isTrue();
    }

    @Test
    @DisplayName("Should not allow transition from SUCCESS to any status")
    void should_not_allow_transition_from_success() {
        assertThat(OrderStatus.SUCCESS.canTransitionTo(OrderStatus.PENDING)).isFalse();
        assertThat(OrderStatus.SUCCESS.canTransitionTo(OrderStatus.FAILED)).isFalse();
        assertThat(OrderStatus.SUCCESS.canTransitionTo(OrderStatus.PROCESSING)).isFalse();
    }

    @Test
    @DisplayName("Should identify SUCCESS as final status")
    void should_identify_success_as_final_status() {
        assertThat(OrderStatus.SUCCESS.isFinalStatus()).isTrue();
    }

    @Test
    @DisplayName("Should identify FAILED as final status")
    void should_identify_failed_as_final_status() {
        assertThat(OrderStatus.FAILED.isFinalStatus()).isTrue();
    }

    @Test
    @DisplayName("Should identify CANCELLED as final status")
    void should_identify_cancelled_as_final_status() {
        assertThat(OrderStatus.CANCELLED.isFinalStatus()).isTrue();
    }

    @Test
    @DisplayName("Should not identify CREATED as final status")
    void should_not_identify_created_as_final_status() {
        assertThat(OrderStatus.CREATED.isFinalStatus()).isFalse();
    }

    @Test
    @DisplayName("Should identify FAILED as failure status")
    void should_identify_failed_as_failure_status() {
        assertThat(OrderStatus.FAILED.isFailureStatus()).isTrue();
    }

    @Test
    @DisplayName("Should identify CANCELLED as failure status")
    void should_identify_cancelled_as_failure_status() {
        assertThat(OrderStatus.CANCELLED.isFailureStatus()).isTrue();
    }

    @Test
    @DisplayName("Should not identify SUCCESS as failure status")
    void should_not_identify_success_as_failure_status() {
        assertThat(OrderStatus.SUCCESS.isFailureStatus()).isFalse();
    }

    @Test
    @DisplayName("Should identify TIMEOUT as retryable")
    void should_identify_timeout_as_retryable() {
        assertThat(OrderStatus.TIMEOUT.isRetryable()).isTrue();
    }

    @Test
    @DisplayName("Should identify PENDING as retryable")
    void should_identify_pending_as_retryable() {
        assertThat(OrderStatus.PENDING.isRetryable()).isTrue();
    }

    @Test
    @DisplayName("Should not identify SUCCESS as retryable")
    void should_not_identify_success_as_retryable() {
        assertThat(OrderStatus.SUCCESS.isRetryable()).isFalse();
    }

    @Test
    @DisplayName("Should return allowed transitions for CREATED")
    void should_return_allowed_transitions_for_created() {
        Set<OrderStatus> transitions = OrderStatus.CREATED.getAllowedTransitions();
        assertThat(transitions)
                .containsExactlyInAnyOrder(OrderStatus.PENDING, OrderStatus.FAILED, OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("Should return empty transitions for SUCCESS")
    void should_return_empty_transitions_for_success() {
        Set<OrderStatus> transitions = OrderStatus.SUCCESS.getAllowedTransitions();
        assertThat(transitions).isEmpty();
    }
}
