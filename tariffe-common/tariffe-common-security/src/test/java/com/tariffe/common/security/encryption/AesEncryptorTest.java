package com.tariffe.common.security.encryption;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for AesEncryptor
 *
 * <p>Test naming convention: should_[expected result]_when_[condition]
 */
@DisplayName("AesEncryptor Tests")
class AesEncryptorTest {

    private final AesEncryptor aesEncryptor = new AesEncryptor();

    @Nested
    @DisplayName("generateKey() method tests")
    class GenerateKeyTests {

        @Test
        @DisplayName("should generate 128-bit key (32 hex characters)")
        void should_generate_128_bit_key() {
            // When
            String key = aesEncryptor.generateKey();

            // Then
            assertThat(key).isNotEmpty();
            assertThat(key).hasSize(32); // 128 bits = 16 bytes = 32 hex chars
            assertThat(key).matches("[a-fA-F0-9]{32}");
        }

        @Test
        @DisplayName("should generate different keys on each call")
        void should_generate_different_keys_on_each_call() {
            // When
            String key1 = aesEncryptor.generateKey();
            String key2 = aesEncryptor.generateKey();

            // Then
            assertThat(key1).isNotEqualTo(key2);
        }
    }

    @Nested
    @DisplayName("generateIv() method tests")
    class GenerateIvTests {

        @Test
        @DisplayName("should generate 128-bit IV (32 hex characters)")
        void should_generate_128_bit_iv() {
            // When
            String iv = aesEncryptor.generateIv();

            // Then
            assertThat(iv).isNotEmpty();
            assertThat(iv).hasSize(32); // 128 bits = 16 bytes = 32 hex chars
            assertThat(iv).matches("[a-fA-F0-9]{32}");
        }

        @Test
        @DisplayName("should generate different IVs on each call")
        void should_generate_different_ivs_on_each_call() {
            // When
            String iv1 = aesEncryptor.generateIv();
            String iv2 = aesEncryptor.generateIv();

            // Then
            assertThat(iv1).isNotEqualTo(iv2);
        }
    }

    @Nested
    @DisplayName("encrypt() and decrypt() method tests")
    class EncryptDecryptTests {

        @Test
        @DisplayName("should encrypt and decrypt successfully")
        void should_encrypt_and_decrypt_successfully() {
            // Given
            String plainText = "sensitive data to encrypt";
            String key = aesEncryptor.generateKey();
            String iv = aesEncryptor.generateIv();

            // When
            String encrypted = aesEncryptor.encrypt(plainText, key, iv);
            String decrypted = aesEncryptor.decrypt(encrypted, key, iv);

            // Then
            assertThat(encrypted).isNotEmpty();
            assertThat(encrypted).isNotEqualTo(plainText);
            assertThat(decrypted).isEqualTo(plainText);
        }

        @Test
        @DisplayName("should produce different ciphertext for same plaintext with different IV")
        void should_produce_different_ciphertext_for_same_plaintext_with_different_iv() {
            // Given
            String plainText = "same plaintext";
            String key = aesEncryptor.generateKey();
            String iv1 = aesEncryptor.generateIv();
            String iv2 = aesEncryptor.generateIv();

            // When
            String encrypted1 = aesEncryptor.encrypt(plainText, key, iv1);
            String encrypted2 = aesEncryptor.encrypt(plainText, key, iv2);

            // Then
            assertThat(encrypted1).isNotEqualTo(encrypted2);
        }

        @Test
        @DisplayName("should produce different ciphertext for same plaintext with different key")
        void should_produce_different_ciphertext_for_same_plaintext_with_different_key() {
            // Given
            String plainText = "same plaintext";
            String key1 = aesEncryptor.generateKey();
            String key2 = aesEncryptor.generateKey();
            String iv = aesEncryptor.generateIv();

            // When
            String encrypted1 = aesEncryptor.encrypt(plainText, key1, iv);
            String encrypted2 = aesEncryptor.encrypt(plainText, key2, iv);

            // Then
            assertThat(encrypted1).isNotEqualTo(encrypted2);
        }

        @Test
        @DisplayName("should handle empty string")
        void should_handle_empty_string() {
            // Given
            String plainText = "";
            String key = aesEncryptor.generateKey();
            String iv = aesEncryptor.generateIv();

            // When
            String encrypted = aesEncryptor.encrypt(plainText, key, iv);
            String decrypted = aesEncryptor.decrypt(encrypted, key, iv);

            // Then
            assertThat(decrypted).isEmpty();
        }

        @Test
        @DisplayName("should handle special characters")
        void should_handle_special_characters() {
            // Given
            String plainText = "Special chars: !@#$%^&*()_+-=[]{}|;':\",./<>?\n\t";
            String key = aesEncryptor.generateKey();
            String iv = aesEncryptor.generateIv();

            // When
            String encrypted = aesEncryptor.encrypt(plainText, key, iv);
            String decrypted = aesEncryptor.decrypt(encrypted, key, iv);

            // Then
            assertThat(decrypted).isEqualTo(plainText);
        }

        @Test
        @DisplayName("should handle unicode characters")
        void should_handle_unicode_characters() {
            // Given
            String plainText = "Unicode: 中文 日本語 한국어 العربية עברית";
            String key = aesEncryptor.generateKey();
            String iv = aesEncryptor.generateIv();

            // When
            String encrypted = aesEncryptor.encrypt(plainText, key, iv);
            String decrypted = aesEncryptor.decrypt(encrypted, key, iv);

            // Then
            assertThat(decrypted).isEqualTo(plainText);
        }

        @Test
        @DisplayName("should handle long text")
        void should_handle_long_text() {
            // Given
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 10000; i++) {
                sb.append("This is a long text for testing. ");
            }
            String plainText = sb.toString();
            String key = aesEncryptor.generateKey();
            String iv = aesEncryptor.generateIv();

            // When
            String encrypted = aesEncryptor.encrypt(plainText, key, iv);
            String decrypted = aesEncryptor.decrypt(encrypted, key, iv);

            // Then
            assertThat(decrypted).isEqualTo(plainText);
        }

        @Test
        @DisplayName("should throw exception when plainText is null")
        void should_throw_exception_when_plain_text_is_null() {
            // Given
            String key = aesEncryptor.generateKey();
            String iv = aesEncryptor.generateIv();

            // When & Then
            assertThatThrownBy(() -> aesEncryptor.encrypt(null, key, iv))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("plainText cannot be null");
        }

        @Test
        @DisplayName("should throw exception when key is null for encrypt")
        void should_throw_exception_when_key_is_null_for_encrypt() {
            // Given
            String plainText = "test";
            String iv = aesEncryptor.generateIv();

            // When & Then
            assertThatThrownBy(() -> aesEncryptor.encrypt(plainText, null, iv))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("key cannot be null or empty");
        }

        @Test
        @DisplayName("should throw exception when key is invalid format")
        void should_throw_exception_when_key_is_invalid_format() {
            // Given
            String plainText = "test";
            String invalidKey = "not-a-valid-key"; // Wrong length
            String iv = aesEncryptor.generateIv();

            // When & Then
            assertThatThrownBy(() -> aesEncryptor.encrypt(plainText, invalidKey, iv))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("should throw exception when iv is null for encrypt")
        void should_throw_exception_when_iv_is_null_for_encrypt() {
            // Given
            String plainText = "test";
            String key = aesEncryptor.generateKey();

            // When & Then
            assertThatThrownBy(() -> aesEncryptor.encrypt(plainText, key, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("iv cannot be null or empty");
        }

        @Test
        @DisplayName("should throw exception when cipherText is null for decrypt")
        void should_throw_exception_when_cipher_text_is_null_for_decrypt() {
            // Given
            String key = aesEncryptor.generateKey();
            String iv = aesEncryptor.generateIv();

            // When & Then
            assertThatThrownBy(() -> aesEncryptor.decrypt(null, key, iv))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("cipherText cannot be null or empty");
        }

        @Test
        @DisplayName("should throw exception when decrypting with wrong key")
        void should_throw_exception_when_decrypting_with_wrong_key() {
            // Given
            String plainText = "secret message";
            String key1 = aesEncryptor.generateKey();
            String key2 = aesEncryptor.generateKey(); // Different key
            String iv = aesEncryptor.generateIv();

            String encrypted = aesEncryptor.encrypt(plainText, key1, iv);

            // When & Then
            assertThatThrownBy(() -> aesEncryptor.decrypt(encrypted, key2, iv)).isInstanceOf(Exception.class);
        }

        @Test
        @DisplayName("should throw exception when decrypting with wrong IV")
        void should_throw_exception_when_decrypting_with_wrong_iv() {
            // Given
            String plainText = "secret message";
            String key = aesEncryptor.generateKey();
            String iv1 = aesEncryptor.generateIv();
            String iv2 = aesEncryptor.generateIv(); // Different IV

            String encrypted = aesEncryptor.encrypt(plainText, key, iv1);

            // When & Then
            assertThatThrownBy(() -> aesEncryptor.decrypt(encrypted, key, iv2)).isInstanceOf(Exception.class);
        }

        @Test
        @DisplayName("should throw exception when cipherText is corrupted")
        void should_throw_exception_when_cipher_text_is_corrupted() {
            // Given
            String plainText = "secret message";
            String key = aesEncryptor.generateKey();
            String iv = aesEncryptor.generateIv();

            String encrypted = aesEncryptor.encrypt(plainText, key, iv);
            String corrupted = encrypted.substring(0, encrypted.length() - 4) + "xxxx";

            // When & Then
            assertThatThrownBy(() -> aesEncryptor.decrypt(corrupted, key, iv)).isInstanceOf(Exception.class);
        }

        @Test
        @DisplayName("should produce base64 encoded output")
        void should_produce_base64_encoded_output() {
            // Given
            String plainText = "test data";
            String key = aesEncryptor.generateKey();
            String iv = aesEncryptor.generateIv();

            // When
            String encrypted = aesEncryptor.encrypt(plainText, key, iv);

            // Then
            assertThat(encrypted).matches("[A-Za-z0-9+/=]+");
        }
    }
}
