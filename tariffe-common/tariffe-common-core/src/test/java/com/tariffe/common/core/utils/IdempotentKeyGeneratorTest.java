package com.tariffe.common.core.utils;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for IdempotentKeyGenerator.
 */
class IdempotentKeyGeneratorTest {

    @Test
    @DisplayName("Should generate consistent idempotent key for same parameters")
    void should_generate_consistent_idempotent_key_for_same_parameters() {
        String key1 = IdempotentKeyGenerator.generate(1L, "ORDER001", new BigDecimal("50.00"), "13800138000");
        String key2 = IdempotentKeyGenerator.generate(1L, "ORDER001", new BigDecimal("50.00"), "13800138000");

        assertThat(key1).isEqualTo(key2);
    }

    @Test
    @DisplayName("Should generate different idempotent key for different parameters")
    void should_generate_different_idempotent_key_for_different_parameters() {
        String key1 = IdempotentKeyGenerator.generate(1L, "ORDER001", new BigDecimal("50.00"), "13800138000");
        String key2 = IdempotentKeyGenerator.generate(1L, "ORDER002", new BigDecimal("50.00"), "13800138000");

        assertThat(key1).isNotEqualTo(key2);
    }

    @Test
    @DisplayName("Should generate MD5 hash with 32 characters")
    void should_generate_md5_hash_with_32_characters() {
        String key = IdempotentKeyGenerator.generate(1L, "ORDER001", new BigDecimal("50.00"), "13800138000");

        assertThat(key).hasSize(32);
    }

    @Test
    @DisplayName("Should generate different key for different merchant")
    void should_generate_different_key_for_different_merchant() {
        String key1 = IdempotentKeyGenerator.generate(1L, "ORDER001", new BigDecimal("50.00"), "13800138000");
        String key2 = IdempotentKeyGenerator.generate(2L, "ORDER001", new BigDecimal("50.00"), "13800138000");

        assertThat(key1).isNotEqualTo(key2);
    }

    @Test
    @DisplayName("Should generate different key for different amount")
    void should_generate_different_key_for_different_amount() {
        String key1 = IdempotentKeyGenerator.generate(1L, "ORDER001", new BigDecimal("50.00"), "13800138000");
        String key2 = IdempotentKeyGenerator.generate(1L, "ORDER001", new BigDecimal("100.00"), "13800138000");

        assertThat(key1).isNotEqualTo(key2);
    }

    @Test
    @DisplayName("Should generate different key for different phone")
    void should_generate_different_key_for_different_phone() {
        String key1 = IdempotentKeyGenerator.generate(1L, "ORDER001", new BigDecimal("50.00"), "13800138000");
        String key2 = IdempotentKeyGenerator.generate(1L, "ORDER001", new BigDecimal("50.00"), "13900139000");

        assertThat(key1).isNotEqualTo(key2);
    }

    @Test
    @DisplayName("Should generate key with custom parameters")
    void should_generate_key_with_custom_parameters() {
        String key = IdempotentKeyGenerator.generate("param1", "param2", "param3");

        assertThat(key).hasSize(32);
    }

    @Test
    @DisplayName("Should generate deduct key")
    void should_generate_deduct_key() {
        String key = IdempotentKeyGenerator.generateDeductKey("ORDER001");

        assertThat(key).isEqualTo("deduct:ORDER001");
    }

    @Test
    @DisplayName("Should generate refund key")
    void should_generate_refund_key() {
        String key = IdempotentKeyGenerator.generateRefundKey("ORDER001");

        assertThat(key).isEqualTo("refund:ORDER001");
    }

    @Test
    @DisplayName("Should generate callback key with retry count")
    void should_generate_callback_key_with_retry_count() {
        String key = IdempotentKeyGenerator.generateCallbackKey("ORDER001", 3);

        assertThat(key).isEqualTo("callback:ORDER001:3");
    }
}
