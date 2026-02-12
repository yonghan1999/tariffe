package com.tariffe.common.api.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Unified API response format for all endpoints.
 *
 * @param <T> the type of data in the response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /**
     * Response code (e.g., "0000" for success, "1001" for parameter error)
     */
    private String code;

    /**
     * Response message
     */
    private String message;

    /**
     * Response data
     */
    private T data;

    /**
     * Response timestamp in milliseconds
     */
    @Builder.Default
    private Long timestamp = Instant.now().toEpochMilli();

    /**
     * Trace ID for request tracking
     */
    private String traceId;

    /**
     * Create a success response with data.
     *
     * @param data the response data
     * @param <T>  the type of data
     * @return success response
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .code(CommonErrorCode.SUCCESS.getCode())
                .message(CommonErrorCode.SUCCESS.getMessage())
                .data(data)
                .build();
    }

    /**
     * Create a success response with custom message and data.
     *
     * @param message the success message
     * @param data    the response data
     * @param <T>     the type of data
     * @return success response
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .code(CommonErrorCode.SUCCESS.getCode())
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Create an error response with code and message.
     *
     * @param code    the error code
     * @param message the error message
     * @param <T>     the type (typically Void for errors)
     * @return error response
     */
    public static <T> ApiResponse<T> error(String code, String message) {
        return ApiResponse.<T>builder()
                .code(code)
                .message(message)
                .build();
    }

    /**
     * Create an error response from ErrorCode.
     *
     * @param errorCode the error code enum
     * @param <T>       the type (typically Void for errors)
     * @return error response
     */
    public static <T> ApiResponse<T> error(ErrorCode errorCode) {
        return ApiResponse.<T>builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();
    }

    /**
     * Create an error response from ErrorCode with custom message.
     *
     * @param errorCode the error code enum
     * @param message   the custom error message
     * @param <T>       the type (typically Void for errors)
     * @return error response
     */
    public static <T> ApiResponse<T> error(ErrorCode errorCode, String message) {
        return ApiResponse.<T>builder()
                .code(errorCode.getCode())
                .message(message)
                .build();
    }
}
