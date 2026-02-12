package com.tariffe.common.kafka.message;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TDD测试用例: MessageHeaders常量类
 */
@DisplayName("MessageHeaders 常量测试")
class MessageHeadersTest {

    @Test
    @DisplayName("should_have_message_id_constant_when_class_loaded")
    void should_have_message_id_constant_when_class_loaded() {
        // When & Then
        assertThat(MessageHeaders.MESSAGE_ID).isEqualTo("messageId");
    }

    @Test
    @DisplayName("should_have_correlation_id_constant_when_class_loaded")
    void should_have_correlation_id_constant_when_class_loaded() {
        // When & Then
        assertThat(MessageHeaders.CORRELATION_ID).isEqualTo("correlationId");
    }

    @Test
    @DisplayName("should_have_source_constant_when_class_loaded")
    void should_have_source_constant_when_class_loaded() {
        // When & Then
        assertThat(MessageHeaders.SOURCE).isEqualTo("source");
    }

    @Test
    @DisplayName("should_have_version_constant_when_class_loaded")
    void should_have_version_constant_when_class_loaded() {
        // When & Then
        assertThat(MessageHeaders.VERSION).isEqualTo("version");
    }

    @Test
    @DisplayName("should_have_timestamp_constant_when_class_loaded")
    void should_have_timestamp_constant_when_class_loaded() {
        // When & Then
        assertThat(MessageHeaders.TIMESTAMP).isEqualTo("timestamp");
    }

    @Test
    @DisplayName("should_have_trace_id_constant_when_class_loaded")
    void should_have_trace_id_constant_when_class_loaded() {
        // When & Then
        assertThat(MessageHeaders.TRACE_ID).isEqualTo("traceId");
    }

    @Test
    @DisplayName("should_have_retry_count_constant_when_class_loaded")
    void should_have_retry_count_constant_when_class_loaded() {
        // When & Then
        assertThat(MessageHeaders.RETRY_COUNT).isEqualTo("retryCount");
    }
}
