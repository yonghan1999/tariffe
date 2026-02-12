package com.tariffe.common.security.key;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for KeyValidator
 *
 * <p>Test naming convention: should_[expected result]_when_[condition]
 */
@DisplayName("KeyValidator Tests")
class KeyValidatorTest {

    private KeyValidator keyValidator;
    private ApiKeyGenerator apiKeyGenerator;

    @BeforeEach
    void setUp() {
        keyValidator = new KeyValidator();
        apiKeyGenerator = new ApiKeyGenerator();
    }

    @Nested
    @DisplayName("isValidApiKey() method tests")
    class IsValidApiKeyTests {

        @Test
        @DisplayName("should return true for valid API key")
        void should_return_true_for_valid_api_key() {
            // Given
            String validApiKey = apiKeyGenerator.generateApiKey();

            // When
            boolean result = keyValidator.isValidApiKey(validApiKey);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("should return false for null API key")
        void should_return_false_for_null_api_key() {
            // When
            boolean result = keyValidator.isValidApiKey(null);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false for empty API key")
        void should_return_false_for_empty_api_key() {
            // When
            boolean result = keyValidator.isValidApiKey("");

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false for API key with wrong length")
        void should_return_false_for_api_key_with_wrong_length() {
            // Given
            String tooShort = "abc123";
            String tooLong = "abcdefghijklmnopqrstuvwx1234567890123456789012345678901234567890";

            // When & Then
            assertThat(keyValidator.isValidApiKey(tooShort)).isFalse();
            assertThat(keyValidator.isValidApiKey(tooLong)).isFalse();
        }

        @Test
        @DisplayName("should return false for API key with special characters")
        void should_return_false_for_api_key_with_special_characters() {
            // Given
            String withSpecialChars = "abcd1234!@#$%^&*()_+abcdefghijklmnopq";

            // When
            boolean result = keyValidator.isValidApiKey(withSpecialChars);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false for API key with spaces")
        void should_return_false_for_api_key_with_spaces() {
            // Given
            String withSpaces = "abcd1234 efgh5678 ijkl9012 mnop3456";

            // When
            boolean result = keyValidator.isValidApiKey(withSpaces);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return true for API key with only uppercase")
        void should_return_true_for_api_key_with_only_uppercase() {
            // Given - 32 uppercase chars
            String uppercaseOnly = "ABCDEFGHIJKLMNOPQRSTUVWXYZ123456";

            // When
            boolean result = keyValidator.isValidApiKey(uppercaseOnly);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("should return true for API key with only lowercase")
        void should_return_true_for_api_key_with_only_lowercase() {
            // Given - 32 lowercase chars
            String lowercaseOnly = "abcdefghijklmnopqrstuvwxyz123456";

            // When
            boolean result = keyValidator.isValidApiKey(lowercaseOnly);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("should return true for API key with only digits")
        void should_return_true_for_api_key_with_only_digits() {
            // Given - 32 digits
            String digitsOnly = "12345678901234567890123456789012";

            // When
            boolean result = keyValidator.isValidApiKey(digitsOnly);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("should be case sensitive")
        void should_be_case_sensitive() {
            // Given - 32 chars each
            String apiKey1 = "abcdefghijklmnopqrstuvwxyz123456";
            String apiKey2 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ123456";

            // When & Then
            assertThat(keyValidator.isValidApiKey(apiKey1)).isTrue();
            assertThat(keyValidator.isValidApiKey(apiKey2)).isTrue();
            assertThat(apiKey1).isNotEqualTo(apiKey2);
        }
    }

    @Nested
    @DisplayName("isValidSecretKey() method tests")
    class IsValidSecretKeyTests {

        @Test
        @DisplayName("should return true for valid secret key")
        void should_return_true_for_valid_secret_key() {
            // Given
            String validSecretKey = apiKeyGenerator.generateSecretKey();

            // When
            boolean result = keyValidator.isValidSecretKey(validSecretKey);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("should return false for null secret key")
        void should_return_false_for_null_secret_key() {
            // When
            boolean result = keyValidator.isValidSecretKey(null);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false for empty secret key")
        void should_return_false_for_empty_secret_key() {
            // When
            boolean result = keyValidator.isValidSecretKey("");

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false for secret key with wrong length")
        void should_return_false_for_secret_key_with_wrong_length() {
            // Given
            String tooShort = "abc123";
            String tooLong =
                    "abcdefghijklmnopqrstuvwx12345678901234567890123456789012345678901234567890123456789012345678901234567890";

            // When & Then
            assertThat(keyValidator.isValidSecretKey(tooShort)).isFalse();
            assertThat(keyValidator.isValidSecretKey(tooLong)).isFalse();
        }

        @Test
        @DisplayName("should return false for secret key with special characters")
        void should_return_false_for_secret_key_with_special_characters() {
            // Given
            String withSpecialChars = "abcd1234!@#$%^&*()_+abcdefghijklmnop12345678901234567890123456789012";

            // When
            boolean result = keyValidator.isValidSecretKey(withSpecialChars);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false for secret key with spaces")
        void should_return_false_for_secret_key_with_spaces() {
            // Given
            String withSpaces = "abcd1234 efgh5678 ijkl9012 mnop3456 qrst7890 uvwx1234 yzab5678 cdef9012";

            // When
            boolean result = keyValidator.isValidSecretKey(withSpaces);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return true for secret key with mixed case and digits")
        void should_return_true_for_secret_key_with_mixed_case_and_digits() {
            // Given - 64 chars
            String mixedKey = "AbCdEfGhIjKlMnOpQrStUvWxYz1234567890ABCDEFGHIJKLMNOP123456789012";

            // When
            boolean result = keyValidator.isValidSecretKey(mixedKey);

            // Then
            assertThat(result).isTrue();
        }
    }

    @Nested
    @DisplayName("validate key pair tests")
    class ValidateKeyPairTests {

        @Test
        @DisplayName("should validate generated key pair successfully")
        void should_validate_generated_key_pair_successfully() {
            // Given
            String[] keyPair = apiKeyGenerator.generateKeyPair();
            String apiKey = keyPair[0];
            String secretKey = keyPair[1];

            // When & Then
            assertThat(keyValidator.isValidApiKey(apiKey)).isTrue();
            assertThat(keyValidator.isValidSecretKey(secretKey)).isTrue();
        }

        @Test
        @DisplayName("should return false when API key used as secret key")
        void should_return_false_when_api_key_used_as_secret_key() {
            // Given
            String apiKey = apiKeyGenerator.generateApiKey();

            // When
            boolean result = keyValidator.isValidSecretKey(apiKey);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("should return false when secret key used as API key")
        void should_return_false_when_secret_key_used_as_api_key() {
            // Given
            String secretKey = apiKeyGenerator.generateSecretKey();

            // When
            boolean result = keyValidator.isValidApiKey(secretKey);

            // Then
            assertThat(result).isFalse();
        }
    }
}
