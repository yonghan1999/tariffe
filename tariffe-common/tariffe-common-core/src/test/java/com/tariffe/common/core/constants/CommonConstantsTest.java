package com.tariffe.common.core.constants;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for CommonConstants.
 */
class CommonConstantsTest {

    @Test
    @DisplayName("should have default page size of 20")
    void should_haveDefaultPageSizeOf20() {
        assertThat(CommonConstants.DEFAULT_PAGE_SIZE).isEqualTo(20);
    }

    @Test
    @DisplayName("should have max page size of 1000")
    void should_haveMaxPageSizeOf1000() {
        assertThat(CommonConstants.MAX_PAGE_SIZE).isEqualTo(1000);
    }

    @Test
    @DisplayName("should have default page number of 1")
    void should_haveDefaultPageNumberOf1() {
        assertThat(CommonConstants.DEFAULT_PAGE_NUM).isEqualTo(1);
    }

    @Test
    @DisplayName("should have system user constant")
    void should_haveSystemUserConstant() {
        assertThat(CommonConstants.SYSTEM_USER).isEqualTo("system");
    }
}
