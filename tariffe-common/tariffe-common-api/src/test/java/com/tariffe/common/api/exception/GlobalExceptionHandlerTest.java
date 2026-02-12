package com.tariffe.common.api.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.tariffe.common.api.response.ApiResponse;
import com.tariffe.common.api.response.CommonErrorCode;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.hibernate.validator.internal.engine.path.PathImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

/**
 * TDD Test for GlobalExceptionHandler
 */
@DisplayName("GlobalExceptionHandler Tests")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("should handle business exception correctly")
    void should_handle_business_exception_correctly() {
        // Given
        InsufficientBalanceException ex = new InsufficientBalanceException(
                BigDecimal.valueOf(50), BigDecimal.valueOf(100));

        // When
        ResponseEntity<ApiResponse<Void>> response = handler.handleBusinessException(ex);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("2003");
        assertThat(response.getBody().getMessage()).contains("Insufficient balance");
        assertThat(response.getBody().getData()).isNull();
    }

    @Test
    @DisplayName("should handle business exception with custom message")
    void should_handle_business_exception_with_custom_message() {
        // Given
        String customMessage = "Merchant account frozen";
        BusinessException ex = new BusinessException(CommonErrorCode.MERCHANT_INACTIVE, customMessage);

        // When
        ResponseEntity<ApiResponse<Void>> response = handler.handleBusinessException(ex);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getCode()).isEqualTo("2002");
        assertThat(response.getBody().getMessage()).isEqualTo(customMessage);
    }

    @Test
    @DisplayName("should handle MethodArgumentNotValidException correctly")
    void should_handle_method_argument_not_valid_exception_correctly() {
        // Given
        MethodArgumentNotValidException ex = createMethodArgumentNotValidException("phoneNumber", "Invalid phone number format");

        // When
        ResponseEntity<ApiResponse<List<ValidationErrorMessage>>> response = handler.handleValidationException(ex);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("1001");
        assertThat(response.getBody().getData()).isNotEmpty();
        assertThat(response.getBody().getData().get(0).getField()).isEqualTo("phoneNumber");
        assertThat(response.getBody().getData().get(0).getMessage()).isEqualTo("Invalid phone number format");
    }

    @Test
    @DisplayName("should handle multiple validation errors")
    void should_handle_multiple_validation_errors() {
        // Given
        MethodArgumentNotValidException ex = createMethodArgumentNotValidException(
                new FieldError("object", "phoneNumber", "Invalid phone number"),
                new FieldError("object", "amount", "Amount must be positive")
        );

        // When
        ResponseEntity<ApiResponse<List<ValidationErrorMessage>>> response = handler.handleValidationException(ex);

        // Then
        assertThat(response.getBody().getData()).hasSize(2);
    }

    @Test
    @DisplayName("should handle ConstraintViolationException correctly")
    void should_handle_constraint_violation_exception_correctly() {
        // Given
        ConstraintViolationException ex = createConstraintViolationException("amount", "must be greater than 0");

        // When
        ResponseEntity<ApiResponse<List<ValidationErrorMessage>>> response = handler.handleConstraintViolation(ex);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("1001");
        assertThat(response.getBody().getData()).isNotEmpty();
        assertThat(response.getBody().getData().get(0).getField()).isEqualTo("amount");
        assertThat(response.getBody().getData().get(0).getMessage()).isEqualTo("must be greater than 0");
    }

    @Test
    @DisplayName("should handle unknown exception as system error")
    void should_handle_unknown_exception_as_system_error() {
        // Given
        Exception ex = new RuntimeException("Unexpected error");

        // When
        ResponseEntity<ApiResponse<Void>> response = handler.handleException(ex);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("5000");
        assertThat(response.getBody().getMessage()).isEqualTo("System error");
    }

    @Test
    @DisplayName("should handle NullPointerException as system error")
    void should_handle_null_pointer_exception_as_system_error() {
        // Given
        Exception ex = new NullPointerException("Null reference");

        // When
        ResponseEntity<ApiResponse<Void>> response = handler.handleException(ex);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().getCode()).isEqualTo("5000");
    }

    private MethodArgumentNotValidException createMethodArgumentNotValidException(String field, String message) {
        BindingResult bindingResult = new org.springframework.validation.BeanPropertyBindingResult(new Object(), "target");
        bindingResult.addError(new FieldError("target", field, message));
        return new MethodArgumentNotValidException(null, bindingResult);
    }

    private MethodArgumentNotValidException createMethodArgumentNotValidException(FieldError... errors) {
        BindingResult bindingResult = new org.springframework.validation.BeanPropertyBindingResult(new Object(), "target");
        for (FieldError error : errors) {
            bindingResult.addError(error);
        }
        return new MethodArgumentNotValidException(null, bindingResult);
    }

    @SuppressWarnings("unchecked")
    private ConstraintViolationException createConstraintViolationException(String property, String message) {
        Set<ConstraintViolation<?>> violations = new HashSet<>();

        // Create a mock constraint violation
        ConstraintViolation<Object> violation = new org.hibernate.validator.internal.engine.ConstraintViolationImpl<>(
                null,
                message,
                null,
                null,
                null,
                null,
                null,
                message,
                PathImpl.createPathFromString(property),
                null,
                null,
                null
        );
        violations.add(violation);

        return new ConstraintViolationException(violations);
    }
}
