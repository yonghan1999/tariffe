package com.tariffe.common.redis.lock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.reset;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import com.tariffe.common.redis.config.TariffeRedisProperties;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RedisDistributedLockTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    private TariffeRedisProperties properties;
    private RedisDistributedLock distributedLock;

    @BeforeEach
    void setUp() {
        reset(redisTemplate);
        properties = new TariffeRedisProperties();
        properties.setLockExpireSeconds(30);
        distributedLock = new RedisDistributedLock(redisTemplate, properties);
    }

    @Test
    void should_acquire_lock_successfully_when_lockAvailable() {
        // Given
        String lockKey = "test:lock";
        String requestId = UUID.randomUUID().toString();
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any()))
                .thenReturn(1L);

        // When
        boolean acquired = distributedLock.tryLock(lockKey, requestId, 30);

        // Then
        assertThat(acquired).isTrue();
    }

    @Test
    void should_fail_when_lockAlreadyHeld() {
        // Given
        String lockKey = "test:lock";
        String requestId = UUID.randomUUID().toString();
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any()))
                .thenReturn(0L);

        // When
        boolean acquired = distributedLock.tryLock(lockKey, requestId, 30);

        // Then
        assertThat(acquired).isFalse();
    }

    @Test
    void should_unlock_successfully_when_sameRequestIdProvided() {
        // Given
        String lockKey = "test:lock";
        String requestId = UUID.randomUUID().toString();
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any()))
                .thenReturn(1L);

        // When
        boolean unlocked = distributedLock.unlock(lockKey, requestId);

        // Then
        assertThat(unlocked).isTrue();
    }

    @Test
    void should_only_unlock_by_same_request_id() {
        // Given
        String lockKey = "test:lock";
        String wrongRequestId = UUID.randomUUID().toString();
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any()))
                .thenReturn(0L);

        // When
        boolean unlocked = distributedLock.unlock(lockKey, wrongRequestId);

        // Then
        assertThat(unlocked).isFalse();
    }

    @Test
    void should_execute_with_lock_successfully_when_lockAvailable() {
        // Given
        String lockKey = "test:lock";
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any()))
                .thenReturn(1L);

        // When
        String result = distributedLock.executeWithLock(lockKey, 30, () -> "success");

        // Then
        assertThat(result).isEqualTo("success");
    }

    @Test
    void should_throw_exception_when_lockCannotBeAcquired() {
        // Given
        String lockKey = "test:lock";
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any()))
                .thenReturn(0L);

        // When & Then
        assertThatThrownBy(() -> distributedLock.executeWithLock(lockKey, 30, () -> "success"))
                .isInstanceOf(LockExecutionException.class);
    }

    @Test
    void should_throw_exception_when_supplier_throws_exception() {
        // Given
        String lockKey = "test:lock";
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any()))
                .thenReturn(1L);

        // When & Then
        assertThatThrownBy(() -> distributedLock.executeWithLock(lockKey, 30, () -> {
                    throw new RuntimeException("Intentional test exception");
                }))
                .isInstanceOf(LockExecutionException.class)
                .hasCauseInstanceOf(RuntimeException.class);
    }
}
