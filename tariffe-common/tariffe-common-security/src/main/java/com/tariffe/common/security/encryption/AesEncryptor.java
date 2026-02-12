package com.tariffe.common.security.encryption;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * AES Encryptor (CBC Mode)
 *
 * <p>Provides AES-128 encryption and decryption with CBC mode
 *
 * @author Tariffe Platform
 * @since 1.0.0
 */
public class AesEncryptor {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final int KEY_SIZE_BITS = 128;
    private static final int KEY_SIZE_BYTES = KEY_SIZE_BITS / 8;
    private static final int IV_SIZE_BITS = 128;
    private static final int IV_SIZE_BYTES = IV_SIZE_BITS / 8;

    private final SecureRandom secureRandom;

    public AesEncryptor() {
        this.secureRandom = new SecureRandom();
    }

    /**
     * Generate random AES key (128 bits)
     *
     * @return Hex encoded key string (32 characters)
     */
    public String generateKey() {
        byte[] keyBytes = new byte[KEY_SIZE_BYTES];
        secureRandom.nextBytes(keyBytes);
        return bytesToHex(keyBytes);
    }

    /**
     * Generate random IV (128 bits)
     *
     * @return Hex encoded IV string (32 characters)
     */
    public String generateIv() {
        byte[] ivBytes = new byte[IV_SIZE_BYTES];
        secureRandom.nextBytes(ivBytes);
        return bytesToHex(ivBytes);
    }

    /**
     * Encrypt plaintext using AES-CBC
     *
     * @param plainText Text to encrypt
     * @param key       Hex encoded key (32 characters)
     * @param iv        Hex encoded IV (32 characters)
     * @return Base64 encoded ciphertext
     * @throws IllegalArgumentException if parameters are invalid
     */
    public String encrypt(String plainText, String key, String iv) {
        validatePlainText(plainText);
        validateKey(key);
        validateIv(iv);

        try {
            SecretKeySpec secretKey = new SecretKeySpec(hexToBytes(key), ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(hexToBytes(iv));

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);

            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new SecurityException("AES encryption failed", e);
        }
    }

    /**
     * Decrypt ciphertext using AES-CBC
     *
     * @param cipherText Base64 encoded ciphertext
     * @param key        Hex encoded key (32 characters)
     * @param iv         Hex encoded IV (32 characters)
     * @return Decrypted plaintext
     * @throws IllegalArgumentException if parameters are invalid
     */
    public String decrypt(String cipherText, String key, String iv) {
        validateCipherText(cipherText);
        validateKey(key);
        validateIv(iv);

        try {
            SecretKeySpec secretKey = new SecretKeySpec(hexToBytes(key), ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(hexToBytes(iv));

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);

            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(cipherText));
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new SecurityException("AES decryption failed", e);
        }
    }

    /**
     * Validate plainText parameter
     *
     * @param plainText Text to validate
     */
    private void validatePlainText(String plainText) {
        if (plainText == null) {
            throw new IllegalArgumentException("plainText cannot be null");
        }
    }

    /**
     * Validate cipherText parameter
     *
     * @param cipherText Ciphertext to validate
     */
    private void validateCipherText(String cipherText) {
        if (cipherText == null || cipherText.isEmpty()) {
            throw new IllegalArgumentException("cipherText cannot be null or empty");
        }
    }

    /**
     * Validate key parameter
     *
     * @param key Key to validate
     */
    private void validateKey(String key) {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("key cannot be null or empty");
        }
        if (key.length() != 32) {
            throw new IllegalArgumentException("key must be 32 hex characters (128 bits)");
        }
    }

    /**
     * Validate IV parameter
     *
     * @param iv IV to validate
     */
    private void validateIv(String iv) {
        if (iv == null || iv.isEmpty()) {
            throw new IllegalArgumentException("iv cannot be null or empty");
        }
        if (iv.length() != 32) {
            throw new IllegalArgumentException("iv must be 32 hex characters (128 bits)");
        }
    }

    /**
     * Convert bytes to hex string
     *
     * @param bytes Byte array
     * @return Hex string
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    /**
     * Convert hex string to bytes
     *
     * @param hex Hex string
     * @return Byte array
     */
    private byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4) + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }
}
