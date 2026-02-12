package com.tariffe.common.security.signature;

/**
 * Signature Constants
 *
 * @author Tariffe Platform
 * @since 1.0.0
 */
public final class SignatureConstants {

    private SignatureConstants() {
        // Utility class
    }

    public static final String SIGNATURE_ALGORITHM = "HmacSHA256";
    public static final String CHARSET = "UTF-8";
    public static final String TIMESTAMP_FIELD = "timestamp";
    public static final String SIGN_FIELD = "sign";

    /** Default timestamp tolerance: 5 minutes in milliseconds */
    public static final long DEFAULT_TIMESTAMP_TOLERANCE = 5 * 60 * 1000L;
}
