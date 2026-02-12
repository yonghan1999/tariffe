package com.tariffe.common.kafka.message;

/**
 * Kafka消息头常量定义
 * 用于在消息传递过程中携带元数据信息
 */
public final class MessageHeaders {

    private MessageHeaders() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }

    /**
     * 消息唯一标识
     */
    public static final String MESSAGE_ID = "messageId";

    /**
     * 关联ID，用于链路追踪
     */
    public static final String CORRELATION_ID = "correlationId";

    /**
     * 消息来源服务
     */
    public static final String SOURCE = "source";

    /**
     * 消息版本号
     */
    public static final String VERSION = "version";

    /**
     * 消息时间戳
     */
    public static final String TIMESTAMP = "timestamp";

    /**
     * 分布式追踪ID
     */
    public static final String TRACE_ID = "traceId";

    /**
     * 重试次数
     */
    public static final String RETRY_COUNT = "retryCount";
}
