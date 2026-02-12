package com.tariffe.common.api.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.tariffe.common.api.response.CommonErrorCode;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for BusinessException and its subclasses
 */
@DisplayName("BusinessException Tests")
class BusinessExceptionTest {

    @Test
    @DisplayName("should create BusinessException with ErrorCode")
    void should_create_business_exception_with_error_code() {
        // When
        BusinessException ex = new BusinessException(CommonErrorCode.PARAM_ERROR);

        // Then
        assertThat(ex.getCode()).isEqualTo("1001");
        assertThat(ex.getMessage()).isEqualTo("Parameter error");
    }

    @Test
    @DisplayName("should create BusinessException with ErrorCode and custom message")
    void should_create_business_exception_with_error_code_and_custom_message() {
        // Given
        String customMessage = "Invalid phone number format";

        // When
        BusinessException ex = new BusinessException(CommonErrorCode.PARAM_ERROR, customMessage);

        // Then
        assertThat(ex.getCode()).isEqualTo("1001");
        assertThat(ex.getMessage()).isEqualTo(customMessage);
    }

    @Test
    @DisplayName("should create BusinessException with code and message")
    void should_create_business_exception_with_code_and_message() {
        // Given
        String code = "9999";
        String message = "Custom error";

        // When
        BusinessException ex = new BusinessException(code, message);

        // Then
        assertThat(ex.getCode()).isEqualTo(code);
        assertThat(ex.getMessage()).isEqualTo(message);
    }

    @Test
    @DisplayName("should create BusinessException with ErrorCode and cause")
    void should_create_business_exception_with_error_code_and_cause() {
        // Given
        Throwable cause = new RuntimeException("Root cause");

        // When
        BusinessException ex = new BusinessException(CommonErrorCode.SYSTEM_ERROR, cause);

        // Then
        assertThat(ex.getCode()).isEqualTo("5000");
        assertThat(ex.getMessage()).isEqualTo("System error");
        assertThat(ex.getCause()).isEqualTo(cause);
    }

    @Test
    @DisplayName("should create InsufficientBalanceException with balance info")
    void should_create_insufficient_balance_exception_with_balance_info() {
        // Given
        BigDecimal available = BigDecimal.valueOf(50);
        BigDecimal required = BigDecimal.valueOf(100);

        // When
        InsufficientBalanceException ex = new InsufficientBalanceException(available, required);

        // Then
        assertThat(ex.getCode()).isEqualTo("2003");
        assertThat(ex.getMessage()).contains("Insufficient balance");
        assertThat(ex.getAvailableBalance()).isEqualTo(available);
        assertThat(ex.getRequiredAmount()).isEqualTo(required);
    }

    @Test
    @DisplayName("should create ValidationErrorMessage with field and message")
    void should_create_validation_error_message_with_field_and_message() {
        // When
        ValidationErrorMessage errorMessage = ValidationErrorMessage.builder()
                .field("phoneNumber")
                .message("Invalid phone number format")
                .build();

        // Then
        assertThat(errorMessage.getField()).isEqualTo("phoneNumber");
        assertThat(errorMessage.getMessage()).isEqualTo("Invalid phone number format");
    }

    @Test
    @DisplayName("should create ValidationErrorMessage with setters")
    void should_create_validation_error_message_with_setters() {
        // Given
        ValidationErrorMessage errorMessage = new ValidationErrorMessage();

        // When
        errorMessage.setField("amount");
        errorMessage.setMessage("Amount must be positive");

        // Then
        assertThat(errorMessage.getField()).isEqualTo("amount");
        assertThat(errorMessage.getMessage()).isEqualTo("Amount must be positive");
    }

    @Test
    @DisplayName("should inherit from RuntimeException")
    void should_inherit_from_runtime_exception() {
        // When
        BusinessException ex = new BusinessException(CommonErrorCode.SYSTEM_ERROR);

        // Then
        assertThat(ex).isInstanceOf(RuntimeException.class);
    }
}
