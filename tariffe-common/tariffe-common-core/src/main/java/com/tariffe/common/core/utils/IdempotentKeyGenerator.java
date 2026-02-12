package com.tariffe.common.core.utils;

import java.math.BigDecimal;

import cn.hutool.crypto.digest.DigestUtil;

/**
 * Idempotent key generator utility.
 *
 * Generates unique keys based on request parameters to ensure idempotency.
 */
public final class IdempotentKeyGenerator {

    private static final String DELIMITER = "|";

    private IdempotentKeyGenerator() {
        // Prevent instantiation
    }

    /**
     * Generate idempotent key for order creation.
     * Key = MD5(merchantId + merchantOrderNo + amount + phoneNumber)
     */
    public static String generate(Long merchantId, String merchantOrderNo, BigDecimal amount, String phoneNumber) {
        String rawKey = String.join(
                DELIMITER, String.valueOf(merchantId), merchantOrderNo, amount.toPlainString(), phoneNumber);
        return DigestUtil.md5Hex(rawKey);
    }

    /**
     * Generate idempotent key with custom parameters.
     */
    public static String generate(String... params) {
        String rawKey = String.join(DELIMITER, params);
        return DigestUtil.md5Hex(rawKey);
    }

    /**
     * Generate idempotent key for deduction operation.
     */
    public static String generateDeductKey(String orderNo) {
        return "deduct:" + orderNo;
    }

    /**
     * Generate idempotent key for refund operation.
     */
    public static String generateRefundKey(String orderNo) {
        return "refund:" + orderNo;
    }

    /**
     * Generate idempotent key for callback operation.
     */
    public static String generateCallbackKey(String orderNo, int retryCount) {
        return "callback:" + orderNo + ":" + retryCount;
    }
}
