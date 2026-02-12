package com.tariffe.common.kafka.consumer;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.listener.MessageListenerContainer;

import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * TDD测试用例: KafkaErrorHandler
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("KafkaErrorHandler 测试")
class KafkaErrorHandlerTest {

    private KafkaErrorHandler errorHandler;

    @Mock
    private Consumer<?, ?> consumer;

    @Mock
    private MessageListenerContainer container;

    @BeforeEach
    void setUp() {
        errorHandler = new KafkaErrorHandler();
    }

    @Test
    @DisplayName("should_handle_exception_without_throwing_when_error_occurs")
    void should_handle_exception_without_throwing_when_error_occurs() {
        // Given
        ConsumerRecord<String, String> record = new ConsumerRecord<>("test.topic", 0, 0L, "key", "value");
        Exception exception = new RuntimeException("Test error");

        // When & Then - 不应该抛出异常
        assertThatCode(() -> errorHandler.handle(exception, record, consumer, container))
                .doesNotThrowAnyException();
    }
}
