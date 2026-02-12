package com.tariffe.common.security.key;

/**
 * Key Validator
 *
 * <p>Validates API key and secret key format
 *
 * @author Tariffe Platform
 * @since 1.0.0
 */
public class KeyValidator {

    private static final int API_KEY_LENGTH = 32;
    private static final int SECRET_KEY_LENGTH = 64;
    private static final String ALPHANUMERIC_PATTERN = "[A-Za-z0-9]+";

    /**
     * Validate API key format
     *
     * @param apiKey API key to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidApiKey(String apiKey) {
        if (apiKey == null || apiKey.isEmpty()) {
            return false;
        }

        if (apiKey.length() != API_KEY_LENGTH) {
            return false;
        }

        return apiKey.matches(ALPHANUMERIC_PATTERN);
    }

    /**
     * Validate secret key format
     *
     * @param secretKey Secret key to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidSecretKey(String secretKey) {
        if (secretKey == null || secretKey.isEmpty()) {
            return false;
        }

        if (secretKey.length() != SECRET_KEY_LENGTH) {
            return false;
        }

        return secretKey.matches(ALPHANUMERIC_PATTERN);
    }

    /**
     * Validate API key and secret key pair
     *
     * @param apiKey    API key to validate
     * @param secretKey Secret key to validate
     * @return true if both are valid, false otherwise
     */
    public boolean isValidKeyPair(String apiKey, String secretKey) {
        return isValidApiKey(apiKey) && isValidSecretKey(secretKey);
    }
}
