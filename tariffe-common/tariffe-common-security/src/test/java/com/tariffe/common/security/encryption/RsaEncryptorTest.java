package com.tariffe.common.security.encryption;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.security.KeyPair;
import java.security.interfaces.RSAPublicKey;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for RsaEncryptor
 *
 * <p>Test naming convention: should_[expected result]_when_[condition]
 */
@DisplayName("RsaEncryptor Tests")
class RsaEncryptorTest {

    private final RsaEncryptor rsaEncryptor = new RsaEncryptor();

    @Nested
    @DisplayName("generateKeyPair() method tests")
    class GenerateKeyPairTests {

        @Test
        @DisplayName("should generate key pair successfully")
        void should_generate_key_pair_successfully() {
            // When
            KeyPair keyPair = rsaEncryptor.generateKeyPair();

            // Then
            assertThat(keyPair).isNotNull();
            assertThat(keyPair.getPublic()).isNotNull();
            assertThat(keyPair.getPrivate()).isNotNull();
        }

        @Test
        @DisplayName("should generate different key pairs on each call")
        void should_generate_different_key_pairs_on_each_call() {
            // When
            KeyPair keyPair1 = rsaEncryptor.generateKeyPair();
            KeyPair keyPair2 = rsaEncryptor.generateKeyPair();

            // Then
            assertThat(keyPair1.getPublic().getEncoded())
                    .isNotEqualTo(keyPair2.getPublic().getEncoded());
            assertThat(keyPair1.getPrivate().getEncoded())
                    .isNotEqualTo(keyPair2.getPrivate().getEncoded());
        }

        @Test
        @DisplayName("should generate 2048-bit RSA key")
        void should_generate_2048_bit_rsa_key() {
            // When
            KeyPair keyPair = rsaEncryptor.generateKeyPair();

            // Then
            RSAPublicKey rsaPublicKey = (RSAPublicKey) keyPair.getPublic();
            assertThat(rsaPublicKey.getModulus().bitLength()).isEqualTo(2048);
        }
    }

    @Nested
    @DisplayName("encryptWithPublicKey() and decryptWithPrivateKey() method tests")
    class EncryptDecryptTests {

        @Test
        @DisplayName("should encrypt with public key and decrypt with private key")
        void should_encrypt_with_public_key_and_decrypt_with_private_key() {
            // Given
            String plainText = "Confidential message";
            KeyPair keyPair = rsaEncryptor.generateKeyPair();
            String publicKey = rsaEncryptor.getPublicKeyAsString(keyPair);
            String privateKey = rsaEncryptor.getPrivateKeyAsString(keyPair);

            // When
            String encrypted = rsaEncryptor.encryptWithPublicKey(plainText, publicKey);
            String decrypted = rsaEncryptor.decryptWithPrivateKey(encrypted, privateKey);

            // Then
            assertThat(encrypted).isNotEmpty();
            assertThat(encrypted).isNotEqualTo(plainText);
            assertThat(decrypted).isEqualTo(plainText);
        }

        @Test
        @DisplayName("should handle empty string")
        void should_handle_empty_string() {
            // Given
            String plainText = "";
            KeyPair keyPair = rsaEncryptor.generateKeyPair();
            String publicKey = rsaEncryptor.getPublicKeyAsString(keyPair);
            String privateKey = rsaEncryptor.getPrivateKeyAsString(keyPair);

            // When
            String encrypted = rsaEncryptor.encryptWithPublicKey(plainText, publicKey);
            String decrypted = rsaEncryptor.decryptWithPrivateKey(encrypted, privateKey);

            // Then
            assertThat(decrypted).isEmpty();
        }

        @Test
        @DisplayName("should handle unicode characters")
        void should_handle_unicode_characters() {
            // Given
            String plainText = "Unicode message: 中文 日本語 한국어";
            KeyPair keyPair = rsaEncryptor.generateKeyPair();
            String publicKey = rsaEncryptor.getPublicKeyAsString(keyPair);
            String privateKey = rsaEncryptor.getPrivateKeyAsString(keyPair);

            // When
            String encrypted = rsaEncryptor.encryptWithPublicKey(plainText, publicKey);
            String decrypted = rsaEncryptor.decryptWithPrivateKey(encrypted, privateKey);

            // Then
            assertThat(decrypted).isEqualTo(plainText);
        }

        @Test
        @DisplayName("should throw exception when plainText is null for encrypt")
        void should_throw_exception_when_plain_text_is_null_for_encrypt() {
            // Given
            KeyPair keyPair = rsaEncryptor.generateKeyPair();
            String publicKey = rsaEncryptor.getPublicKeyAsString(keyPair);

            // When & Then
            assertThatThrownBy(() -> rsaEncryptor.encryptWithPublicKey(null, publicKey))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("plainText cannot be null");
        }

        @Test
        @DisplayName("should throw exception when publicKey is null")
        void should_throw_exception_when_public_key_is_null() {
            // Given
            String plainText = "test message";

            // When & Then
            assertThatThrownBy(() -> rsaEncryptor.encryptWithPublicKey(plainText, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("publicKey cannot be null or empty");
        }

        @Test
        @DisplayName("should throw exception when privateKey is null for decrypt")
        void should_throw_exception_when_private_key_is_null_for_decrypt() {
            // Given
            String cipherText = "some-cipher-text";

            // When & Then
            assertThatThrownBy(() -> rsaEncryptor.decryptWithPrivateKey(cipherText, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("privateKey cannot be null or empty");
        }

        @Test
        @DisplayName("should throw exception when decrypting with wrong private key")
        void should_throw_exception_when_decrypting_with_wrong_private_key() {
            // Given
            String plainText = "secret message";
            KeyPair keyPair1 = rsaEncryptor.generateKeyPair();
            KeyPair keyPair2 = rsaEncryptor.generateKeyPair();

            String publicKey1 = rsaEncryptor.getPublicKeyAsString(keyPair1);
            String privateKey2 = rsaEncryptor.getPrivateKeyAsString(keyPair2);

            String encrypted = rsaEncryptor.encryptWithPublicKey(plainText, publicKey1);

            // When & Then
            assertThatThrownBy(() -> rsaEncryptor.decryptWithPrivateKey(encrypted, privateKey2))
                    .isInstanceOf(Exception.class);
        }

        @Test
        @DisplayName("should throw exception when plainText is too long for RSA")
        void should_throw_exception_when_plain_text_is_too_long_for_rsa() {
            // Given
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 300; i++) {
                sb.append("a");
            }
            String tooLongText = sb.toString();
            KeyPair keyPair = rsaEncryptor.generateKeyPair();
            String publicKey = rsaEncryptor.getPublicKeyAsString(keyPair);

            // When & Then
            assertThatThrownBy(() -> rsaEncryptor.encryptWithPublicKey(tooLongText, publicKey))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("too long");
        }

        @Test
        @DisplayName("should throw exception when cipherText is corrupted")
        void should_throw_exception_when_cipher_text_is_corrupted() {
            // Given
            String corruptedCipherText = "not-valid-base64!!!";
            KeyPair keyPair = rsaEncryptor.generateKeyPair();
            String privateKey = rsaEncryptor.getPrivateKeyAsString(keyPair);

            // When & Then
            assertThatThrownBy(() -> rsaEncryptor.decryptWithPrivateKey(corruptedCipherText, privateKey))
                    .isInstanceOf(Exception.class);
        }
    }

    @Nested
    @DisplayName("sign() and verify() method tests")
    class SignVerifyTests {

        @Test
        @DisplayName("should sign and verify successfully")
        void should_sign_and_verify_successfully() {
            // Given
            String data = "Data to be signed";
            KeyPair keyPair = rsaEncryptor.generateKeyPair();
            String privateKey = rsaEncryptor.getPrivateKeyAsString(keyPair);
            String publicKey = rsaEncryptor.getPublicKeyAsString(keyPair);

            // When
            String signature = rsaEncryptor.sign(data, privateKey);
            boolean verified = rsaEncryptor.verify(data, signature, publicKey);

            // Then
            assertThat(signature).isNotEmpty();
            assertThat(verified).isTrue();
        }

        @Test
        @DisplayName("should return false when data is modified after signing")
        void should_return_false_when_data_is_modified_after_signing() {
            // Given
            String originalData = "Original data";
            String modifiedData = "Modified data";
            KeyPair keyPair = rsaEncryptor.generateKeyPair();
            String privateKey = rsaEncryptor.getPrivateKeyAsString(keyPair);
            String publicKey = rsaEncryptor.getPublicKeyAsString(keyPair);

            String signature = rsaEncryptor.sign(originalData, privateKey);

            // When
            boolean verified = rsaEncryptor.verify(modifiedData, signature, publicKey);

            // Then
            assertThat(verified).isFalse();
        }

        @Test
        @DisplayName("should return false when signature is tampered")
        void should_return_false_when_signature_is_tampered() {
            // Given
            String data = "Data to verify";
            KeyPair keyPair = rsaEncryptor.generateKeyPair();
            String privateKey = rsaEncryptor.getPrivateKeyAsString(keyPair);
            String publicKey = rsaEncryptor.getPublicKeyAsString(keyPair);

            String signature = rsaEncryptor.sign(data, privateKey);
            String tamperedSignature = signature.substring(0, signature.length() - 4) + "xxxx";

            // When
            boolean verified = rsaEncryptor.verify(data, tamperedSignature, publicKey);

            // Then
            assertThat(verified).isFalse();
        }

        @Test
        @DisplayName("should return false when using wrong public key")
        void should_return_false_when_using_wrong_public_key() {
            // Given
            String data = "Data to verify";
            KeyPair keyPair1 = rsaEncryptor.generateKeyPair();
            KeyPair keyPair2 = rsaEncryptor.generateKeyPair();

            String privateKey1 = rsaEncryptor.getPrivateKeyAsString(keyPair1);
            String publicKey2 = rsaEncryptor.getPublicKeyAsString(keyPair2);

            String signature = rsaEncryptor.sign(data, privateKey1);

            // When
            boolean verified = rsaEncryptor.verify(data, signature, publicKey2);

            // Then
            assertThat(verified).isFalse();
        }

        @Test
        @DisplayName("should throw exception when data is null for sign")
        void should_throw_exception_when_data_is_null_for_sign() {
            // Given
            KeyPair keyPair = rsaEncryptor.generateKeyPair();
            String privateKey = rsaEncryptor.getPrivateKeyAsString(keyPair);

            // When & Then
            assertThatThrownBy(() -> rsaEncryptor.sign(null, privateKey))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("data cannot be null");
        }

        @Test
        @DisplayName("should throw exception when privateKey is null for sign")
        void should_throw_exception_when_private_key_is_null_for_sign() {
            // Given
            String data = "data to sign";

            // When & Then
            assertThatThrownBy(() -> rsaEncryptor.sign(data, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("privateKey cannot be null or empty");
        }

        @Test
        @DisplayName("should throw exception when data is null for verify")
        void should_throw_exception_when_data_is_null_for_verify() {
            // Given
            KeyPair keyPair = rsaEncryptor.generateKeyPair();
            String publicKey = rsaEncryptor.getPublicKeyAsString(keyPair);
            String signature = "some-signature";

            // When & Then
            assertThatThrownBy(() -> rsaEncryptor.verify(null, signature, publicKey))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("data cannot be null");
        }

        @Test
        @DisplayName("should throw exception when signature is null for verify")
        void should_throw_exception_when_signature_is_null_for_verify() {
            // Given
            String data = "data to verify";
            KeyPair keyPair = rsaEncryptor.generateKeyPair();
            String publicKey = rsaEncryptor.getPublicKeyAsString(keyPair);

            // When & Then
            assertThatThrownBy(() -> rsaEncryptor.verify(data, null, publicKey))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("signature cannot be null or empty");
        }

        @Test
        @DisplayName("should throw exception when publicKey is null for verify")
        void should_throw_exception_when_public_key_is_null_for_verify() {
            // Given
            String data = "data to verify";
            String signature = "some-signature";

            // When & Then
            assertThatThrownBy(() -> rsaEncryptor.verify(data, signature, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("publicKey cannot be null or empty");
        }

        @Test
        @DisplayName("should handle unicode data for signing")
        void should_handle_unicode_data_for_signing() {
            // Given
            String data = "Unicode data: 中文 日本語 العربية";
            KeyPair keyPair = rsaEncryptor.generateKeyPair();
            String privateKey = rsaEncryptor.getPrivateKeyAsString(keyPair);
            String publicKey = rsaEncryptor.getPublicKeyAsString(keyPair);

            // When
            String signature = rsaEncryptor.sign(data, privateKey);
            boolean verified = rsaEncryptor.verify(data, signature, publicKey);

            // Then
            assertThat(signature).isNotEmpty();
            assertThat(verified).isTrue();
        }
    }

    @Nested
    @DisplayName("key conversion tests")
    class KeyConversionTests {

        @Test
        @DisplayName("should convert public key to string and back")
        void should_convert_public_key_to_string_and_back() {
            // Given
            KeyPair keyPair = rsaEncryptor.generateKeyPair();

            // When
            String publicKeyStr = rsaEncryptor.getPublicKeyAsString(keyPair);
            KeyPair restoredKeyPair = rsaEncryptor.keyPairFromStrings(publicKeyStr, null);

            // Then
            assertThat(publicKeyStr).isNotEmpty();
            assertThat(restoredKeyPair.getPublic().getEncoded())
                    .isEqualTo(keyPair.getPublic().getEncoded());
        }

        @Test
        @DisplayName("should convert private key to string and back")
        void should_convert_private_key_to_string_and_back() {
            // Given
            KeyPair keyPair = rsaEncryptor.generateKeyPair();

            // When
            String privateKeyStr = rsaEncryptor.getPrivateKeyAsString(keyPair);
            KeyPair restoredKeyPair = rsaEncryptor.keyPairFromStrings(null, privateKeyStr);

            // Then
            assertThat(privateKeyStr).isNotEmpty();
            assertThat(restoredKeyPair.getPrivate().getEncoded())
                    .isEqualTo(keyPair.getPrivate().getEncoded());
        }
    }
}
