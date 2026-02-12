package com.tariffe.common.redis.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RateLimiterTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    private RateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        rateLimiter = new RateLimiter(redisTemplate);
    }

    @Test
    void should_acquire_token_when_tokensAvailable() {
        // Given
        String key = "rate:limit:1";
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any()))
                .thenReturn(1L);

        // When
        boolean acquired = rateLimiter.tryAcquire(key, 10, 1);

        // Then
        assertThat(acquired).isTrue();
    }

    @Test
    void should_reject_when_tokensExhausted() {
        // Given
        String key = "rate:limit:2";
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any()))
                .thenReturn(0L);

        // When
        boolean acquired = rateLimiter.tryAcquire(key, 10, 1);

        // Then
        assertThat(acquired).isFalse();
    }

    @Test
    void should_acquire_for_merchant_when_requestsAvailable() {
        // Given
        Long merchantId = 1001L;
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any()))
                .thenReturn(1L);

        // When
        boolean acquired = rateLimiter.tryAcquireForMerchant(merchantId, 100);

        // Then
        assertThat(acquired).isTrue();
    }

    @Test
    void should_reject_for_merchant_when_requestsExhausted() {
        // Given
        Long merchantId = 1002L;
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any()))
                .thenReturn(0L);

        // When
        boolean acquired = rateLimiter.tryAcquireForMerchant(merchantId, 5);

        // Then
        assertThat(acquired).isFalse();
    }

    @Test
    void should_allow_single_token_when_maxTokensIsOne() {
        // Given
        String key = "rate:limit:single";
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any()))
                .thenReturn(1L);

        // When
        boolean first = rateLimiter.tryAcquire(key, 1, 1);

        // Then
        assertThat(first).isTrue();
    }
}
