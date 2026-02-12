package com.tariffe.common.kafka.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tariffe.common.kafka.message.KafkaMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.SettableListenableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * TDD测试用例: KafkaProducerService
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("KafkaProducerService 测试")
class KafkaProducerServiceTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    private KafkaProducerService producerService;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        producerService = new KafkaProducerService(kafkaTemplate, objectMapper);
    }

    @Test
    @DisplayName("should_send_message_successfully_when_send_with_topic_and_payload")
    void should_send_message_successfully_when_send_with_topic_and_payload() throws Exception {
        // Given
        String topic = "test.topic";
        TestPayload payload = new TestPayload("data1", 123);
        String payloadJson = objectMapper.writeValueAsString(payload);

        SettableListenableFuture<SendResult<String, String>> future = new SettableListenableFuture<>();
        future.set(mock(SendResult.class));
        when(kafkaTemplate.send(eq(topic), eq(payloadJson))).thenReturn(future);

        // When
        ListenableFuture<SendResult<String, String>> result = producerService.send(topic, payload);

        // Then
        assertThat(result).isNotNull();
        verify(kafkaTemplate).send(eq(topic), eq(payloadJson));
    }

    @Test
    @DisplayName("should_send_message_with_key_when_send_with_topic_key_and_payload")
    void should_send_message_with_key_when_send_with_topic_key_and_payload() throws Exception {
        // Given
        String topic = "test.topic";
        String key = "test-key";
        TestPayload payload = new TestPayload("data1", 123);
        String payloadJson = objectMapper.writeValueAsString(payload);

        SettableListenableFuture<SendResult<String, String>> future = new SettableListenableFuture<>();
        future.set(mock(SendResult.class));
        when(kafkaTemplate.send(eq(topic), eq(key), eq(payloadJson))).thenReturn(future);

        // When
        ListenableFuture<SendResult<String, String>> result = producerService.send(topic, key, payload);

        // Then
        assertThat(result).isNotNull();
        verify(kafkaTemplate).send(eq(topic), eq(key), eq(payloadJson));
    }

    @Test
    @DisplayName("should_send_kafka_message_when_send_with_message_object")
    void should_send_kafka_message_when_send_with_message_object() throws Exception {
        // Given
        String topic = "test.topic";
        String key = "test-key";
        TestPayload payload = new TestPayload("data1", 123);

        KafkaMessage<TestPayload> message = KafkaMessage.<TestPayload>builder()
                .topic(topic)
                .key(key)
                .payload(payload)
                .build();

        SettableListenableFuture<SendResult<String, String>> future = new SettableListenableFuture<>();
        future.set(mock(SendResult.class));
        when(kafkaTemplate.send(eq(topic), eq(key), anyString())).thenReturn(future);

        // When
        ListenableFuture<SendResult<String, String>> result = producerService.send(message);

        // Then
        assertThat(result).isNotNull();
        verify(kafkaTemplate).send(eq(topic), eq(key), anyString());
    }

    @Test
    @DisplayName("should_send_message_to_specific_partition_when_partition_specified")
    void should_send_message_to_specific_partition_when_partition_specified() throws Exception {
        // Given
        String topic = "test.topic";
        Integer partition = 0;
        String key = "test-key";
        TestPayload payload = new TestPayload("data1", 123);
        String payloadJson = objectMapper.writeValueAsString(payload);

        SettableListenableFuture<SendResult<String, String>> future = new SettableListenableFuture<>();
        future.set(mock(SendResult.class));
        when(kafkaTemplate.send(eq(topic), eq(partition), eq(key), eq(payloadJson))).thenReturn(future);

        // When
        ListenableFuture<SendResult<String, String>> result = producerService.send(topic, partition, key, payload);

        // Then
        assertThat(result).isNotNull();
        verify(kafkaTemplate).send(eq(topic), eq(partition), eq(key), eq(payloadJson));
    }

    @Test
    @DisplayName("should_throw_exception_when_send_sync_fails")
    void should_throw_exception_when_send_sync_fails() throws Exception {
        // Given
        String topic = "test.topic";
        TestPayload payload = new TestPayload("data1", 123);

        SettableListenableFuture<SendResult<String, String>> failedFuture = new SettableListenableFuture<>();
        failedFuture.setException(new RuntimeException("Kafka error"));

        when(kafkaTemplate.send(anyString(), anyString())).thenReturn(failedFuture);

        // When & Then
        assertThatThrownBy(() -> producerService.sendSync(topic, payload))
                .isInstanceOf(RuntimeException.class)
                .hasCauseInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("should_include_headers_in_message_when_headers_present")
    void should_include_headers_in_message_when_headers_present() throws Exception {
        // Given
        String topic = "test.topic";
        String key = "test-key";
        TestPayload payload = new TestPayload("data1", 123);

        KafkaMessage<TestPayload> message = KafkaMessage.of(topic, key, payload);
        message.addHeader("customHeader", "customValue");

        SettableListenableFuture<SendResult<String, String>> future = new SettableListenableFuture<>();
        future.set(mock(SendResult.class));

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        when(kafkaTemplate.send(eq(topic), eq(key), messageCaptor.capture())).thenReturn(future);

        // When
        producerService.send(message);

        // Then
        String sentMessage = messageCaptor.getValue();
        assertThat(sentMessage).contains("customHeader");
        assertThat(sentMessage).contains("customValue");
    }

    private String anyString() {
        return any(String.class);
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
