package com.tariffe.common.api.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TDD Test for MerchantRegisterRequest validation
 */
@DisplayName("MerchantRegisterRequest Validation Tests")
class MerchantRegisterRequestTest {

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
        MerchantRegisterRequest request = new MerchantRegisterRequest();
        request.setMerchantName("Test Merchant");
        request.setContactName("John Doe");
        request.setContactPhone("13800138000");
        request.setContactEmail("john@example.com");
        request.setNotifyUrl("https://example.com/callback");
        request.setIpWhitelist(Arrays.asList("192.168.1.1", "192.168.1.2"));

        // When
        Set<ConstraintViolation<MerchantRegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should fail validation when merchant name is null")
    void should_fail_validation_when_merchant_name_null() {
        // Given
        MerchantRegisterRequest request = createValidRequest();
        request.setMerchantName(null);

        // When
        Set<ConstraintViolation<MerchantRegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
        assertThat(violations.stream().anyMatch(v -> v.getMessage().equals("Merchant name cannot be empty")))
               	.isTrue();
    }

    @Test
    @DisplayName("should fail validation when merchant name exceeds max length")
    void should_fail_validation_when_merchant_name_too_long() {
        // Given
        MerchantRegisterRequest request = createValidRequest();
        request.setMerchantName("A".repeat(129));

        // When
        Set<ConstraintViolation<MerchantRegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("should fail validation when contact name is null")
    void should_fail_validation_when_contact_name_null() {
        // Given
        MerchantRegisterRequest request = createValidRequest();
        request.setContactName(null);

        // When
        Set<ConstraintViolation<MerchantRegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("should fail validation when contact phone is invalid")
    void should_fail_validation_when_contact_phone_invalid() {
        // Given
        MerchantRegisterRequest request = createValidRequest();
        request.setContactPhone("12345");

        // When
        Set<ConstraintViolation<MerchantRegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
        assertThat(violations.stream().anyMatch(v -> v.getMessage().equals("Invalid phone number format")))
               	.isTrue();
    }

    @Test
    @DisplayName("should pass validation when contact phone is null")
    void should_pass_validation_when_contact_phone_null() {
        // Given
        MerchantRegisterRequest request = createValidRequest();
        request.setContactPhone(null);

        // When
        Set<ConstraintViolation<MerchantRegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should fail validation when contact email is invalid")
    void should_fail_validation_when_contact_email_invalid() {
        // Given
        MerchantRegisterRequest request = createValidRequest();
        request.setContactEmail("invalid-email");

        // When
        Set<ConstraintViolation<MerchantRegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
        assertThat(violations.stream().anyMatch(v -> v.getMessage().equals("Invalid email format"))).isTrue();
    }

    @Test
    @DisplayName("should pass validation when contact email is null")
    void should_pass_validation_when_contact_email_null() {
        // Given
        MerchantRegisterRequest request = createValidRequest();
        request.setContactEmail(null);

        // When
        Set<ConstraintViolation<MerchantRegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should fail validation when notify URL exceeds max length")
    void should_fail_validation_when_notify_url_too_long() {
        // Given
        MerchantRegisterRequest request = createValidRequest();
        request.setNotifyUrl("https://example.com/" + "A".repeat(512));

        // When
        Set<ConstraintViolation<MerchantRegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("should pass validation when notify URL is null")
    void should_pass_validation_when_notify_url_null() {
        // Given
        MerchantRegisterRequest request = createValidRequest();
        request.setNotifyUrl(null);

        // When
        Set<ConstraintViolation<MerchantRegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should pass validation when IP whitelist is null")
    void should_pass_validation_when_ip_whitelist_null() {
        // Given
        MerchantRegisterRequest request = createValidRequest();
        request.setIpWhitelist(null);

        // When
        Set<ConstraintViolation<MerchantRegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("should pass validation with minimal required fields")
    void should_pass_validation_with_minimal_required_fields() {
        // Given
        MerchantRegisterRequest request = new MerchantRegisterRequest();
        request.setMerchantName("Test Merchant");
        request.setContactName("John Doe");

        // When
        Set<ConstraintViolation<MerchantRegisterRequest>> violations = validator.validate(request);

        // Then
        assertThat(violations).isEmpty();
    }

    private MerchantRegisterRequest createValidRequest() {
        MerchantRegisterRequest request = new MerchantRegisterRequest();
        request.setMerchantName("Test Merchant");
        request.setContactName("John Doe");
        request.setContactPhone("13800138000");
        request.setContactEmail("john@example.com");
        request.setNotifyUrl("https://example.com/callback");
        request.setIpWhitelist(Arrays.asList("192.168.1.1", "192.168.1.2"));
        return request;
    }
}
