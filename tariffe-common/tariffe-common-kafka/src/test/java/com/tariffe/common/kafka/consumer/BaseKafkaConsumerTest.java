package com.tariffe.common.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tariffe.common.kafka.message.KafkaMessage;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * TDD测试用例: BaseKafkaConsumer
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BaseKafkaConsumer 测试")
class BaseKafkaConsumerTest {

    private TestKafkaConsumer consumer;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        consumer = new TestKafkaConsumer(objectMapper);
    }

    @Test
    @DisplayName("should_consume_message_successfully_when_valid_record_received")
    void should_consume_message_successfully_when_valid_record_received() throws Exception {
        // Given
        String topic = "test.topic";
        String key = "test-key";

        // Create a KafkaMessage with TestPayload
        KafkaMessage<TestPayload> originalMessage = KafkaMessage.of(topic, key, new TestPayload("test", 123));
        String messageJson = objectMapper.writeValueAsString(originalMessage);

        ConsumerRecord<String, String> record = new ConsumerRecord<>(topic, 0, 0L, key, messageJson);

        // When & Then
        assertThatCode(() -> consumer.consume(record)).doesNotThrowAnyException();
        assertThat(consumer.getLastMessage()).isNotNull();
        assertThat(consumer.getLastMessage().getPayload()).isNotNull();
    }

    @Test
    @DisplayName("should_handle_error_when_invalid_json_received")
    void should_handle_error_when_invalid_json_received() {
        // Given
        String topic = "test.topic";
        String key = "test-key";
        String invalidJson = "invalid-json";

        ConsumerRecord<String, String> record = new ConsumerRecord<>(topic, 0, 0L, key, invalidJson);

        // When & Then - 不应该抛出异常，错误应该被处理
        assertThatCode(() -> consumer.consume(record)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("should_get_correct_topics_from_consumer")
    void should_get_correct_topics_from_consumer() {
        // When
        String[] topics = consumer.getTopics();

        // Then
        assertThat(topics).containsExactly("test.topic.1", "test.topic.2");
    }

    @Test
    @DisplayName("should_get_correct_message_type")
    void should_get_correct_message_type() {
        // When
        Class<?> messageType = consumer.getMessageType();

        // Then
        assertThat(messageType).isEqualTo(TestPayload.class);
    }

    /**
     * 测试用的消费者实现
     */
    static class TestKafkaConsumer extends BaseKafkaConsumer<TestPayload> {

        private KafkaMessage<TestPayload> lastMessage;

        public TestKafkaConsumer(ObjectMapper objectMapper) {
            super(objectMapper);
        }

        @Override
        protected void handleMessage(KafkaMessage<TestPayload> message) {
            this.lastMessage = message;
        }

        @Override
        protected String[] getTopics() {
            return new String[]{"test.topic.1", "test.topic.2"};
        }

        @Override
        protected Class<TestPayload> getMessageType() {
            return TestPayload.class;
        }

        public KafkaMessage<TestPayload> getLastMessage() {
            return lastMessage;
        }
    }

    /**
     * 测试用的Payload类
     */
    static class TestPayload {
        private String name;
        private Integer value;

        public TestPayload() {}

        public TestPayload(String name, Integer value) {
            this.name = name;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getValue() {
            return value;
        }

        public void setValue(Integer value) {
            this.value = value;
        }
    }
}
