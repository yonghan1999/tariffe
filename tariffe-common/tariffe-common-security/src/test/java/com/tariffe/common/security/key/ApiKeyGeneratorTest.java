package com.tariffe.common.security.key;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for ApiKeyGenerator
 *
 * <p>Test naming convention: should_[expected result]_when_[condition]
 */
@DisplayName("ApiKeyGenerator Tests")
class ApiKeyGeneratorTest {

    private final ApiKeyGenerator apiKeyGenerator = new ApiKeyGenerator();

    @Nested
    @DisplayName("generateApiKey() method tests")
    class GenerateApiKeyTests {

        @Test
        @DisplayName("should generate API key with 32 characters")
        void should_generate_api_key_with_32_characters() {
            // When
            String apiKey = apiKeyGenerator.generateApiKey();

            // Then
            assertThat(apiKey).isNotEmpty();
            assertThat(apiKey).hasSize(32);
        }

        @Test
        @DisplayName("should generate alphanumeric API key")
        void should_generate_alphanumeric_api_key() {
            // When
            String apiKey = apiKeyGenerator.generateApiKey();

            // Then
            assertThat(apiKey).matches("[A-Za-z0-9]{32}");
        }

        @Test
        @DisplayName("should generate different API keys on each call")
        void should_generate_different_api_keys_on_each_call() {
            // When
            String apiKey1 = apiKeyGenerator.generateApiKey();
            String apiKey2 = apiKeyGenerator.generateApiKey();
            String apiKey3 = apiKeyGenerator.generateApiKey();

            // Then
            assertThat(apiKey1).isNotEqualTo(apiKey2);
            assertThat(apiKey2).isNotEqualTo(apiKey3);
            assertThat(apiKey1).isNotEqualTo(apiKey3);
        }

        @Test
        @DisplayName("should generate multiple unique API keys")
        void should_generate_multiple_unique_api_keys() {
            // Given
            int count = 100;

            // When & Then
            long uniqueCount = java.util.stream.IntStream.range(0, count)
                    .mapToObj(i -> apiKeyGenerator.generateApiKey())
                    .distinct()
                    .count();

            assertThat(uniqueCount).isEqualTo(count);
        }
    }

    @Nested
    @DisplayName("generateSecretKey() method tests")
    class GenerateSecretKeyTests {

        @Test
        @DisplayName("should generate secret key with 64 characters")
        void should_generate_secret_key_with_64_characters() {
            // When
            String secretKey = apiKeyGenerator.generateSecretKey();

            // Then
            assertThat(secretKey).isNotEmpty();
            assertThat(secretKey).hasSize(64);
        }

        @Test
        @DisplayName("should generate alphanumeric secret key")
        void should_generate_alphanumeric_secret_key() {
            // When
            String secretKey = apiKeyGenerator.generateSecretKey();

            // Then
            assertThat(secretKey).matches("[A-Za-z0-9]{64}");
        }

        @Test
        @DisplayName("should generate different secret keys on each call")
        void should_generate_different_secret_keys_on_each_call() {
            // When
            String secretKey1 = apiKeyGenerator.generateSecretKey();
            String secretKey2 = apiKeyGenerator.generateSecretKey();
            String secretKey3 = apiKeyGenerator.generateSecretKey();

            // Then
            assertThat(secretKey1).isNotEqualTo(secretKey2);
            assertThat(secretKey2).isNotEqualTo(secretKey3);
            assertThat(secretKey1).isNotEqualTo(secretKey3);
        }

        @Test
        @DisplayName("should generate multiple unique secret keys")
        void should_generate_multiple_unique_secret_keys() {
            // Given
            int count = 100;

            // When & Then
            long uniqueCount = java.util.stream.IntStream.range(0, count)
                    .mapToObj(i -> apiKeyGenerator.generateSecretKey())
                    .distinct()
                    .count();

            assertThat(uniqueCount).isEqualTo(count);
        }
    }

    @Nested
    @DisplayName("combined tests")
    class CombinedTests {

        @Test
        @DisplayName("should generate different API key and secret key")
        void should_generate_different_api_key_and_secret_key() {
            // When
            String apiKey = apiKeyGenerator.generateApiKey();
            String secretKey = apiKeyGenerator.generateSecretKey();

            // Then
            assertThat(apiKey).isNotEqualTo(secretKey);
            assertThat(apiKey).hasSize(32);
            assertThat(secretKey).hasSize(64);
        }

        @Test
        @DisplayName("should generate API key and secret key pair")
        void should_generate_api_key_and_secret_key_pair() {
            // When
            String[] keyPair = apiKeyGenerator.generateKeyPair();

            // Then
            assertThat(keyPair).hasSize(2);
            assertThat(keyPair[0]).hasSize(32); // API Key
            assertThat(keyPair[1]).hasSize(64); // Secret Key
            assertThat(keyPair[0]).isNotEqualTo(keyPair[1]);
        }

        @Test
        @DisplayName("should generate unique key pairs on each call")
        void should_generate_unique_key_pairs_on_each_call() {
            // When
            String[] pair1 = apiKeyGenerator.generateKeyPair();
            String[] pair2 = apiKeyGenerator.generateKeyPair();

            // Then
            assertThat(pair1[0]).isNotEqualTo(pair2[0]); // Different API keys
            assertThat(pair1[1]).isNotEqualTo(pair2[1]); // Different secret keys
        }
    }
}
