package com.tariffe.common.kafka.topic;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TDD测试用例: TopicConstants常量类
 */
@DisplayName("TopicConstants 常量测试")
class TopicConstantsTest {

    @Test
    @DisplayName("should_have_order_topics_when_class_loaded")
    void should_have_order_topics_when_class_loaded() {
        // When & Then
        assertThat(TopicConstants.ORDER_CREATED).isEqualTo("tariffe.order.created");
        assertThat(TopicConstants.ORDER_COMPLETED).isEqualTo("tariffe.order.completed");
        assertThat(TopicConstants.ORDER_FAILED).isEqualTo("tariffe.order.failed");
        assertThat(TopicConstants.ORDER_STATUS_CHANGED).isEqualTo("tariffe.order.status.changed");
    }

    @Test
    @DisplayName("should_have_callback_topics_when_class_loaded")
    void should_have_callback_topics_when_class_loaded() {
        // When & Then
        assertThat(TopicConstants.CALLBACK_TASK).isEqualTo("tariffe.callback.task");
        assertThat(TopicConstants.CALLBACK_RETRY).isEqualTo("tariffe.callback.retry");
        assertThat(TopicConstants.CALLBACK_DEAD_LETTER).isEqualTo("tariffe.callback.dead-letter");
    }

    @Test
    @DisplayName("should_have_account_topics_when_class_loaded")
    void should_have_account_topics_when_class_loaded() {
        // When & Then
        assertThat(TopicConstants.ACCOUNT_FROZEN).isEqualTo("tariffe.account.frozen");
        assertThat(TopicConstants.ACCOUNT_DEDUCTED).isEqualTo("tariffe.account.deducted");
        assertThat(TopicConstants.ACCOUNT_REFUNDED).isEqualTo("tariffe.account.refunded");
    }

    @Test
    @DisplayName("should_have_reconcile_topics_when_class_loaded")
    void should_have_reconcile_topics_when_class_loaded() {
        // When & Then
        assertThat(TopicConstants.RECONCILE_TASK).isEqualTo("tariffe.reconcile.task");
        assertThat(TopicConstants.RECONCILE_RESULT).isEqualTo("tariffe.reconcile.result");
    }

    @Test
    @DisplayName("should_have_notify_topics_when_class_loaded")
    void should_have_notify_topics_when_class_loaded() {
        // When & Then
        assertThat(TopicConstants.NOTIFY_MERCHANT).isEqualTo("tariffe.notify.merchant");
    }

    @Test
    @DisplayName("should_follow_naming_convention")
    void should_follow_naming_convention() {
        // When & Then
        assertThat(TopicConstants.ORDER_CREATED).startsWith("tariffe.");
        assertThat(TopicConstants.CALLBACK_TASK).startsWith("tariffe.");
        assertThat(TopicConstants.ACCOUNT_FROZEN).startsWith("tariffe.");
    }
}
