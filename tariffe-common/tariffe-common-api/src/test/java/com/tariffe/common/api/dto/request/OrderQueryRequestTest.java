package com.tariffe.common.api.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TDD Test for OrderQueryRequest validation
 */
@DisplayName("OrderQueryRequest Validation Tests")
class OrderQueryRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("should pass validation when request has order number")
    void should_pass_validation_when_has_order_no() {
        // Given
        OrderQueryRequest request = new OrderQueryRequest();
        request.setMerchantId("10001");
        request.setOrderNo("O202502120001");
        request.setTimestamp(System.currentTimeMillis());
        request.setSign("test-sign");

        // When
        Set<ConstraintViolation<OrderQueryRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should pass validation when request has merchant order number")
    void should_pass_validation_when_has_merchant_order_no() {
        // Given
        OrderQueryRequest request = new OrderQueryRequest();
        request.setMerchantId("10001");
        request.setMerchantOrderNo("M202502120001");
        request.setTimestamp(System.currentTimeMillis());
        request.setSign("test-sign");

        // When
        Set<ConstraintViolation<OrderQueryRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should pass validation when both order numbers provided")
    void should_pass_validation_when_both_order_numbers_provided() {
        // Given
        OrderQueryRequest request = new OrderQueryRequest();
        request.setMerchantId("10001");
        request.setOrderNo("O202502120001");
        request.setMerchantOrderNo("M202502120001");
        request.setTimestamp(System.currentTimeMillis());
        request.setSign("test-sign");

        // When
        Set<ConstraintViolation<OrderQueryRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should fail validation when neither order number provided")
    void should_fail_validation_when_neither_order_number_provided() {
        // Given
        OrderQueryRequest request = new OrderQueryRequest();
        request.setMerchantId("10001");
        request.setTimestamp(System.currentTimeMillis());
        request.setSign("test-sign");

        // When
        Set<ConstraintViolation<OrderQueryRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("should inherit from BaseRequest")
    void should_inherit_from_base_request() {
        // When
        OrderQueryRequest request = new OrderQueryRequest();

        // Then
        assertThat(request).isInstanceOf(BaseRequest.class);
    }
}
