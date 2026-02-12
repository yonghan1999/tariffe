package com.tariffe.common.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tariffe.common.kafka.message.KafkaMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;

/**
 * Kafka消费者基类
 * 提供消息消费的模板方法，子类只需实现handleMessage方法
 *
 * @param <T> 消息体类型
 */
@Slf4j
public abstract class BaseKafkaConsumer<T> {

    private final ObjectMapper objectMapper;

    protected BaseKafkaConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 处理消息（子类实现）
     *
     * @param message Kafka消息
     */
    protected abstract void handleMessage(KafkaMessage<T> message);

    /**
     * 处理错误
     *
     * @param message 消息
     * @param e       异常
     */
    protected void handleError(KafkaMessage<T> message, Exception e) {
        log.error("Error processing message. MessageId: {}, Topic: {}, Error: {}",
                message != null ? message.getMessageId() : "unknown",
                message != null ? message.getTopic() : "unknown",
                e.getMessage(),
                e);
    }

    /**
     * 消费入口
     *
     * @param record Kafka消费者记录
     */
    public void consume(ConsumerRecord<String, String> record) {
        try {
            log.debug("Consuming message from topic: {}, partition: {}, offset: {}",
                    record.topic(), record.partition(), record.offset());

            // 解析消息
            KafkaMessage<T> message = parseMessage(record);

            // 处理消息
            handleMessage(message);

            log.debug("Message processed successfully. MessageId: {}",
                    message.getMessageId());

        } catch (Exception e) {
            log.error("Failed to process message from topic: {}, partition: {}, offset: {}",
                    record.topic(), record.partition(), record.offset(), e);

            try {
                KafkaMessage<T> message = parseMessage(record);
                handleError(message, e);
            } catch (Exception parseError) {
                log.error("Failed to parse message for error handling", parseError);
            }
        }
    }

    /**
     * 获取订阅的Topic列表
     *
     * @return Topic数组
     */
    protected abstract String[] getTopics();

    /**
     * 获取消息类型
     *
     * @return 消息类型Class
     */
    protected abstract Class<T> getMessageType();

    /**
     * 解析消息
     *
     * @param record 消费者记录
     * @return KafkaMessage
     */
    @SuppressWarnings("unchecked")
    private KafkaMessage<T> parseMessage(ConsumerRecord<String, String> record) {
        try {
            // 尝试将record value解析为KafkaMessage
            KafkaMessage<T> message = objectMapper.readValue(record.value(),
                    objectMapper.getTypeFactory().constructParametricType(KafkaMessage.class, getMessageType()));

            return message;
        } catch (Exception e) {
            log.error("Failed to parse message from record: {}", e.getMessage());
            throw new RuntimeException("Failed to parse message", e);
        }
    }
}
