package com.tariffe.common.api.response;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TDD Test for CommonErrorCode enum
 */
@DisplayName("CommonErrorCode Tests")
class CommonErrorCodeTest {

    @Test
    @DisplayName("should return correct code when getting SUCCESS error code")
    void should_return_correct_code_when_getting_success_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.SUCCESS;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("0000");
        assertThat(errorCode.getMessage()).isEqualTo("Success");
    }

    @Test
    @DisplayName("should return correct code when getting PARAM_ERROR error code")
    void should_return_correct_code_when_getting_param_error_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.PARAM_ERROR;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("1001");
        assertThat(errorCode.getMessage()).isEqualTo("Parameter error");
    }

    @Test
    @DisplayName("should return correct code when getting SIGN_ERROR error code")
    void should_return_correct_code_when_getting_sign_error_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.SIGN_ERROR;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("1002");
        assertThat(errorCode.getMessage()).isEqualTo("Signature error");
    }

    @Test
    @DisplayName("should return correct code when getting TIMESTAMP_EXPIRED error code")
    void should_return_correct_code_when_getting_timestamp_expired_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.TIMESTAMP_EXPIRED;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("1003");
        assertThat(errorCode.getMessage()).isEqualTo("Timestamp expired");
    }

    @Test
    @DisplayName("should return correct code when getting REQUEST_TOO_FREQUENT error code")
    void should_return_correct_code_when_getting_request_too_frequent_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.REQUEST_TOO_FREQUENT;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("1004");
        assertThat(errorCode.getMessage()).isEqualTo("Request too frequent");
    }

    @Test
    @DisplayName("should return correct code when getting MERCHANT_NOT_FOUND error code")
    void should_return_correct_code_when_getting_merchant_not_found_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.MERCHANT_NOT_FOUND;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("2001");
        assertThat(errorCode.getMessage()).isEqualTo("Merchant not found");
    }

    @Test
    @DisplayName("should return correct code when getting MERCHANT_INACTIVE error code")
    void should_return_correct_code_when_getting_merchant_inactive_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.MERCHANT_INACTIVE;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("2002");
        assertThat(errorCode.getMessage()).isEqualTo("Merchant status abnormal");
    }

    @Test
    @DisplayName("should return correct code when getting BALANCE_INSUFFICIENT error code")
    void should_return_correct_code_when_getting_balance_insufficient_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.BALANCE_INSUFFICIENT;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("2003");
        assertThat(errorCode.getMessage()).isEqualTo("Insufficient balance");
    }

    @Test
    @DisplayName("should return correct code when getting ORDER_NOT_FOUND error code")
    void should_return_correct_code_when_getting_order_not_found_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.ORDER_NOT_FOUND;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("3001");
        assertThat(errorCode.getMessage()).isEqualTo("Order not found");
    }

    @Test
    @DisplayName("should return correct code when getting ORDER_ALREADY_PROCESSED error code")
    void should_return_correct_code_when_getting_order_already_processed_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.ORDER_ALREADY_PROCESSED;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("3002");
        assertThat(errorCode.getMessage()).isEqualTo("Order already processed");
    }

    @Test
    @DisplayName("should return correct code when getting ORDER_STATUS_ERROR error code")
    void should_return_correct_code_when_getting_order_status_error_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.ORDER_STATUS_ERROR;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("3003");
        assertThat(errorCode.getMessage()).isEqualTo("Order status abnormal");
    }

    @Test
    @DisplayName("should return correct code when getting CHANNEL_UNAVAILABLE error code")
    void should_return_correct_code_when_getting_channel_unavailable_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.CHANNEL_UNAVAILABLE;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("4001");
        assertThat(errorCode.getMessage()).isEqualTo("Channel unavailable");
    }

    @Test
    @DisplayName("should return correct code when getting RECHARGE_FAILED error code")
    void should_return_correct_code_when_getting_recharge_failed_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.RECHARGE_FAILED;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("4002");
        assertThat(errorCode.getMessage()).isEqualTo("Recharge failed");
    }

    @Test
    @DisplayName("should return correct code when getting SYSTEM_ERROR error code")
    void should_return_correct_code_when_getting_system_error_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.SYSTEM_ERROR;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("5000");
        assertThat(errorCode.getMessage()).isEqualTo("System error");
    }

    @Test
    @DisplayName("should return correct code when getting SERVICE_UNAVAILABLE error code")
    void should_return_correct_code_when_getting_service_unavailable_error_code() {
        // When
        CommonErrorCode errorCode = CommonErrorCode.SERVICE_UNAVAILABLE;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("5001");
        assertThat(errorCode.getMessage()).isEqualTo("Service unavailable");
    }

    @Test
    @DisplayName("should implement ErrorCode interface")
    void should_implement_error_code_interface() {
        // Given
        CommonErrorCode errorCode = CommonErrorCode.SUCCESS;

        // Then
        assertThat(errorCode).isInstanceOf(ErrorCode.class);
    }

    @Test
    @DisplayName("should have all error codes with unique codes")
    void should_have_all_error_codes_with_unique_codes() {
        // When
        java.util.Set<String> codes = new java.util.HashSet<>();
        for (CommonErrorCode errorCode : CommonErrorCode.values()) {
            codes.add(errorCode.getCode());
        }

        // Then
        assertThat(codes).hasSize(CommonErrorCode.values().length);
    }
}
