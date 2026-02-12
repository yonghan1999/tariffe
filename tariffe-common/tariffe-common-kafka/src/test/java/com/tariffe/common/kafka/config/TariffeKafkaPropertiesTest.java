package com.tariffe.common.kafka.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TDD测试用例: TariffeKafkaProperties属性配置类
 */
@DisplayName("TariffeKafkaProperties 配置测试")
class TariffeKafkaPropertiesTest {

    @Test
    @DisplayName("should_have_default_values_when_properties_created")
    void should_have_default_values_when_properties_created() {
        // When
        TariffeKafkaProperties properties = new TariffeKafkaProperties();

        // Then
        assertThat(properties.getRetries()).isEqualTo(3);
        assertThat(properties.getAcks()).isEqualTo(-1);
        assertThat(properties.getBatchSize()).isEqualTo(16384);
        assertThat(properties.getBufferMemory()).isEqualTo(33554432L);
        assertThat(properties.getAutoOffsetReset()).isEqualTo("earliest");
        assertThat(properties.getEnableAutoCommit()).isFalse();
    }

    @Test
    @DisplayName("should_set_and_get_bootstrap_servers")
    void should_set_and_get_bootstrap_servers() {
        // Given
        TariffeKafkaProperties properties = new TariffeKafkaProperties();
        String bootstrapServers = "localhost:9092";

        // When
        properties.setBootstrapServers(bootstrapServers);

        // Then
        assertThat(properties.getBootstrapServers()).isEqualTo(bootstrapServers);
    }

    @Test
    @DisplayName("should_set_and_get_custom_values")
    void should_set_and_get_custom_values() {
        // Given
        TariffeKafkaProperties properties = new TariffeKafkaProperties();

        // When
        properties.setRetries(5);
        properties.setAcks(1);
        properties.setBatchSize(32768);
        properties.setBufferMemory(67108864L);

        // Then
        assertThat(properties.getRetries()).isEqualTo(5);
        assertThat(properties.getAcks()).isEqualTo(1);
        assertThat(properties.getBatchSize()).isEqualTo(32768);
        assertThat(properties.getBufferMemory()).isEqualTo(67108864L);
    }

    @Test
    @DisplayName("should_have_default_serializers")
    void should_have_default_serializers() {
        // Given
        TariffeKafkaProperties properties = new TariffeKafkaProperties();

        // When & Then
        assertThat(properties.getKeySerializer())
                .isEqualTo("org.apache.kafka.common.serialization.StringSerializer");
        assertThat(properties.getValueSerializer())
                .isEqualTo("org.apache.kafka.common.serialization.StringSerializer");
        assertThat(properties.getKeyDeserializer())
                .isEqualTo("org.apache.kafka.common.serialization.StringDeserializer");
        assertThat(properties.getValueDeserializer())
                .isEqualTo("org.apache.kafka.common.serialization.StringDeserializer");
    }
}
