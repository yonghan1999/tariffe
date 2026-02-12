package com.tariffe.common.api.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for response DTOs
 */
@DisplayName("Response DTO Tests")
class ResponseDtoTest {

    @Test
    @DisplayName("should build RechargeResponse with all fields")
    void should_build_recharge_response_with_all_fields() {
        // Given
        LocalDateTime createTime = LocalDateTime.now();

        // When
        RechargeResponse response = RechargeResponse.builder()
                .orderNo("O202502120001")
                .merchantOrderNo("M202502120001")
                .status("PENDING")
                .createTime(createTime)
                .build();

        // Then
        assertThat(response.getOrderNo()).isEqualTo("O202502120001");
        assertThat(response.getMerchantOrderNo()).isEqualTo("M202502120001");
        assertThat(response.getStatus()).isEqualTo("PENDING");
        assertThat(response.getCreateTime()).isEqualTo(createTime);
    }

    @Test
    @DisplayName("should build OrderQueryResponse with all fields")
    void should_build_order_query_response_with_all_fields() {
        // Given
        LocalDateTime createTime = LocalDateTime.now();
        LocalDateTime completeTime = createTime.plusMinutes(5);

        // When
        OrderQueryResponse response = OrderQueryResponse.builder()
                .orderNo("O202502120001")
                .merchantOrderNo("M202502120001")
                .phoneNumber("13800138000")
                .amount(new BigDecimal("50.00"))
                .status("SUCCESS")
                .channelId("CHANNEL001")
                .errorCode(null)
                .errorMessage(null)
                .createTime(createTime)
                .completeTime(completeTime)
                .build();

        // Then
        assertThat(response.getOrderNo()).isEqualTo("O202502120001");
        assertThat(response.getPhoneNumber()).isEqualTo("13800138000");
        assertThat(response.getAmount()).isEqualTo(new BigDecimal("50.00"));
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getChannelId()).isEqualTo("CHANNEL001");
        assertThat(response.getErrorCode()).isNull();
        assertThat(response.getCompleteTime()).isEqualTo(completeTime);
    }

    @Test
    @DisplayName("should build OrderQueryResponse with error info")
    void should_build_order_query_response_with_error_info() {
        // When
        OrderQueryResponse response = OrderQueryResponse.builder()
                .orderNo("O202502120002")
                .status("FAILED")
                .errorCode("4002")
                .errorMessage("Recharge failed")
                .build();

        // Then
        assertThat(response.getStatus()).isEqualTo("FAILED");
        assertThat(response.getErrorCode()).isEqualTo("4002");
        assertThat(response.getErrorMessage()).isEqualTo("Recharge failed");
    }

    @Test
    @DisplayName("should build MerchantInfoResponse with all fields")
    void should_build_merchant_info_response_with_all_fields() {
        // When
        MerchantInfoResponse response = MerchantInfoResponse.builder()
                .merchantId(1L)
                .merchantCode("MERCHANT001")
                .merchantName("Test Merchant")
                .status("ACTIVE")
                .availableBalance(new BigDecimal("10000.00"))
                .frozenBalance(new BigDecimal("500.00"))
                .pendingBalance(new BigDecimal("200.00"))
                .notifyUrl("https://example.com/callback")
                .build();

        // Then
        assertThat(response.getMerchantId()).isEqualTo(1L);
        assertThat(response.getMerchantCode()).isEqualTo("MERCHANT001");
        assertThat(response.getMerchantName()).isEqualTo("Test Merchant");
        assertThat(response.getStatus()).isEqualTo("ACTIVE");
        assertThat(response.getAvailableBalance()).isEqualTo(new BigDecimal("10000.00"));
        assertThat(response.getFrozenBalance()).isEqualTo(new BigDecimal("500.00"));
        assertThat(response.getPendingBalance()).isEqualTo(new BigDecimal("200.00"));
        assertThat(response.getNotifyUrl()).isEqualTo("https://example.com/callback");
    }

    @Test
    @DisplayName("should build CallbackNotifyRequest with all fields")
    void should_build_callback_notify_request_with_all_fields() {
        // Given
        LocalDateTime completeTime = LocalDateTime.now();

        // When
        CallbackNotifyRequest request = CallbackNotifyRequest.builder()
                .orderNo("O202502120001")
                .merchantOrderNo("M202502120001")
                .phoneNumber("13800138000")
                .amount(new BigDecimal("50.00"))
                .status("SUCCESS")
                .errorCode(null)
                .errorMessage(null)
                .completeTime(completeTime)
                .timestamp(System.currentTimeMillis())
                .sign("test-signature")
                .build();

        // Then
        assertThat(request.getOrderNo()).isEqualTo("O202502120001");
        assertThat(request.getPhoneNumber()).isEqualTo("13800138000");
        assertThat(request.getAmount()).isEqualTo(new BigDecimal("50.00"));
        assertThat(request.getStatus()).isEqualTo("SUCCESS");
        assertThat(request.getTimestamp()).isNotNull();
        assertThat(request.getSign()).isEqualTo("test-signature");
    }

    @Test
    @DisplayName("should build CallbackNotifyRequest with failure info")
    void should_build_callback_notify_request_with_failure_info() {
        // When
        CallbackNotifyRequest request = CallbackNotifyRequest.builder()
                .orderNo("O202502120002")
                .status("FAILED")
                .errorCode("4002")
                .errorMessage("Recharge failed")
                .build();

        // Then
        assertThat(request.getStatus()).isEqualTo("FAILED");
        assertThat(request.getErrorCode()).isEqualTo("4002");
        assertThat(request.getErrorMessage()).isEqualTo("Recharge failed");
    }

    @Test
    @DisplayName("should create RechargeResponse with no-args constructor")
    void should_create_recharge_response_with_no_args_constructor() {
        // When
        RechargeResponse response = new RechargeResponse();

        // Then
        assertThat(response.getOrderNo()).isNull();
        assertThat(response.getMerchantOrderNo()).isNull();
        assertThat(response.getStatus()).isNull();
        assertThat(response.getCreateTime()).isNull();
    }

    @Test
    @DisplayName("should set RechargeResponse fields via setters")
    void should_set_recharge_response_fields_via_setters() {
        // Given
        RechargeResponse response = new RechargeResponse();
        LocalDateTime createTime = LocalDateTime.now();

        // When
        response.setOrderNo("O202502120001");
        response.setMerchantOrderNo("M202502120001");
        response.setStatus("PENDING");
        response.setCreateTime(createTime);

        // Then
        assertThat(response.getOrderNo()).isEqualTo("O202502120001");
        assertThat(response.getMerchantOrderNo()).isEqualTo("M202502120001");
        assertThat(response.getStatus()).isEqualTo("PENDING");
        assertThat(response.getCreateTime()).isEqualTo(createTime);
    }
}
