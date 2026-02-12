package com.tariffe.common.api.response;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Additional tests for ErrorCode interface
 */
@DisplayName("ErrorCode Interface Tests")
class ErrorCodeTest {

    @Test
    @DisplayName("should implement ErrorCode interface correctly")
    void should_implement_error_code_interface_correctly() {
        // Given
        ErrorCode errorCode = CommonErrorCode.SUCCESS;

        // Then
        assertThat(errorCode.getCode()).isEqualTo("0000");
        assertThat(errorCode.getMessage()).isEqualTo("Success");
    }

    @Test
    @DisplayName("should create custom ErrorCode implementation")
    void should_create_custom_error_code_implementation() {
        // Given
        ErrorCode customErrorCode = new ErrorCode() {
            @Override
            public String getCode() {
                return "CUSTOM001";
            }

            @Override
            public String getMessage() {
                return "Custom error message";
            }
        };

        // Then
        assertThat(customErrorCode.getCode()).isEqualTo("CUSTOM001");
        assertThat(customErrorCode.getMessage()).isEqualTo("Custom error message");
    }

    @Test
    @DisplayName("should verify all CommonErrorCode values implement ErrorCode")
    void should_verify_all_common_error_code_values_implement_error_code() {
        // When
        for (CommonErrorCode errorCode : CommonErrorCode.values()) {
            // Then
            assertThat(errorCode).isInstanceOf(ErrorCode.class);
            assertThat(errorCode.getCode()).isNotEmpty();
            assertThat(errorCode.getMessage()).isNotEmpty();
        }
    }
}
