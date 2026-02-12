package com.tariffe.common.kafka.consumer;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.stereotype.Component;

/**
 * Kafka错误处理器
 * 处理消费者消费消息时发生的异常
 */
@Component
@Slf4j
public class KafkaErrorHandler {

    /**
     * 处理消费错误
     *
     * @param thrownException 异常
     * @param record          消费记录
     * @param consumer        消费者
     * @param container       监听容器
     */
    public void handle(Exception thrownException, ConsumerRecord<?, ?> record,
                       Consumer<?, ?> consumer, MessageListenerContainer container) {
        log.error("Error processing record. Topic: {}, Partition: {}, Offset: {}, Key: {}, Error: {}",
                record.topic(),
                record.partition(),
                record.offset(),
                record.key(),
                thrownException.getMessage(),
                thrownException);

        // 错误已记录，可以继续消费下一条消息
    }
}
