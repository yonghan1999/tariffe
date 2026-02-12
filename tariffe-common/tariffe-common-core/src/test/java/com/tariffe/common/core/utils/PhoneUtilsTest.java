package com.tariffe.common.core.utils;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for PhoneUtils.
 */
class PhoneUtilsTest {

    @Test
    @DisplayName("Should return true for valid China mobile number")
    void should_return_true_for_valid_china_mobile_number() {
        assertThat(PhoneUtils.isValid("13800138000")).isTrue();
        assertThat(PhoneUtils.isValid("15912345678")).isTrue();
        assertThat(PhoneUtils.isValid("18800001111")).isTrue();
    }

    @Test
    @DisplayName("Should return false for invalid phone number")
    void should_return_false_for_invalid_phone_number() {
        assertThat(PhoneUtils.isValid(null)).isFalse();
        assertThat(PhoneUtils.isValid("")).isFalse();
        assertThat(PhoneUtils.isValid("12345")).isFalse();
        assertThat(PhoneUtils.isValid("12345678901")).isFalse(); // Starts with 2
        assertThat(PhoneUtils.isValid("02800138000")).isFalse(); // Starts with 0
        assertThat(PhoneUtils.isValid("1380013800")).isFalse(); // 10 digits
        assertThat(PhoneUtils.isValid("138001380000")).isFalse(); // 12 digits
    }

    @Test
    @DisplayName("Should mask phone number correctly")
    void should_mask_phone_number_correctly() {
        assertThat(PhoneUtils.mask("13800138000")).isEqualTo("138****8000");
        assertThat(PhoneUtils.mask("15912345678")).isEqualTo("159****5678");
    }

    @Test
    @DisplayName("Should return original string for invalid phone when masking")
    void should_return_original_string_for_invalid_phone_when_masking() {
        assertThat(PhoneUtils.mask(null)).isNull();
        assertThat(PhoneUtils.mask("123")).isEqualTo("123");
        assertThat(PhoneUtils.mask("123456789012345")).isEqualTo("123456789012345");
    }

    @Test
    @DisplayName("Should identify China Mobile operator")
    void should_identify_china_mobile_operator() {
        // China Mobile prefixes: 134-139, 147, 150-152, 157-159, 178, 182-184, 187-188, 197-198
        assertThat(PhoneUtils.getOperator("13400138000")).isEqualTo("MOBILE");
        assertThat(PhoneUtils.getOperator("13900139000")).isEqualTo("MOBILE");
        assertThat(PhoneUtils.getOperator("15000138000")).isEqualTo("MOBILE");
        assertThat(PhoneUtils.getOperator("18800138000")).isEqualTo("MOBILE");
    }

    @Test
    @DisplayName("Should identify China Unicom operator")
    void should_identify_china_unicom_operator() {
        // China Unicom prefixes: 130-132, 145, 155-156, 175-176, 185-186, 196
        assertThat(PhoneUtils.getOperator("13000130000")).isEqualTo("UNICOM");
        assertThat(PhoneUtils.getOperator("13100131000")).isEqualTo("UNICOM");
        assertThat(PhoneUtils.getOperator("18600186000")).isEqualTo("UNICOM");
    }

    @Test
    @DisplayName("Should identify China Telecom operator")
    void should_identify_china_telecom_operator() {
        // China Telecom prefixes: 133, 149, 153, 173, 177, 180-181, 189, 190-191, 193, 199
        assertThat(PhoneUtils.getOperator("13300133000")).isEqualTo("TELECOM");
        assertThat(PhoneUtils.getOperator("15300153000")).isEqualTo("TELECOM");
        assertThat(PhoneUtils.getOperator("18900189000")).isEqualTo("TELECOM");
    }

    @Test
    @DisplayName("Should return UNKNOWN for invalid phone number")
    void should_return_unknown_for_invalid_phone_number() {
        assertThat(PhoneUtils.getOperator("12345678901")).isEqualTo("UNKNOWN");
        assertThat(PhoneUtils.getOperator(null)).isEqualTo("UNKNOWN");
    }

    @Test
    @DisplayName("Should check isChinaMobile correctly")
    void should_check_is_china_mobile_correctly() {
        assertThat(PhoneUtils.isChinaMobile("13900139000")).isTrue();
        assertThat(PhoneUtils.isChinaMobile("13000130000")).isFalse();
    }

    @Test
    @DisplayName("Should check isChinaUnicom correctly")
    void should_check_is_china_unicom_correctly() {
        assertThat(PhoneUtils.isChinaUnicom("13000130000")).isTrue();
        assertThat(PhoneUtils.isChinaUnicom("13900139000")).isFalse();
    }

    @Test
    @DisplayName("Should check isChinaTelecom correctly")
    void should_check_is_china_telecom_correctly() {
        assertThat(PhoneUtils.isChinaTelecom("13300133000")).isTrue();
        assertThat(PhoneUtils.isChinaTelecom("13900139000")).isFalse();
    }
}
