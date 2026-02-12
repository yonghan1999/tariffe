package com.tariffe.common.core.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

import com.tariffe.common.core.constants.SystemConstants;

/**
 * Order number generator utility.
 *
 * Order number format: PREFIX + yyyyMMddHHmmss + 4-digit sequence
 * Example: TF2025021212345678901
 */
public final class OrderNoGenerator {

    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final AtomicLong SEQUENCE = new AtomicLong(0);
    private static final int SEQUENCE_MOD = 10000;

    private OrderNoGenerator() {
        // Prevent instantiation
    }

    /**
     * Generate platform order number.
     * Format: TF + yyyyMMddHHmmss + 4-digit sequence
     */
    public static String generateOrderNo() {
        return generate(SystemConstants.ORDER_NO_PREFIX);
    }

    /**
     * Generate freeze number.
     * Format: FZ + yyyyMMddHHmmss + 4-digit sequence
     */
    public static String generateFreezeNo() {
        return generate(SystemConstants.FREEZE_NO_PREFIX);
    }

    /**
     * Generate transaction number.
     * Format: TX + yyyyMMddHHmmss + 4-digit sequence
     */
    public static String generateTransactionNo() {
        return generate(SystemConstants.TRANSACTION_NO_PREFIX);
    }

    /**
     * Generate callback task number.
     * Format: CB + yyyyMMddHHmmss + 4-digit sequence
     */
    public static String generateCallbackTaskNo() {
        return generate(SystemConstants.CALLBACK_TASK_NO_PREFIX);
    }

    /**
     * Generate number with custom prefix.
     */
    public static String generate(String prefix) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
        long seq = SEQUENCE.getAndIncrement() % SEQUENCE_MOD;
        return prefix + timestamp + String.format("%04d", seq);
    }

    /**
     * Generate number with random suffix for higher throughput.
     */
    public static String generateWithRandomSuffix(String prefix) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
        int random = ThreadLocalRandom.current().nextInt(SEQUENCE_MOD);
        return prefix + timestamp + String.format("%04d", random);
    }
}
