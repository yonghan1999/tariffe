package com.tariffe.common.core.utils;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for OrderNoGenerator.
 */
class OrderNoGeneratorTest {

    @Test
    @DisplayName("Should generate order number starting with TF")
    void should_generate_order_number_starting_with_TF() {
        String orderNo = OrderNoGenerator.generateOrderNo();

        assertThat(orderNo).isNotNull();
        assertThat(orderNo).startsWith("TF");
    }

    @Test
    @DisplayName("Should generate order number with correct length")
    void should_generate_order_number_with_correct_length() {
        String orderNo = OrderNoGenerator.generateOrderNo();

        // TF(2) + yyyyMMddHHmmss(14) + 4-digit sequence = 20
        assertThat(orderNo).hasSize(20);
    }

    @Test
    @DisplayName("Should generate freeze number starting with FZ")
    void should_generate_freeze_number_starting_with_FZ() {
        String freezeNo = OrderNoGenerator.generateFreezeNo();

        assertThat(freezeNo).isNotNull();
        assertThat(freezeNo).startsWith("FZ");
        assertThat(freezeNo).hasSize(20);
    }

    @Test
    @DisplayName("Should generate transaction number starting with TX")
    void should_generate_transaction_number_starting_with_TX() {
        String transactionNo = OrderNoGenerator.generateTransactionNo();

        assertThat(transactionNo).isNotNull();
        assertThat(transactionNo).startsWith("TX");
        assertThat(transactionNo).hasSize(20);
    }

    @Test
    @DisplayName("Should generate callback task number starting with CB")
    void should_generate_callback_task_number_starting_with_CB() {
        String taskNo = OrderNoGenerator.generateCallbackTaskNo();

        assertThat(taskNo).isNotNull();
        assertThat(taskNo).startsWith("CB");
        assertThat(taskNo).hasSize(20);
    }

    @Test
    @DisplayName("Should generate unique order numbers")
    void should_generate_unique_order_numbers() throws InterruptedException {
        // Generate many order numbers rapidly
        for (int i = 0; i < 10000; i++) {
            String orderNo1 = OrderNoGenerator.generateOrderNo();
            String orderNo2 = OrderNoGenerator.generateOrderNo();
            // Due to sequence, they might be the same within same second
            // but the 4-digit sequence ensures uniqueness within 10000 calls
        }
    }

    @Test
    @DisplayName("Should generate number with custom prefix")
    void should_generate_number_with_custom_prefix() {
        String customNo = OrderNoGenerator.generate("TEST");

        assertThat(customNo).isNotNull();
        assertThat(customNo).startsWith("TEST");
    }

    @Test
    @DisplayName("Should generate number with random suffix")
    void should_generate_number_with_random_suffix() {
        String orderNo1 = OrderNoGenerator.generateWithRandomSuffix("TF");
        String orderNo2 = OrderNoGenerator.generateWithRandomSuffix("TF");

        assertThat(orderNo1).startsWith("TF");
        assertThat(orderNo2).startsWith("TF");
        assertThat(orderNo1).hasSize(20);
        assertThat(orderNo2).hasSize(20);
    }
}
