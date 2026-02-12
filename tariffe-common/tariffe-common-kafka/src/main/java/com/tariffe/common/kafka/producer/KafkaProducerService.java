package com.tariffe.common.kafka.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tariffe.common.kafka.message.KafkaMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Kafka生产者服务
 * 提供消息发送的统一接口
 */
@Service
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 发送消息（异步）
     *
     * @param topic   主题
     * @param payload 消息体
     * @param <T>     消息体类型
     * @return ListenableFuture
     */
    public <T> ListenableFuture<SendResult<String, String>> send(String topic, T payload) {
        return send(topic, null, payload);
    }

    /**
     * 发送消息（带key）
     *
     * @param topic   主题
     * @param key     消息键
     * @param payload 消息体
     * @param <T>     消息体类型
     * @return ListenableFuture
     */
    public <T> ListenableFuture<SendResult<String, String>> send(String topic, String key, T payload) {
        String payloadJson = serializePayload(payload);
        log.debug("Sending message to topic: {}, key: {}", topic, key);

        ListenableFuture<SendResult<String, String>> future;
        if (key != null) {
            future = kafkaTemplate.send(topic, key, payloadJson);
        } else {
            future = kafkaTemplate.send(topic, payloadJson);
        }

        addCallback(future, topic, key);
        return future;
    }

    /**
     * 发送消息（完整消息体）
     *
     * @param message Kafka消息
     * @param <T>     消息体类型
     * @return ListenableFuture
     */
    public <T> ListenableFuture<SendResult<String, String>> send(KafkaMessage<T> message) {
        String payloadJson = serializePayload(message);
        log.debug("Sending message to topic: {}, messageId: {}", message.getTopic(), message.getMessageId());

        ListenableFuture<SendResult<String, String>> future;
        if (message.getKey() != null) {
            future = kafkaTemplate.send(message.getTopic(), message.getKey(), payloadJson);
        } else {
            future = kafkaTemplate.send(message.getTopic(), payloadJson);
        }

        addCallback(future, message.getTopic(), message.getKey());
        return future;
    }

    /**
     * 发送消息（同步）
     *
     * @param topic   主题
     * @param payload 消息体
     * @param <T>     消息体类型
     * @return SendResult
     */
    public <T> SendResult<String, String> sendSync(String topic, T payload) {
        return sendSync(topic, null, payload);
    }

    /**
     * 发送消息（同步，带key）
     *
     * @param topic   主题
     * @param key     消息键
     * @param payload 消息体
     * @param <T>     消息体类型
     * @return SendResult
     */
    public <T> SendResult<String, String> sendSync(String topic, String key, T payload) {
        try {
            return send(topic, key, payload).get(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while sending message", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Failed to send message", e.getCause());
        } catch (TimeoutException e) {
            throw new RuntimeException("Timeout while sending message", e);
        }
    }

    /**
     * 发送消息到指定分区
     *
     * @param topic     主题
     * @param partition 分区号
     * @param key       消息键
     * @param payload   消息体
     * @param <T>       消息体类型
     * @return ListenableFuture
     */
    public <T> ListenableFuture<SendResult<String, String>> send(
            String topic, Integer partition, String key, T payload) {
        String payloadJson = serializePayload(payload);
        log.debug("Sending message to topic: {}, partition: {}, key: {}", topic, partition, key);

        ListenableFuture<SendResult<String, String>> future =
                kafkaTemplate.send(topic, partition, key, payloadJson);

        addCallback(future, topic, key);
        return future;
    }

    /**
     * 发送延迟消息（基于时间戳）
     * 注意: 实际延迟效果取决于Kafka配置和消费者实现
     *
     * @param topic   主题
     * @param payload 消息体
     * @param delayMs 延迟时间（毫秒）
     * @param <T>     消息体类型
     * @return ListenableFuture
     */
    public <T> ListenableFuture<SendResult<String, String>> sendDelayed(
            String topic, T payload, long delayMs) {
        KafkaMessage<T> message = KafkaMessage.of(topic, payload);
        message.setTimestamp(System.currentTimeMillis() + delayMs);
        return send(message);
    }

    /**
     * 序列化消息体
     *
     * @param payload 消息体
     * @return JSON字符串
     */
    private <T> String serializePayload(T payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize payload", e);
        }
    }

    /**
     * 添加回调
     */
    private void addCallback(ListenableFuture<SendResult<String, String>> future,
                             String topic, String key) {
        future.addCallback(
                result -> log.debug("Message sent successfully to topic: {}, partition: {}, offset: {}",
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset()),
                ex -> log.error("Failed to send message to topic: {}, key: {}, error: {}",
                        topic, key, ex.getMessage()));
    }
}
