package com.tariffe.common.security.signature;

import static com.tariffe.common.security.signature.SignatureConstants.*;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * HMAC-SHA256 Signature Generator
 *
 * <p>Generates signatures for API request verification
 *
 * @author Tariffe Platform
 * @since 1.0.0
 */
public class SignatureGenerator {

    /**
     * Generate HMAC-SHA256 signature
     *
     * @param params    Request parameters map
     * @param secretKey Secret key for signing
     * @return Signature string (hex encoded)
     * @throws IllegalArgumentException if params or secretKey is null/empty
     */
    public String generate(Map<String, String> params, String secretKey) {
        validateParams(params);
        validateSecretKey(secretKey);

        String contentToSign = buildSignContent(params);
        return hmacSha256(contentToSign, secretKey);
    }

    /**
     * Generate signature with timestamp
     *
     * @param params    Request parameters map
     * @param secretKey Secret key for signing
     * @param timestamp Timestamp in milliseconds
     * @return Signature string (hex encoded)
     * @throws IllegalArgumentException if params or secretKey is null/empty
     */
    public String generateWithTimestamp(Map<String, String> params, String secretKey, long timestamp) {
        validateParams(params);
        validateSecretKey(secretKey);

        Map<String, String> paramsWithTimestamp = new TreeMap<>(params);
        paramsWithTimestamp.put(TIMESTAMP_FIELD, String.valueOf(timestamp));

        String contentToSign = buildSignContent(paramsWithTimestamp);
        return hmacSha256(contentToSign, secretKey);
    }

    /**
     * Build sign content from parameters
     *
     * <p>Sort parameters by key alphabetically and concatenate as key1=value1&key2=value2
     *
     * @param params Parameters map
     * @return Content string to be signed
     */
    private String buildSignContent(Map<String, String> params) {
        TreeMap<String, String> sortedParams = new TreeMap<>(params);

        return sortedParams.entrySet().stream()
                .filter(entry -> !SIGN_FIELD.equals(entry.getKey()))
                .filter(entry -> entry.getValue() != null)
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining("&"));
    }

    /**
     * Calculate HMAC-SHA256
     *
     * @param content   Content to sign
     * @param secretKey Secret key
     * @return Hex encoded signature
     */
    private String hmacSha256(String content, String secretKey) {
        try {
            Mac mac = Mac.getInstance(SIGNATURE_ALGORITHM);
            SecretKeySpec secretKeySpec =
                    new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), SIGNATURE_ALGORITHM);
            mac.init(secretKeySpec);
            byte[] hashBytes = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new SecurityException("Failed to generate signature", e);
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
     * Validate params
     *
     * @param params Parameters map
     */
    private void validateParams(Map<String, String> params) {
        if (params == null) {
            throw new IllegalArgumentException("params cannot be null");
        }
    }

    /**
     * Validate secret key
     *
     * @param secretKey Secret key
     */
    private void validateSecretKey(String secretKey) {
        if (secretKey == null || secretKey.isEmpty()) {
            throw new IllegalArgumentException("secretKey cannot be null or empty");
        }
    }
}
