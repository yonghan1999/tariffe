package com.tariffe.common.security.encryption;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Hash Utilities
 *
 * <p>Provides MD5, SHA-256, and SHA-512 hashing functions
 *
 * @author Tariffe Platform
 * @since 1.0.0
 */
public final class HashUtils {

    private HashUtils() {
        // Utility class
    }

    /**
     * Calculate MD5 hash
     *
     * @param input Input string
     * @return MD5 hash (32 hex characters)
     * @throws IllegalArgumentException if input is null
     */
    public static String md5(String input) {
        return hash(input, "MD5");
    }

    /**
     * Calculate SHA-256 hash
     *
     * @param input Input string
     * @return SHA-256 hash (64 hex characters)
     * @throws IllegalArgumentException if input is null
     */
    public static String sha256(String input) {
        return hash(input, "SHA-256");
    }

    /**
     * Calculate SHA-512 hash
     *
     * @param input Input string
     * @return SHA-512 hash (128 hex characters)
     * @throws IllegalArgumentException if input is null
     */
    public static String sha512(String input) {
        return hash(input, "SHA-512");
    }

    /**
     * Calculate hash using specified algorithm
     *
     * @param input     Input string
     * @param algorithm Hash algorithm (MD5, SHA-256, SHA-512)
     * @return Hash string (hex encoded)
     * @throws IllegalArgumentException if input is null
     */
    private static String hash(String input, String algorithm) {
        if (input == null) {
            throw new IllegalArgumentException("input cannot be null");
        }

        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new SecurityException("Hash algorithm not available: " + algorithm, e);
        }
    }

    /**
     * Convert bytes to hex string
     *
     * @param bytes Byte array
     * @return Hex string (lowercase)
     */
    private static String bytesToHex(byte[] bytes) {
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
}
