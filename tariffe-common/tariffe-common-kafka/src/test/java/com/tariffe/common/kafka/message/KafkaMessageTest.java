package com.tariffe.common.kafka.message;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TDD测试用例: KafkaMessage统一消息封装
 */
@DisplayName("KafkaMessage 消息封装测试")
class KafkaMessageTest {

    @Test
    @DisplayName("should_create_message_with_topic_and_payload_when_of_method_called")
    void should_create_message_with_topic_and_payload_when_of_method_called() {
        // Given
        String topic = "test.topic";
        String payload = "test-payload";

        // When
        KafkaMessage<String> message = KafkaMessage.of(topic, payload);

        // Then
        assertThat(message).isNotNull();
        assertThat(message.getTopic()).isEqualTo(topic);
        assertThat(message.getPayload()).isEqualTo(payload);
        assertThat(message.getMessageId()).isNotBlank();
        assertThat(message.getTimestamp()).isNotNull();
        assertThat(message.getVersion()).isEqualTo(1);
    }

    @Test
    @DisplayName("should_create_message_with_key_when_of_method_called_with_key")
    void should_create_message_with_key_when_of_method_called_with_key() {
        // Given
        String topic = "test.topic";
        String key = "test-key";
        String payload = "test-payload";

        // When
        KafkaMessage<String> message = KafkaMessage.of(topic, key, payload);

        // Then
        assertThat(message.getKey()).isEqualTo(key);
        assertThat(message.getTopic()).isEqualTo(topic);
        assertThat(message.getPayload()).isEqualTo(payload);
    }

    @Test
    @DisplayName("should_generate_unique_message_id_when_creating_messages")
    void should_generate_unique_message_id_when_creating_messages() {
        // Given
        String topic = "test.topic";
        String payload = "test-payload";

        // When
        KafkaMessage<String> message1 = KafkaMessage.of(topic, payload);
        KafkaMessage<String> message2 = KafkaMessage.of(topic, payload);

        // Then
        assertThat(message1.getMessageId()).isNotEqualTo(message2.getMessageId());
    }

    @Test
    @DisplayName("should_set_timestamp_to_current_time_when_creating_message")
    void should_set_timestamp_to_current_time_when_creating_message() {
        // Given
        String topic = "test.topic";
        String payload = "test-payload";
        long beforeCreation = System.currentTimeMillis();

        // When
        KafkaMessage<String> message = KafkaMessage.of(topic, payload);
        long afterCreation = System.currentTimeMillis();

        // Then
        assertThat(message.getTimestamp()).isGreaterThanOrEqualTo(beforeCreation);
        assertThat(message.getTimestamp()).isLessThanOrEqualTo(afterCreation);
    }

    @Test
    @DisplayName("should_add_header_when_addHeader_method_called")
    void should_add_header_when_addHeader_method_called() {
        // Given
        String topic = "test.topic";
        String payload = "test-payload";
        KafkaMessage<String> message = KafkaMessage.of(topic, payload);

        // When
        message.addHeader("customHeader", "customValue");

        // Then
        assertThat(message.getHeaders()).containsEntry("customHeader", "customValue");
    }

    @Test
    @DisplayName("should_create_message_with_headers_when_using_builder")
    void should_create_message_with_headers_when_using_builder() {
        // Given
        String topic = "test.topic";
        String key = "test-key";
        String payload = "test-payload";
        Map<String, String> headers = new HashMap<>();
        headers.put("header1", "value1");
        headers.put("header2", "value2");

        // When
        KafkaMessage<String> message = KafkaMessage.<String>builder()
                .topic(topic)
                .key(key)
                .payload(payload)
                .headers(headers)
                .version(2)
                .build();

        // Then
        assertThat(message.getTopic()).isEqualTo(topic);
        assertThat(message.getKey()).isEqualTo(key);
        assertThat(message.getPayload()).isEqualTo(payload);
        assertThat(message.getHeaders()).hasSize(2);
        assertThat(message.getVersion()).isEqualTo(2);
    }

    @Test
    @DisplayName("should_return_message_id_when_toString_called")
    void should_return_message_id_when_toString_called() {
        // Given
        String topic = "test.topic";
        String payload = "test-payload";
        KafkaMessage<String> message = KafkaMessage.of(topic, payload);

        // When
        String toString = message.toString();

        // Then
        assertThat(toString).contains(topic);
        assertThat(toString).contains(message.getMessageId());
    }

    @Test
    @DisplayName("should_support_generic_payload_type")
    void should_support_generic_payload_type() {
        // Given
        String topic = "test.topic";
        TestPayload testPayload = new TestPayload("data1", 123);

        // When
        KafkaMessage<TestPayload> message = KafkaMessage.of(topic, testPayload);

        // Then
        assertThat(message.getPayload()).isInstanceOf(TestPayload.class);
        assertThat(message.getPayload().getName()).isEqualTo("data1");
        assertThat(message.getPayload().getValue()).isEqualTo(123);
    }

    @Test
    @DisplayName("should_have_default_version_when_not_specified")
    void should_have_default_version_when_not_specified() {
        // Given
        String topic = "test.topic";
        String payload = "test-payload";

        // When
        KafkaMessage<String> message = KafkaMessage.of(topic, payload);

        // Then
        assertThat(message.getVersion()).isEqualTo(1);
    }

    /**
     * 测试用的Payload类
     */
    static class TestPayload {
        private final String name;
        private final Integer value;

        public TestPayload(String name, Integer value) {
            this.name = name;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public Integer getValue() {
            return value;
        }
    }
}
