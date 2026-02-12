package com.tariffe.common.security.signature;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for SignatureGenerator
 *
 * <p>Test naming convention: should_[expected result]_when_[condition]
 */
@DisplayName("SignatureGenerator Tests")
class SignatureGeneratorTest {

    private final SignatureGenerator signatureGenerator = new SignatureGenerator();

    @Nested
    @DisplayName("generate() method tests")
    class GenerateTests {

        @Test
        @DisplayName("should generate valid signature when params provided")
        void should_generate_valid_signature_when_params_provided() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            params.put("orderNo", "TF202502120001");
            params.put("amount", "50.00");
            String secretKey = "test-secret-key-123456";

            // When
            String signature = signatureGenerator.generate(params, secretKey);

            // Then
            assertThat(signature).isNotEmpty();
            assertThat(signature).hasSize(64); // SHA256 hex string length
            assertThat(signature).matches("[a-fA-F0-9]{64}");
        }

        @Test
        @DisplayName("should generate same signature for same params")
        void should_generate_same_signature_for_same_params() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            params.put("orderNo", "TF202502120001");
            params.put("amount", "50.00");
            String secretKey = "test-secret-key-123456";

            // When
            String signature1 = signatureGenerator.generate(params, secretKey);
            String signature2 = signatureGenerator.generate(params, secretKey);

            // Then
            assertThat(signature1).isEqualTo(signature2);
        }

        @Test
        @DisplayName("should generate different signature for different params")
        void should_generate_different_signature_for_different_params() {
            // Given
            Map<String, String> params1 = new TreeMap<>();
            params1.put("merchantId", "10001");
            params1.put("orderNo", "TF202502120001");
            params1.put("amount", "50.00");

            Map<String, String> params2 = new TreeMap<>();
            params2.put("merchantId", "10001");
            params2.put("orderNo", "TF202502120001");
            params2.put("amount", "100.00"); // Different amount

            String secretKey = "test-secret-key-123456";

            // When
            String signature1 = signatureGenerator.generate(params1, secretKey);
            String signature2 = signatureGenerator.generate(params2, secretKey);

            // Then
            assertThat(signature1).isNotEqualTo(signature2);
        }

        @Test
        @DisplayName("should generate different signature for different secret keys")
        void should_generate_different_signature_for_different_secret_keys() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            params.put("orderNo", "TF202502120001");

            // When
            String signature1 = signatureGenerator.generate(params, "secret-key-1");
            String signature2 = signatureGenerator.generate(params, "secret-key-2");

            // Then
            assertThat(signature1).isNotEqualTo(signature2);
        }

        @Test
        @DisplayName("should throw exception when params is null")
        void should_throw_exception_when_params_is_null() {
            // Given
            String secretKey = "test-secret-key";

            // When & Then
            assertThatThrownBy(() -> signatureGenerator.generate(null, secretKey))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("params cannot be null");
        }

        @Test
        @DisplayName("should throw exception when secretKey is null")
        void should_throw_exception_when_secret_key_is_null() {
            // Given
            Map<String, String> params = new HashMap<>();
            params.put("key", "value");

            // When & Then
            assertThatThrownBy(() -> signatureGenerator.generate(params, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("secretKey cannot be null or empty");
        }

        @Test
        @DisplayName("should throw exception when secretKey is empty")
        void should_throw_exception_when_secret_key_is_empty() {
            // Given
            Map<String, String> params = new HashMap<>();
            params.put("key", "value");
            String emptySecretKey = "";

            // When & Then
            assertThatThrownBy(() -> signatureGenerator.generate(params, emptySecretKey))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("secretKey cannot be null or empty");
        }

        @Test
        @DisplayName("should handle empty params map")
        void should_handle_empty_params_map() {
            // Given
            Map<String, String> params = new HashMap<>();
            String secretKey = "test-secret-key";

            // When
            String signature = signatureGenerator.generate(params, secretKey);

            // Then
            assertThat(signature).isNotEmpty();
            assertThat(signature).hasSize(64);
        }

        @Test
        @DisplayName("should ignore sign field in params")
        void should_ignore_sign_field_in_params() {
            // Given
            Map<String, String> paramsWithSign = new TreeMap<>();
            paramsWithSign.put("merchantId", "10001");
            paramsWithSign.put("sign", "old-signature-value");

            Map<String, String> paramsWithoutSign = new TreeMap<>();
            paramsWithoutSign.put("merchantId", "10001");

            String secretKey = "test-secret-key";

            // When
            String signature1 = signatureGenerator.generate(paramsWithSign, secretKey);
            String signature2 = signatureGenerator.generate(paramsWithoutSign, secretKey);

            // Then
            assertThat(signature1).isEqualTo(signature2);
        }

        @Test
        @DisplayName("should handle special characters in params")
        void should_handle_special_characters_in_params() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("name", "Test & Company <Special>");
            params.put("description", "Line1\nLine2");
            String secretKey = "test-secret-key";

            // When
            String signature = signatureGenerator.generate(params, secretKey);

            // Then
            assertThat(signature).isNotEmpty();
            assertThat(signature).hasSize(64);
        }
    }

    @Nested
    @DisplayName("generateWithTimestamp() method tests")
    class GenerateWithTimestampTests {

        @Test
        @DisplayName("should generate signature with timestamp")
        void should_generate_signature_with_timestamp() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            params.put("orderNo", "TF202502120001");
            String secretKey = "test-secret-key";
            long timestamp = System.currentTimeMillis();

            // When
            String signature = signatureGenerator.generateWithTimestamp(params, secretKey, timestamp);

            // Then
            assertThat(signature).isNotEmpty();
            assertThat(signature).hasSize(64);
        }

        @Test
        @DisplayName("should generate different signature for different timestamps")
        void should_generate_different_signature_for_different_timestamps() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            String secretKey = "test-secret-key";
            long timestamp1 = System.currentTimeMillis();
            long timestamp2 = timestamp1 + 1000;

            // When
            String signature1 = signatureGenerator.generateWithTimestamp(params, secretKey, timestamp1);
            String signature2 = signatureGenerator.generateWithTimestamp(params, secretKey, timestamp2);

            // Then
            assertThat(signature1).isNotEqualTo(signature2);
        }

        @Test
        @DisplayName("should include timestamp in signature calculation")
        void should_include_timestamp_in_signature_calculation() {
            // Given
            Map<String, String> params = new TreeMap<>();
            params.put("merchantId", "10001");
            String secretKey = "test-secret-key";
            long timestamp = 1707734400000L;

            // When
            String signatureWithTimestamp = signatureGenerator.generateWithTimestamp(params, secretKey, timestamp);
            String signatureWithoutTimestamp = signatureGenerator.generate(params, secretKey);

            // Then
            assertThat(signatureWithTimestamp).isNotEqualTo(signatureWithoutTimestamp);
        }

        @Test
        @DisplayName("should throw exception when params is null for generateWithTimestamp")
        void should_throw_exception_when_params_is_null_for_generate_with_timestamp() {
            // Given
            String secretKey = "test-secret-key";
            long timestamp = System.currentTimeMillis();

            // When & Then
            assertThatThrownBy(() -> signatureGenerator.generateWithTimestamp(null, secretKey, timestamp))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("params cannot be null");
        }
    }
}
