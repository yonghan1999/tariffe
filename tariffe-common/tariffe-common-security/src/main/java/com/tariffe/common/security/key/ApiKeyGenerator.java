package com.tariffe.common.security.key;

import java.security.SecureRandom;

/**
 * API Key Generator
 *
 * <p>Generates secure API keys and secret keys for API authentication
 *
 * @author Tariffe Platform
 * @since 1.0.0
 */
public class ApiKeyGenerator {

    private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int API_KEY_LENGTH = 32;
    private static final int SECRET_KEY_LENGTH = 64;

    private final SecureRandom secureRandom;

    public ApiKeyGenerator() {
        this.secureRandom = new SecureRandom();
    }

    /**
     * Generate API Key (32 characters)
     *
     * @return Generated API key
     */
    public String generateApiKey() {
        return generateRandomString(API_KEY_LENGTH);
    }

    /**
     * Generate Secret Key (64 characters)
     *
     * @return Generated secret key
     */
    public String generateSecretKey() {
        return generateRandomString(SECRET_KEY_LENGTH);
    }

    /**
     * Generate API key and secret key pair
     *
     * @return Array containing [apiKey, secretKey]
     */
    public String[] generateKeyPair() {
        return new String[] {generateApiKey(), generateSecretKey()};
    }

    /**
     * Generate random alphanumeric string
     *
     * @param length Length of the string
     * @return Random string
     */
    private String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = secureRandom.nextInt(ALPHANUMERIC.length());
            sb.append(ALPHANUMERIC.charAt(index));
        }
        return sb.toString();
    }
}
