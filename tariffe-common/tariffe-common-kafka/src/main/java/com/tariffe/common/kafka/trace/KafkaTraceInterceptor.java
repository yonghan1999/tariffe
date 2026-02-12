package com.tariffe.common.kafka.trace;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerInterceptor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/**
 * Kafka消息追踪拦截器
 * 用于在生产者端添加追踪信息
 */
@Component
@Slf4j
public class KafkaTraceInterceptor implements ProducerInterceptor<String, String> {

    private static final String TRACE_ID_HEADER = "traceId";
    private static final String SPAN_ID_HEADER = "spanId";

    @Override
    public ProducerRecord<String, String> onSend(ProducerRecord<String, String> record) {
        // 添加追踪ID
        String traceId = generateTraceId();
        String spanId = generateSpanId();

        record.headers().add(TRACE_ID_HEADER, traceId.getBytes());
        record.headers().add(SPAN_ID_HEADER, spanId.getBytes());

        log.debug("Added trace headers - TraceId: {}, SpanId: {}, Topic: {}",
                traceId, spanId, record.topic());

        return record;
    }

    @Override
    public void onAcknowledgement(RecordMetadata metadata, Exception exception) {
        if (exception != null) {
            log.error("Message delivery failed. Topic: {}, Partition: {}, Error: {}",
                    metadata != null ? metadata.topic() : "unknown",
                    metadata != null ? metadata.partition() : -1,
                    exception.getMessage());
        } else {
            log.debug("Message delivered successfully. Topic: {}, Partition: {}, Offset: {}",
                    metadata.topic(), metadata.partition(), metadata.offset());
        }
    }

    @Override
    public void close() {
        // 清理资源
    }

    @Override
    public void configure(Map<String, ?> configs) {
        // 配置初始化
    }

    /**
     * 生成追踪ID
     */
    private String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    /**
     * 生成Span ID
     */
    private String generateSpanId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
}
