package com.tariffe.common.core.enums;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for FreezeStatus enum.
 */
class FreezeStatusTest {

    @Test
    @DisplayName("Should allow transition from FROZEN to DEDUCTED")
    void should_allow_transition_from_frozen_to_deducted() {
        assertThat(FreezeStatus.FROZEN.canTransitionTo(FreezeStatus.DEDUCTED)).isTrue();
    }

    @Test
    @DisplayName("Should allow transition from FROZEN to REFUNDED")
    void should_allow_transition_from_frozen_to_refunded() {
        assertThat(FreezeStatus.FROZEN.canTransitionTo(FreezeStatus.REFUNDED)).isTrue();
    }

    @Test
    @DisplayName("Should allow transition from FROZEN to PARTIAL_REFUND")
    void should_allow_transition_from_frozen_to_partial_refund() {
        assertThat(FreezeStatus.FROZEN.canTransitionTo(FreezeStatus.PARTIAL_REFUND))
                .isTrue();
    }

    @Test
    @DisplayName("Should not allow transition from FROZEN to FROZEN")
    void should_not_allow_transition_from_frozen_to_frozen() {
        assertThat(FreezeStatus.FROZEN.canTransitionTo(FreezeStatus.FROZEN)).isFalse();
    }

    @Test
    @DisplayName("Should not allow transition from DEDUCTED to REFUNDED")
    void should_not_allow_transition_from_deducted_to_refunded() {
        assertThat(FreezeStatus.DEDUCTED.canTransitionTo(FreezeStatus.REFUNDED)).isFalse();
    }

    @Test
    @DisplayName("Should allow transition from DEDUCTED to PARTIAL_REFUND")
    void should_allow_transition_from_deducted_to_partial_refund() {
        assertThat(FreezeStatus.DEDUCTED.canTransitionTo(FreezeStatus.PARTIAL_REFUND))
                .isTrue();
    }

    @Test
    @DisplayName("Should identify REFUNDED as final status")
    void should_identify_refunded_as_final_status() {
        assertThat(FreezeStatus.REFUNDED.isFinal()).isTrue();
    }

    @Test
    @DisplayName("Should identify PARTIAL_REFUND as final status")
    void should_identify_partial_refund_as_final_status() {
        assertThat(FreezeStatus.PARTIAL_REFUND.isFinal()).isTrue();
    }

    @Test
    @DisplayName("Should not identify FROZEN as final status")
    void should_not_identify_frozen_as_final_status() {
        assertThat(FreezeStatus.FROZEN.isFinal()).isFalse();
    }

    @Test
    @DisplayName("Should identify DEDUCTED as deducted status")
    void should_identify_deducted_as_deducted_status() {
        assertThat(FreezeStatus.DEDUCTED.isDeducted()).isTrue();
    }

    @Test
    @DisplayName("Should identify PARTIAL_REFUND as deducted status")
    void should_identify_partial_refund_as_deducted_status() {
        assertThat(FreezeStatus.PARTIAL_REFUND.isDeducted()).isTrue();
    }

    @Test
    @DisplayName("Should not identify FROZEN as deducted status")
    void should_not_identify_frozen_as_deducted_status() {
        assertThat(FreezeStatus.FROZEN.isDeducted()).isFalse();
    }

    @Test
    @DisplayName("Should not allow any transition from REFUNDED")
    void should_not_allow_any_transition_from_refunded() {
        assertThat(FreezeStatus.REFUNDED.canTransitionTo(FreezeStatus.FROZEN)).isFalse();
        assertThat(FreezeStatus.REFUNDED.canTransitionTo(FreezeStatus.DEDUCTED)).isFalse();
    }
}
