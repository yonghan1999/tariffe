package com.tariffe.common.kafka.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Kafka属性配置类
 * 用于配置Kafka生产者和消费者的公共属性
 */
@Data
@ConfigurationProperties(prefix = "tariffe.kafka")
public class TariffeKafkaProperties {

    /**
     * Kafka Broker地址
     */
    private String bootstrapServers;

    /**
     * 重试次数
     */
    private Integer retries = 3;

    /**
     * 确认模式 (-1: all, 0: none, 1: leader)
     */
    private Integer acks = -1;

    /**
     * 批处理大小（字节）
     */
    private Integer batchSize = 16384;

    /**
     * 缓冲区内存大小（字节）
     */
    private Long bufferMemory = 33554432L;

    /**
     * Key序列化器
     */
    private String keySerializer = "org.apache.kafka.common.serialization.StringSerializer";

    /**
     * Value序列化器
     */
    private String valueSerializer = "org.apache.kafka.common.serialization.StringSerializer";

    /**
     * Key反序列化器
     */
    private String keyDeserializer = "org.apache.kafka.common.serialization.StringDeserializer";

    /**
     * Value反序列化器
     */
    private String valueDeserializer = "org.apache.kafka.common.serialization.StringDeserializer";

    /**
     * 自动偏移重置策略 (earliest, latest, none)
     */
    private String autoOffsetReset = "earliest";

    /**
     * 是否自动提交偏移量
     */
    private Boolean enableAutoCommit = false;

    /**
     * 消费者组ID前缀
     */
    private String consumerGroupIdPrefix = "tariffe";

    /**
     * 最大轮询记录数
     */
    private Integer maxPollRecords = 500;

    /**
     * 轮询超时时间（毫秒）
     */
    private Long pollTimeout = 3000L;

    /**
     * 消费者并发数
     */
    private Integer concurrency = 3;
}
