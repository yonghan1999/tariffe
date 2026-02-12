package com.tariffe.common.api.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for request DTOs basic functionality
 */
@DisplayName("Request DTO Tests")
class RequestDtoTest {

    @Test
    @DisplayName("should create RechargeRequest and access fields")
    void should_create_recharge_request_and_access_fields() {
        // Given
        RechargeRequest request = new RechargeRequest();

        // When
        request.setMerchantId("10001");
        request.setMerchantOrderNo("M202502120001");
        request.setPhoneNumber("13800138000");
        request.setAmount(new BigDecimal("50.00"));
        request.setTimestamp(System.currentTimeMillis());
        request.setSign("test-sign");
        request.setCallbackUrl("https://example.com/callback");
        request.setRemark("Test order");

        // Then
        assertThat(request.getMerchantId()).isEqualTo("10001");
        assertThat(request.getMerchantOrderNo()).isEqualTo("M202502120001");
        assertThat(request.getPhoneNumber()).isEqualTo("13800138000");
        assertThat(request.getAmount()).isEqualTo(new BigDecimal("50.00"));
        assertThat(request.getCallbackUrl()).isEqualTo("https://example.com/callback");
        assertThat(request.getRemark()).isEqualTo("Test order");
    }

    @Test
    @DisplayName("should create OrderQueryRequest and access fields")
    void should_create_order_query_request_and_access_fields() {
        // Given
        OrderQueryRequest request = new OrderQueryRequest();

        // When
        request.setMerchantId("10001");
        request.setOrderNo("O202502120001");
        request.setMerchantOrderNo("M202502120001");
        request.setTimestamp(System.currentTimeMillis());
        request.setSign("test-sign");

        // Then
        assertThat(request.getMerchantId()).isEqualTo("10001");
        assertThat(request.getOrderNo()).isEqualTo("O202502120001");
        assertThat(request.getMerchantOrderNo()).isEqualTo("M202502120001");
    }

    @Test
    @DisplayName("should create MerchantRegisterRequest and access fields")
    void should_create_merchant_register_request_and_access_fields() {
        // Given
        MerchantRegisterRequest request = new MerchantRegisterRequest();

        // When
        request.setMerchantName("Test Merchant");
        request.setContactName("John Doe");
        request.setContactPhone("13800138000");
        request.setContactEmail("john@example.com");
        request.setNotifyUrl("https://example.com/callback");
        request.setIpWhitelist(Arrays.asList("192.168.1.1", "192.168.1.2"));

        // Then
        assertThat(request.getMerchantName()).isEqualTo("Test Merchant");
        assertThat(request.getContactName()).isEqualTo("John Doe");
        assertThat(request.getContactPhone()).isEqualTo("13800138000");
        assertThat(request.getContactEmail()).isEqualTo("john@example.com");
        assertThat(request.getNotifyUrl()).isEqualTo("https://example.com/callback");
        assertThat(request.getIpWhitelist()).hasSize(2);
    }

    @Test
    @DisplayName("should have equals and hashCode for RechargeRequest")
    void should_have_equals_and_hashcode_for_recharge_request() {
        // Given
        RechargeRequest request1 = new RechargeRequest();
        request1.setMerchantId("10001");
        request1.setMerchantOrderNo("M001");

        RechargeRequest request2 = new RechargeRequest();
        request2.setMerchantId("10001");
        request2.setMerchantOrderNo("M001");

        // Then
        assertThat(request1).isEqualTo(request2);
        assertThat(request1.hashCode()).isEqualTo(request2.hashCode());
    }

    @Test
    @DisplayName("should have equals and hashCode for OrderQueryRequest")
    void should_have_equals_and_hashcode_for_order_query_request() {
        // Given
        OrderQueryRequest request1 = new OrderQueryRequest();
        request1.setMerchantId("10001");
        request1.setOrderNo("O001");

        OrderQueryRequest request2 = new OrderQueryRequest();
        request2.setMerchantId("10001");
        request2.setOrderNo("O001");

        // Then
        assertThat(request1).isEqualTo(request2);
        assertThat(request1.hashCode()).isEqualTo(request2.hashCode());
    }

    @Test
    @DisplayName("should have toString for RechargeRequest")
    void should_have_to_string_for_recharge_request() {
        // Given
        RechargeRequest request = new RechargeRequest();
        request.setMerchantId("10001");
        request.setMerchantOrderNo("M001");

        // When
        String toString = request.toString();

        // Then
        assertThat(toString).contains("10001");
        assertThat(toString).contains("M001");
    }

    @Test
    @DisplayName("should check at least one order number provided validation")
    void should_check_at_least_one_order_number_provided_validation() {
        // Given
        OrderQueryRequest request = new OrderQueryRequest();
        request.setMerchantId("10001");
        request.setOrderNo("O001");
        request.setTimestamp(System.currentTimeMillis());
        request.setSign("test-sign");

        // When
        boolean isValid = request.isAtLeastOneOrderNumberProvided();

        // Then
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("should fail validation when no order number provided")
    void should_fail_validation_when_no_order_number_provided() {
        // Given
        OrderQueryRequest request = new OrderQueryRequest();
        request.setMerchantId("10001");
        request.setTimestamp(System.currentTimeMillis());
        request.setSign("test-sign");

        // When
        boolean isValid = request.isAtLeastOneOrderNumberProvided();

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("should pass validation with merchant order number only")
    void should_pass_validation_with_merchant_order_number_only() {
        // Given
        OrderQueryRequest request = new OrderQueryRequest();
        request.setMerchantId("10001");
        request.setMerchantOrderNo("M001");
        request.setTimestamp(System.currentTimeMillis());
        request.setSign("test-sign");

        // When
        boolean isValid = request.isAtLeastOneOrderNumberProvided();

        // Then
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("should fail validation with blank order numbers")
    void should_fail_validation_with_blank_order_numbers() {
        // Given
        OrderQueryRequest request = new OrderQueryRequest();
        request.setMerchantId("10001");
        request.setOrderNo("   ");
        request.setMerchantOrderNo("");
        request.setTimestamp(System.currentTimeMillis());
        request.setSign("test-sign");

        // When
        boolean isValid = request.isAtLeastOneOrderNumberProvided();

        // Then
        assertThat(isValid).isFalse();
    }
}
