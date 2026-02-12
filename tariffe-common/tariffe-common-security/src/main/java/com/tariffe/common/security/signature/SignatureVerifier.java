package com.tariffe.common.security.signature;

import static com.tariffe.common.security.signature.SignatureConstants.*;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Signature Verifier
 *
 * <p>Verifies HMAC-SHA256 signatures for API request validation
 *
 * @author Tariffe Platform
 * @since 1.0.0
 */
public class SignatureVerifier {

    private static final Logger log = LoggerFactory.getLogger(SignatureVerifier.class);

    private final SignatureGenerator signatureGenerator;

    public SignatureVerifier() {
        this.signatureGenerator = new SignatureGenerator();
    }

    public SignatureVerifier(SignatureGenerator signatureGenerator) {
        this.signatureGenerator = signatureGenerator;
    }

    /**
     * Verify signature
     *
     * @param params    Request parameters map
     * @param secretKey Secret key
     * @param signature Signature to verify
     * @return true if signature is valid, false otherwise
     * @throws IllegalArgumentException if params, secretKey, or signature is null/empty
     */
    public boolean verify(Map<String, String> params, String secretKey, String signature) {
        validateInput(params, secretKey, signature);

        try {
            String expectedSignature = signatureGenerator.generate(params, secretKey);
            return constantTimeEquals(expectedSignature, signature);
        } catch (Exception e) {
            log.warn("Signature verification failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Verify signature with timestamp
     *
     * @param params      Request parameters map
     * @param secretKey   Secret key
     * @param signature   Signature to verify
     * @param timestamp   Timestamp in milliseconds
     * @param toleranceMs Timestamp tolerance in milliseconds
     * @return true if signature is valid and timestamp is within tolerance, false otherwise
     */
    public boolean verifyWithTimestamp(
            Map<String, String> params, String secretKey, String signature, long timestamp, long toleranceMs) {
        validateInput(params, secretKey, signature);

        // Check timestamp validity
        if (!isTimestampValid(timestamp, toleranceMs)) {
            log.warn("Timestamp {} is outside tolerance of {}ms", timestamp, toleranceMs);
            return false;
        }

        try {
            String expectedSignature = signatureGenerator.generateWithTimestamp(params, secretKey, timestamp);
            return constantTimeEquals(expectedSignature, signature);
        } catch (Exception e) {
            log.warn("Signature verification with timestamp failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Verify signature with timestamp (extracts timestamp from params)
     *
     * @param params      Request parameters map (must contain "timestamp" field)
     * @param secretKey   Secret key
     * @param signature   Signature to verify
     * @param toleranceMs Timestamp tolerance in milliseconds
     * @return true if signature is valid and timestamp is within tolerance, false otherwise
     */
    public boolean verifyWithTimestamp(
            Map<String, String> params, String secretKey, String signature, long toleranceMs) {
        validateInput(params, secretKey, signature);

        String timestampStr = params.get(TIMESTAMP_FIELD);
        if (timestampStr == null) {
            log.warn("Timestamp field not found in params");
            return false;
        }

        try {
            long timestamp = Long.parseLong(timestampStr);
            return verifyWithTimestamp(params, secretKey, signature, timestamp, toleranceMs);
        } catch (NumberFormatException e) {
            log.warn("Invalid timestamp format: {}", timestampStr);
            return false;
        }
    }

    /**
     * Check if timestamp is within tolerance
     *
     * @param timestamp   Timestamp to check
     * @param toleranceMs Tolerance in milliseconds
     * @return true if timestamp is within tolerance, false otherwise
     */
    private boolean isTimestampValid(long timestamp, long toleranceMs) {
        long currentTime = System.currentTimeMillis();
        long difference = Math.abs(currentTime - timestamp);
        return difference <= toleranceMs;
    }

    /**
     * Constant time string comparison to prevent timing attacks
     *
     * @param expected Expected string
     * @param actual   Actual string
     * @return true if strings are equal, false otherwise
     */
    private boolean constantTimeEquals(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }

        if (expected.length() != actual.length()) {
            return false;
        }

        int result = 0;
        for (int i = 0; i < expected.length(); i++) {
            result |= expected.charAt(i) ^ actual.charAt(i);
        }
        return result == 0;
    }

    /**
     * Validate input parameters
     *
     * @param params    Parameters map
     * @param secretKey Secret key
     * @param signature Signature
     */
    private void validateInput(Map<String, String> params, String secretKey, String signature) {
        if (params == null) {
            throw new IllegalArgumentException("params cannot be null");
        }
        if (secretKey == null || secretKey.isEmpty()) {
            throw new IllegalArgumentException("secretKey cannot be null or empty");
        }
        if (signature == null || signature.isEmpty()) {
            throw new IllegalArgumentException("signature cannot be null or empty");
        }
    }
}
