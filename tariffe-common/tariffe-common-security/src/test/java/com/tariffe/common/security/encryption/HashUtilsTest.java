package com.tariffe.common.security.encryption;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for HashUtils
 *
 * <p>Test naming convention: should_[expected result]_when_[condition]
 */
@DisplayName("HashUtils Tests")
class HashUtilsTest {

    @Nested
    @DisplayName("md5() method tests")
    class Md5Tests {

        @Test
        @DisplayName("should generate MD5 hash successfully")
        void should_generate_md5_hash_successfully() {
            // Given
            String input = "test input";

            // When
            String hash = HashUtils.md5(input);

            // Then
            assertThat(hash).isNotEmpty();
            assertThat(hash).hasSize(32); // MD5 produces 128-bit = 32 hex chars
            assertThat(hash).matches("[a-f0-9]{32}");
        }

        @Test
        @DisplayName("should generate same hash for same input")
        void should_generate_same_hash_for_same_input() {
            // Given
            String input = "consistent input";

            // When
            String hash1 = HashUtils.md5(input);
            String hash2 = HashUtils.md5(input);

            // Then
            assertThat(hash1).isEqualTo(hash2);
        }

        @Test
        @DisplayName("should generate different hash for different input")
        void should_generate_different_hash_for_different_input() {
            // Given
            String input1 = "input1";
            String input2 = "input2";

            // When
            String hash1 = HashUtils.md5(input1);
            String hash2 = HashUtils.md5(input2);

            // Then
            assertThat(hash1).isNotEqualTo(hash2);
        }

        @Test
        @DisplayName("should handle empty string")
        void should_handle_empty_string() {
            // Given
            String input = "";

            // When
            String hash = HashUtils.md5(input);

            // Then
            assertThat(hash).isNotEmpty();
            assertThat(hash).hasSize(32);
            // Known MD5 hash of empty string
            assertThat(hash).isEqualTo("d41d8cd98f00b204e9800998ecf8427e");
        }

        @Test
        @DisplayName("should throw exception when input is null")
        void should_throw_exception_when_input_is_null() {
            // When & Then
            assertThatThrownBy(() -> HashUtils.md5(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("input cannot be null");
        }

        @Test
        @DisplayName("should handle unicode characters")
        void should_handle_unicode_characters() {
            // Given
            String input = "Unicode: 中文 日本語";

            // When
            String hash = HashUtils.md5(input);

            // Then
            assertThat(hash).isNotEmpty();
            assertThat(hash).hasSize(32);
        }
    }

    @Nested
    @DisplayName("sha256() method tests")
    class Sha256Tests {

        @Test
        @DisplayName("should generate SHA-256 hash successfully")
        void should_generate_sha256_hash_successfully() {
            // Given
            String input = "test input";

            // When
            String hash = HashUtils.sha256(input);

            // Then
            assertThat(hash).isNotEmpty();
            assertThat(hash).hasSize(64); // SHA-256 produces 256-bit = 64 hex chars
            assertThat(hash).matches("[a-f0-9]{64}");
        }

        @Test
        @DisplayName("should generate same hash for same input")
        void should_generate_same_hash_for_same_input() {
            // Given
            String input = "consistent input";

            // When
            String hash1 = HashUtils.sha256(input);
            String hash2 = HashUtils.sha256(input);

            // Then
            assertThat(hash1).isEqualTo(hash2);
        }

        @Test
        @DisplayName("should generate different hash for different input")
        void should_generate_different_hash_for_different_input() {
            // Given
            String input1 = "input1";
            String input2 = "input2";

            // When
            String hash1 = HashUtils.sha256(input1);
            String hash2 = HashUtils.sha256(input2);

            // Then
            assertThat(hash1).isNotEqualTo(hash2);
        }

        @Test
        @DisplayName("should handle empty string")
        void should_handle_empty_string() {
            // Given
            String input = "";

            // When
            String hash = HashUtils.sha256(input);

            // Then
            assertThat(hash).isNotEmpty();
            assertThat(hash).hasSize(64);
            // Known SHA-256 hash of empty string
            assertThat(hash).isEqualTo("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855");
        }

        @Test
        @DisplayName("should throw exception when input is null")
        void should_throw_exception_when_input_is_null() {
            // When & Then
            assertThatThrownBy(() -> HashUtils.sha256(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("input cannot be null");
        }

        @Test
        @DisplayName("should verify known SHA-256 hash")
        void should_verify_known_sha256_hash() {
            // Given
            String input = "hello world";

            // When
            String hash = HashUtils.sha256(input);

            // Then
            // Known SHA-256 hash of "hello world"
            assertThat(hash).isEqualTo("b94d27b9934d3e08a52e52d7da7dabfac484efe37a5380ee9088f7ace2efcde9");
        }
    }

    @Nested
    @DisplayName("sha512() method tests")
    class Sha512Tests {

        @Test
        @DisplayName("should generate SHA-512 hash successfully")
        void should_generate_sha512_hash_successfully() {
            // Given
            String input = "test input";

            // When
            String hash = HashUtils.sha512(input);

            // Then
            assertThat(hash).isNotEmpty();
            assertThat(hash).hasSize(128); // SHA-512 produces 512-bit = 128 hex chars
            assertThat(hash).matches("[a-f0-9]{128}");
        }

        @Test
        @DisplayName("should generate same hash for same input")
        void should_generate_same_hash_for_same_input() {
            // Given
            String input = "consistent input";

            // When
            String hash1 = HashUtils.sha512(input);
            String hash2 = HashUtils.sha512(input);

            // Then
            assertThat(hash1).isEqualTo(hash2);
        }

        @Test
        @DisplayName("should generate different hash for different input")
        void should_generate_different_hash_for_different_input() {
            // Given
            String input1 = "input1";
            String input2 = "input2";

            // When
            String hash1 = HashUtils.sha512(input1);
            String hash2 = HashUtils.sha512(input2);

            // Then
            assertThat(hash1).isNotEqualTo(hash2);
        }

        @Test
        @DisplayName("should handle empty string")
        void should_handle_empty_string() {
            // Given
            String input = "";

            // When
            String hash = HashUtils.sha512(input);

            // Then
            assertThat(hash).isNotEmpty();
            assertThat(hash).hasSize(128);
            // Known SHA-512 hash of empty string
            assertThat(hash)
                    .isEqualTo(
                            "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e");
        }

        @Test
        @DisplayName("should throw exception when input is null")
        void should_throw_exception_when_input_is_null() {
            // When & Then
            assertThatThrownBy(() -> HashUtils.sha512(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("input cannot be null");
        }

        @Test
        @DisplayName("should handle long text")
        void should_handle_long_text() {
            // Given
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 10000; i++) {
                sb.append("Long text. ");
            }
            String input = sb.toString();

            // When
            String hash = HashUtils.sha512(input);

            // Then
            assertThat(hash).isNotEmpty();
            assertThat(hash).hasSize(128);
        }
    }

    @Nested
    @DisplayName("cross-algorithm tests")
    class CrossAlgorithmTests {

        @Test
        @DisplayName("should produce different hashes for different algorithms")
        void should_produce_different_hashes_for_different_algorithms() {
            // Given
            String input = "same input";

            // When
            String md5Hash = HashUtils.md5(input);
            String sha256Hash = HashUtils.sha256(input);
            String sha512Hash = HashUtils.sha512(input);

            // Then
            assertThat(md5Hash).isNotEqualTo(sha256Hash);
            assertThat(sha256Hash).isNotEqualTo(sha512Hash);
            assertThat(md5Hash).isNotEqualTo(sha512Hash);
        }

        @Test
        @DisplayName("should produce consistent results across multiple calls")
        void should_produce_consistent_results_across_multiple_calls() {
            // Given
            String input = "test data";

            // When
            String md5_1 = HashUtils.md5(input);
            String md5_2 = HashUtils.md5(input);
            String sha256_1 = HashUtils.sha256(input);
            String sha256_2 = HashUtils.sha256(input);
            String sha512_1 = HashUtils.sha512(input);
            String sha512_2 = HashUtils.sha512(input);

            // Then
            assertThat(md5_1).isEqualTo(md5_2);
            assertThat(sha256_1).isEqualTo(sha256_2);
            assertThat(sha512_1).isEqualTo(sha512_2);
        }
    }
}
