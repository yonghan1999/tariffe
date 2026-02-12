package com.tariffe.common.security.signature;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for SignatureVerifier
 *
 * <p>Test naming convention: should_[expected result]_when_[condition]
 */
@DisplayName("SignatureVerifier Tests")
class SignatureVerifierTest {

    private SignatureGenerator signatureGenerator;
    private SignatureVerifier signatureVerifier;

    @BeforeEach
    void setUp() {
        signatureGenerator = new SignatureGenerator();
        signatureVerifier = new SignatureVerifier();
    }

    @Nested
    @DisplayName("verify() method tests")
    class VerifyTests {

        @Test
        @DisplayName("should return true when signature is valid")
        void should_return_true_when_signature_is_valid() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            params.put("orderNo", "TF202502120001");
            params.put("amount", "50.00");
            String secretKey = "test-secret-key-123456";

            String validSignature = signatureGenerator.generate(params, secretKey);

            // When
            boolean result = signatureVerifier.verify(params, secretKey, validSignature);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("should return false when signature is invalid")
        void should_return_false_when_signature_is_invalid() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            params.put("orderNo", "TF202502120001");
            String secretKey = "test-secret-key-123456";
            String invalidSignature = "invalid-signature-12345678901234567890123456789012";

            // When
            boolean result = signatureVerifier.verify(params, secretKey, invalidSignature);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false when signature format is wrong")
        void should_return_false_when_signature_format_is_wrong() {
            // Given
            Map<String, String> params = new HashMap<>();
            params.put("merchantId", "10001");
            String secretKey = "test-secret-key";
            String wrongFormatSignature = "not-hex-string!!!";

            // When
            boolean result = signatureVerifier.verify(params, secretKey, wrongFormatSignature);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false when signature is tampered")
        void should_return_false_when_signature_is_tampered() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            String secretKey = "test-secret-key";

            String validSignature = signatureGenerator.generate(params, secretKey);
            String tamperedSignature = validSignature.substring(0, 62) + "ff"; // Change last 2 chars

            // When
            boolean result = signatureVerifier.verify(params, secretKey, tamperedSignature);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false when using wrong secret key")
        void should_return_false_when_using_wrong_secret_key() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            String correctKey = "correct-secret-key";
            String wrongKey = "wrong-secret-key";

            String signature = signatureGenerator.generate(params, correctKey);

            // When
            boolean result = signatureVerifier.verify(params, wrongKey, signature);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false when params modified after signing")
        void should_return_false_when_params_modified_after_signing() {
            // Given
            Map<String, String> originalParams = new TreeMap<>();
            originalParams.put("merchantId", "10001");
            originalParams.put("amount", "50.00");
            String secretKey = "test-secret-key";

            String signature = signatureGenerator.generate(originalParams, secretKey);

            // Modify params
            originalParams.put("amount", "100.00");

            // When
            boolean result = signatureVerifier.verify(originalParams, secretKey, signature);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should throw exception when params is null")
        void should_throw_exception_when_params_is_null() {
            // Given
            String secretKey = "test-secret-key";
            String signature = "some-signature";

            // When & Then
            assertThatThrownBy(() -> signatureVerifier.verify(null, secretKey, signature))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("params cannot be null");
        }

        @Test
        @DisplayName("should throw exception when secretKey is null")
        void should_throw_exception_when_secret_key_is_null() {
            // Given
            Map<String, String> params = new HashMap<>();
            params.put("key", "value");
            String signature = "some-signature";

            // When & Then
            assertThatThrownBy(() -> signatureVerifier.verify(params, null, signature))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("secretKey cannot be null or empty");
        }

        @Test
        @DisplayName("should throw exception when signature is null")
        void should_throw_exception_when_signature_is_null() {
            // Given
            Map<String, String> params = new HashMap<>();
            params.put("key", "value");
            String secretKey = "test-secret-key";

            // When & Then
            assertThatThrownBy(() -> signatureVerifier.verify(params, secretKey, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("signature cannot be null or empty");
        }

        @Test
        @DisplayName("should throw exception when signature is empty")
        void should_throw_exception_when_signature_is_empty() {
            // Given
            Map<String, String> params = new HashMap<>();
            params.put("key", "value");
            String secretKey = "test-secret-key";
            String emptySignature = "";

            // When & Then
            assertThatThrownBy(() -> signatureVerifier.verify(params, secretKey, emptySignature))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("signature cannot be null or empty");
        }
    }

    @Nested
    @DisplayName("verifyWithTimestamp() method tests")
    class VerifyWithTimestampTests {

        @Test
        @DisplayName("should return true when timestamp is within tolerance")
        void should_return_true_when_timestamp_is_within_tolerance() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            String secretKey = "test-secret-key";
            long timestamp = System.currentTimeMillis();
            long toleranceMs = SignatureConstants.DEFAULT_TIMESTAMP_TOLERANCE;

            String signature = signatureGenerator.generateWithTimestamp(params, secretKey, timestamp);

            // When
            boolean result =
                    signatureVerifier.verifyWithTimestamp(params, secretKey, signature, timestamp, toleranceMs);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("should return true when timestamp is near the edge of tolerance")
        void should_return_true_when_timestamp_is_near_edge_of_tolerance() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            String secretKey = "test-secret-key";
            long toleranceMs = 5 * 60 * 1000L; // 5 minutes

            // Timestamp 4 minutes and 59 seconds ago (still within tolerance)
            long timestamp = System.currentTimeMillis() - (4 * 60 * 1000 + 59 * 1000);

            String signature = signatureGenerator.generateWithTimestamp(params, secretKey, timestamp);

            // When
            boolean result =
                    signatureVerifier.verifyWithTimestamp(params, secretKey, signature, timestamp, toleranceMs);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("should return false when timestamp is expired")
        void should_return_false_when_timestamp_is_expired() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            String secretKey = "test-secret-key";
            long toleranceMs = 5 * 60 * 1000L; // 5 minutes

            // Timestamp 6 minutes ago (expired)
            long expiredTimestamp = System.currentTimeMillis() - (6 * 60 * 1000);

            String signature = signatureGenerator.generateWithTimestamp(params, secretKey, expiredTimestamp);

            // When
            boolean result =
                    signatureVerifier.verifyWithTimestamp(params, secretKey, signature, expiredTimestamp, toleranceMs);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false when timestamp is in the future")
        void should_return_false_when_timestamp_is_in_the_future() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            String secretKey = "test-secret-key";
            long toleranceMs = 5 * 60 * 1000L;

            // Timestamp 10 minutes in the future
            long futureTimestamp = System.currentTimeMillis() + (10 * 60 * 1000);

            String signature = signatureGenerator.generateWithTimestamp(params, secretKey, futureTimestamp);

            // When
            boolean result =
                    signatureVerifier.verifyWithTimestamp(params, secretKey, signature, futureTimestamp, toleranceMs);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false when signature is invalid with timestamp")
        void should_return_false_when_signature_is_invalid_with_timestamp() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            String secretKey = "test-secret-key";
            long timestamp = System.currentTimeMillis();
            long toleranceMs = SignatureConstants.DEFAULT_TIMESTAMP_TOLERANCE;
            String invalidSignature = "invalid-signature-with-timestamp";

            // When
            boolean result =
                    signatureVerifier.verifyWithTimestamp(params, secretKey, invalidSignature, timestamp, toleranceMs);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should verify with custom tolerance")
        void should_verify_with_custom_tolerance() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            String secretKey = "test-secret-key";
            long timestamp = System.currentTimeMillis();
            long customToleranceMs = 10 * 60 * 1000L; // 10 minutes

            String signature = signatureGenerator.generateWithTimestamp(params, secretKey, timestamp);

            // When
            boolean result =
                    signatureVerifier.verifyWithTimestamp(params, secretKey, signature, timestamp, customToleranceMs);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("should extract timestamp from params and verify")
        void should_extract_timestamp_from_params_and_verify() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            String secretKey = "test-secret-key";
            long timestamp = System.currentTimeMillis();
            long toleranceMs = SignatureConstants.DEFAULT_TIMESTAMP_TOLERANCE;

            params.put("timestamp", String.valueOf(timestamp));
            String signature = signatureGenerator.generateWithTimestamp(params, secretKey, timestamp);

            // When
            boolean result = signatureVerifier.verifyWithTimestamp(params, secretKey, signature, toleranceMs);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("should return false when timestamp param is missing for auto extraction")
        void should_return_false_when_timestamp_param_is_missing_for_auto_extraction() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            String secretKey = "test-secret-key";
            String signature = "some-signature";
            long toleranceMs = SignatureConstants.DEFAULT_TIMESTAMP_TOLERANCE;

            // When
            boolean result = signatureVerifier.verifyWithTimestamp(params, secretKey, signature, toleranceMs);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false when timestamp param is invalid format")
        void should_return_false_when_timestamp_param_is_invalid_format() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            params.put("timestamp", "invalid-timestamp");
            String secretKey = "test-secret-key";
            String signature = "some-signature";
            long toleranceMs = SignatureConstants.DEFAULT_TIMESTAMP_TOLERANCE;

            // When
            boolean result = signatureVerifier.verifyWithTimestamp(params, secretKey, signature, toleranceMs);

            // Then
            assertThat(result).isFalse();
        }
    }
}
