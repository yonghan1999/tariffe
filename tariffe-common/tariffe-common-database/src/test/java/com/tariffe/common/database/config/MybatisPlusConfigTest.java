package com.tariffe.common.database.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for MybatisPlusConfig.
 */
class MybatisPlusConfigTest {

    @Test
    @DisplayName("should create MybatisPlusInterceptor bean")
    void should_createMybatisPlusInterceptorBean() {
        // Given
        MybatisPlusConfig config = new MybatisPlusConfig();

        // When
        MybatisPlusInterceptor interceptor = config.mybatisPlusInterceptor();

        // Then
        assertThat(interceptor).isNotNull();
    }

    @Test
    @DisplayName("should have pagination interceptor")
    void should_havePaginationInterceptor() {
        // Given
        MybatisPlusConfig config = new MybatisPlusConfig();

        // When
        MybatisPlusInterceptor interceptor = config.mybatisPlusInterceptor();

        // Then
        boolean hasPagination = interceptor.getInterceptors().stream()
                .anyMatch(intercept -> intercept instanceof PaginationInnerInterceptor);
        assertThat(hasPagination).isTrue();
    }

    @Test
    @DisplayName("should have optimistic lock interceptor")
    void should_haveOptimisticLockInterceptor() {
        // Given
        MybatisPlusConfig config = new MybatisPlusConfig();

        // When
        MybatisPlusInterceptor interceptor = config.mybatisPlusInterceptor();

        // Then
        boolean hasOptimisticLock = interceptor.getInterceptors().stream()
                .anyMatch(intercept -> intercept instanceof OptimisticLockerInnerInterceptor);
        assertThat(hasOptimisticLock).isTrue();
    }
}
