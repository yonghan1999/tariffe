package com.tariffe.common.api.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TDD Test for ApiResponse
 */
@DisplayName("ApiResponse Tests")
class ApiResponseTest {

    @Test
    @DisplayName("should create success response with data")
    void should_create_success_response_with_data() {
        // Given
        String data = "test-data";

        // When
        ApiResponse<String> response = ApiResponse.success(data);

        // Then
        assertThat(response.getCode()).isEqualTo("0000");
        assertThat(response.getMessage()).isEqualTo("Success");
        assertThat(response.getData()).isEqualTo(data);
        assertThat(response.getTimestamp()).isNotNull();
        assertThat(response.getTimestamp()).isGreaterThan(0);
    }

    @Test
    @DisplayName("should create success response with custom message and data")
    void should_create_success_response_with_custom_message_and_data() {
        // Given
        String data = "test-data";
        String message = "Operation completed successfully";

        // When
        ApiResponse<String> response = ApiResponse.success(message, data);

        // Then
        assertThat(response.getCode()).isEqualTo("0000");
        assertThat(response.getMessage()).isEqualTo(message);
        assertThat(response.getData()).isEqualTo(data);
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("should create error response with code and message")
    void should_create_error_response_with_code_and_message() {
        // Given
        String code = "9999";
        String message = "Custom error";

        // When
        ApiResponse<Void> response = ApiResponse.error(code, message);

        // Then
        assertThat(response.getCode()).isEqualTo(code);
        assertThat(response.getMessage()).isEqualTo(message);
        assertThat(response.getData()).isNull();
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("should create error response with ErrorCode")
    void should_create_error_response_with_error_code() {
        // When
        ApiResponse<Void> response = ApiResponse.error(CommonErrorCode.PARAM_ERROR);

        // Then
        assertThat(response.getCode()).isEqualTo("1001");
        assertThat(response.getMessage()).isEqualTo("Parameter error");
        assertThat(response.getData()).isNull();
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("should create error response with ErrorCode and custom message")
    void should_create_error_response_with_error_code_and_custom_message() {
        // Given
        String customMessage = "Invalid phone number format";

        // When
        ApiResponse<Void> response = ApiResponse.error(CommonErrorCode.PARAM_ERROR, customMessage);

        // Then
        assertThat(response.getCode()).isEqualTo("1001");
        assertThat(response.getMessage()).isEqualTo(customMessage);
        assertThat(response.getData()).isNull();
    }

    @Test
    @DisplayName("should set traceId correctly")
    void should_set_trace_id_correctly() {
        // Given
        String traceId = "trace-123456";

        // When
        ApiResponse<String> response = ApiResponse.<String>builder()
                .code("0000")
                .message("Success")
                .data("test")
                .traceId(traceId)
                .build();

        // Then
        assertThat(response.getTraceId()).isEqualTo(traceId);
    }

    @Test
    @DisplayName("should create success response with null data")
    void should_create_success_response_with_null_data() {
        // When
        ApiResponse<Void> response = ApiResponse.success(null);

        // Then
        assertThat(response.getCode()).isEqualTo("0000");
        assertThat(response.getData()).isNull();
    }

    @Test
    @DisplayName("should create error response with null data")
    void should_create_error_response_with_null_data() {
        // When
        ApiResponse<Object> response = ApiResponse.error("1001", "Error");

        // Then
        assertThat(response.getData()).isNull();
    }

    @Test
    @DisplayName("should have consistent timestamp on creation")
    void should_have_consistent_timestamp_on_creation() {
        // Given
        long beforeCreation = Instant.now().toEpochMilli();

        // When
        ApiResponse<String> response = ApiResponse.success("test");
        long afterCreation = Instant.now().toEpochMilli();

        // Then
        assertThat(response.getTimestamp()).isBetween(beforeCreation - 1000, afterCreation + 1000);
    }
}
