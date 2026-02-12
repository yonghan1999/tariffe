package com.tariffe.common.api.exception;

import com.tariffe.common.api.response.ApiResponse;
import com.tariffe.common.api.response.CommonErrorCode;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Global exception handler for API endpoints.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle business exceptions.
     *
     * @param e the business exception
     * @return error response
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException e) {
        log.warn("Business exception occurred: code={}, message={}", e.getCode(), e.getMessage());

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .code(e.getCode())
                .message(e.getMessage())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Handle parameter validation exceptions (MethodArgumentNotValidException).
     *
     * @param e the validation exception
     * @return error response with validation details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<List<ValidationErrorMessage>>> handleValidationException(
            MethodArgumentNotValidException e) {
        log.warn("Validation exception occurred: {}", e.getMessage());

        List<ValidationErrorMessage> errors = e.getBindingResult().getFieldErrors().stream()
                .map(error -> ValidationErrorMessage.builder()
                        .field(error.getField())
                        .message(error.getDefaultMessage())
                        .build())
                .collect(Collectors.toList());

        ApiResponse<List<ValidationErrorMessage>> response = ApiResponse.<List<ValidationErrorMessage>>builder()
                .code(CommonErrorCode.PARAM_ERROR.getCode())
                .message(CommonErrorCode.PARAM_ERROR.getMessage())
                .data(errors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Handle constraint violation exceptions (ConstraintViolationException).
     *
     * @param e the constraint violation exception
     * @return error response with validation details
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<List<ValidationErrorMessage>>> handleConstraintViolation(
            ConstraintViolationException e) {
        log.warn("Constraint violation occurred: {}", e.getMessage());

        List<ValidationErrorMessage> errors = e.getConstraintViolations().stream()
                .map(violation -> ValidationErrorMessage.builder()
                        .field(extractFieldName(violation))
                        .message(violation.getMessage())
                        .build())
                .collect(Collectors.toList());

        ApiResponse<List<ValidationErrorMessage>> response = ApiResponse.<List<ValidationErrorMessage>>builder()
                .code(CommonErrorCode.PARAM_ERROR.getCode())
                .message(CommonErrorCode.PARAM_ERROR.getMessage())
                .data(errors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Handle unknown exceptions.
     *
     * @param e the exception
     * @return error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception e) {
        log.error("Unexpected exception occurred", e);

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .code(CommonErrorCode.SYSTEM_ERROR.getCode())
                .message(CommonErrorCode.SYSTEM_ERROR.getMessage())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * Extract field name from constraint violation.
     *
     * @param violation the constraint violation
     * @return the field name
     */
    private String extractFieldName(ConstraintViolation<?> violation) {
        String propertyPath = violation.getPropertyPath().toString();
        // Extract the last part of the path (field name)
        int lastDot = propertyPath.lastIndexOf('.');
        if (lastDot >= 0 && lastDot < propertyPath.length() - 1) {
            return propertyPath.substring(lastDot + 1);
        }
        return propertyPath;
    }
}
