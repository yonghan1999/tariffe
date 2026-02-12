package com.tariffe.common.kafka.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Kafka统一消息封装
 * 提供标准的消息格式，包含消息ID、Topic、Key、Payload、Headers等
 *
 * @param <T> 消息体类型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KafkaMessage<T> {

    /**
     * 消息唯一标识
     */
    private String messageId;

    /**
     * 主题
     */
    private String topic;

    /**
     * 消息键（用于分区路由）
     */
    private String key;

    /**
     * 消息体
     */
    private T payload;

    /**
     * 头信息
     */
    @Builder.Default
    private Map<String, String> headers = new HashMap<>();

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 版本号
     */
    @Builder.Default
    private Integer version = 1;

    /**
     * 创建消息（不带Key）
     *
     * @param topic   主题
     * @param payload 消息体
     * @param <T>     消息体类型
     * @return KafkaMessage
     */
    public static <T> KafkaMessage<T> of(String topic, T payload) {
        return KafkaMessage.<T>builder()
                .messageId(generateMessageId())
                .topic(topic)
                .payload(payload)
                .timestamp(System.currentTimeMillis())
                .version(1)
                .headers(new HashMap<>())
                .build();
    }

    /**
     * 创建消息（带Key）
     *
     * @param topic   主题
     * @param key     消息键
     * @param payload 消息体
     * @param <T>     消息体类型
     * @return KafkaMessage
     */
    public static <T> KafkaMessage<T> of(String topic, String key, T payload) {
        return KafkaMessage.<T>builder()
                .messageId(generateMessageId())
                .topic(topic)
                .key(key)
                .payload(payload)
                .timestamp(System.currentTimeMillis())
                .version(1)
                .headers(new HashMap<>())
                .build();
    }

    /**
     * 添加头信息
     *
     * @param key   头信息键
     * @param value 头信息值
     */
    public void addHeader(String key, String value) {
        if (this.headers == null) {
            this.headers = new HashMap<>();
        }
        this.headers.put(key, value);
    }

    /**
     * 获取头信息
     *
     * @param key 头信息键
     * @return 头信息值
     */
    public String getHeader(String key) {
        return this.headers != null ? this.headers.get(key) : null;
    }

    /**
     * 生成消息ID
     *
     * @return 消息ID
     */
    private static String generateMessageId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    @Override
    public String toString() {
        return "KafkaMessage{" +
                "messageId='" + messageId + '\'' +
                ", topic='" + topic + '\'' +
                ", key='" + key + '\'' +
                ", timestamp=" + timestamp +
                ", version=" + version +
                '}';
    }
}
