package com.tariffe.common.api.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TDD Test for RechargeRequest validation
 */
@DisplayName("RechargeRequest Validation Tests")
class RechargeRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("should pass validation when request is valid")
    void should_pass_validation_when_request_valid() {
        // Given
        RechargeRequest request = new RechargeRequest();
        request.setMerchantId("10001");
        request.setMerchantOrderNo("M202502120001");
        request.setPhoneNumber("13800138000");
        request.setAmount(new BigDecimal("50.00"));
        request.setTimestamp(System.currentTimeMillis());
        request.setSign("test-sign");

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should fail validation when phone number is invalid")
    void should_fail_validation_when_phone_invalid() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setPhoneNumber("12345");

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Invalid phone number format");
    }

    @Test
    @DisplayName("should fail validation when phone number is null")
    void should_fail_validation_when_phone_null() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setPhoneNumber(null);

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
        assertThat(violations.stream().anyMatch(v -> v.getMessage().equals("Phone number cannot be empty"))).isTrue();
    }

    @Test
    @DisplayName("should fail validation when phone number is blank")
    void should_fail_validation_when_phone_blank() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setPhoneNumber("");

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("should fail validation when amount is negative")
    void should_fail_validation_when_amount_negative() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setAmount(new BigDecimal("-10.00"));

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
        assertThat(violations.stream().anyMatch(v -> v.getMessage().contains("must be greater than")))
               	.isTrue();
    }

    @Test
    @DisplayName("should fail validation when amount is zero")
    void should_fail_validation_when_amount_zero() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setAmount(BigDecimal.ZERO);

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("should fail validation when amount exceeds maximum")
    void should_fail_validation_when_amount_too_large() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setAmount(new BigDecimal("15000.00"));

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
        assertThat(violations.stream().anyMatch(v -> v.getMessage().contains("10000"))).isTrue();
    }

    @Test
    @DisplayName("should pass validation when amount is exactly minimum")
    void should_pass_validation_when_amount_is_minimum() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setAmount(new BigDecimal("0.01"));

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should pass validation when amount is exactly maximum")
    void should_pass_validation_when_amount_is_maximum() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setAmount(new BigDecimal("10000.00"));

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should fail validation when merchant order number is null")
    void should_fail_validation_when_merchant_order_no_null() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setMerchantOrderNo(null);

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("should fail validation when merchant order number exceeds max length")
    void should_fail_validation_when_merchant_order_no_too_long() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setMerchantOrderNo("A".repeat(65));

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("should pass validation when callback URL is not provided")
    void should_pass_validation_when_callback_url_not_provided() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setCallbackUrl(null);

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should fail validation when callback URL exceeds max length")
    void should_fail_validation_when_callback_url_too_long() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setCallbackUrl("https://example.com/" + "A".repeat(512));

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("should fail validation when merchant ID is null")
    void should_fail_validation_when_merchant_id_null() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setMerchantId(null);

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("should fail validation when timestamp is null")
    void should_fail_validation_when_timestamp_null() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setTimestamp(null);

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("should fail validation when sign is null")
    void should_fail_validation_when_sign_null() {
        // Given
        RechargeRequest request = createValidRequest();
        request.setSign(null);

        // When
        Set<ConstraintViolation<RechargeRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("should inherit from BaseRequest")
    void should_inherit_from_base_request() {
        // When
        RechargeRequest request = new RechargeRequest();

        // Then
        assertThat(request).isInstanceOf(BaseRequest.class);
    }

    private RechargeRequest createValidRequest() {
        RechargeRequest request = new RechargeRequest();
        request.setMerchantId("10001");
        request.setMerchantOrderNo("M202502120001");
        request.setPhoneNumber("13800138000");
        request.setAmount(new BigDecimal("50.00"));
        request.setTimestamp(System.currentTimeMillis());
        request.setSign("test-sign");
        return request;
    }
}
