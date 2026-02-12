package com.tariffe.common.core.utils;

import java.util.regex.Pattern;

import com.tariffe.common.core.constants.SystemConstants;

/**
 * Phone number utility class.
 */
public final class PhoneUtils {

    private static final Pattern CHINA_MOBILE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern CHINA_MOBILE_PREFIX_PATTERN =
            Pattern.compile("^1(3[4-9]|4[7]|5[0-27-9]|7[8]|8[2-478]|9[78])\\d{8}$");
    private static final Pattern CHINA_UNICOM_PREFIX_PATTERN =
            Pattern.compile("^1(3[0-2]|4[5]|5[56]|7[56]|8[56]|9[6])\\d{8}$");
    private static final Pattern CHINA_TELECOM_PREFIX_PATTERN =
            Pattern.compile("^1(3[3]|4[9]|5[3]|7[37]|8[019]|9[0139])\\d{8}$");

    private PhoneUtils() {
        // Prevent instantiation
    }

    /**
     * Validate Chinese mobile phone number.
     */
    public static boolean isValid(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() != SystemConstants.CHINA_PHONE_LENGTH) {
            return false;
        }
        return CHINA_MOBILE_PATTERN.matcher(phoneNumber).matches();
    }

    /**
     * Mask phone number for privacy.
     * Example: 13800138000 -> 138****8000
     */
    public static String mask(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() != 11) {
            return phoneNumber;
        }
        return phoneNumber.substring(0, 3) + "****" + phoneNumber.substring(7);
    }

    /**
     * Get operator by phone number.
     * @return "MOBILE", "UNICOM", "TELECOM", or "UNKNOWN"
     */
    public static String getOperator(String phoneNumber) {
        if (!isValid(phoneNumber)) {
            return "UNKNOWN";
        }

        if (CHINA_MOBILE_PREFIX_PATTERN.matcher(phoneNumber).matches()) {
            return "MOBILE";
        }
        if (CHINA_UNICOM_PREFIX_PATTERN.matcher(phoneNumber).matches()) {
            return "UNICOM";
        }
        if (CHINA_TELECOM_PREFIX_PATTERN.matcher(phoneNumber).matches()) {
            return "TELECOM";
        }

        return "UNKNOWN";
    }

    /**
     * Check if phone number belongs to China Mobile.
     */
    public static boolean isChinaMobile(String phoneNumber) {
        return isValid(phoneNumber)
                && CHINA_MOBILE_PREFIX_PATTERN.matcher(phoneNumber).matches();
    }

    /**
     * Check if phone number belongs to China Unicom.
     */
    public static boolean isChinaUnicom(String phoneNumber) {
        return isValid(phoneNumber)
                && CHINA_UNICOM_PREFIX_PATTERN.matcher(phoneNumber).matches();
    }

    /**
     * Check if phone number belongs to China Telecom.
     */
    public static boolean isChinaTelecom(String phoneNumber) {
        return isValid(phoneNumber)
                && CHINA_TELECOM_PREFIX_PATTERN.matcher(phoneNumber).matches();
    }
}
