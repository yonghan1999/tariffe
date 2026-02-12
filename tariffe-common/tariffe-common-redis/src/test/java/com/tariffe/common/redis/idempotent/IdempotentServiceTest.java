package com.tariffe.common.redis.idempotent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import com.tariffe.common.redis.config.TariffeRedisProperties;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class IdempotentServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    private TariffeRedisProperties properties;
    private IdempotentService idempotentService;

    @BeforeEach
    void setUp() {
        properties = new TariffeRedisProperties();
        properties.setDefaultExpireSeconds(3600);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        idempotentService = new IdempotentService(redisTemplate, properties);
    }

    @Test
    void should_return_false_when_keyNotExists() {
        // Given
        String key = "non-exist-key";
        when(redisTemplate.hasKey(anyString())).thenReturn(false);

        // When
        boolean exists = idempotentService.exists(key);

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void should_return_true_when_keyExists() {
        // Given
        String key = "idempotent:1";
        when(redisTemplate.hasKey(anyString())).thenReturn(true);

        // When
        boolean exists = idempotentService.exists(key);

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void should_return_true_when_setIfAbsentCalledFirstTime() {
        // Given
        String key = "idempotent:2";
        when(valueOperations.setIfAbsent(anyString(), any(), anyLong(), eq(TimeUnit.SECONDS)))
                .thenReturn(true);

        // When
        boolean result = idempotentService.setIfAbsent(key, "value1", 60);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void should_return_false_when_setIfAbsentCalledWithDuplicateKey() {
        // Given
        String key = "idempotent:3";
        when(valueOperations.setIfAbsent(anyString(), any(), anyLong(), eq(TimeUnit.SECONDS)))
                .thenReturn(false);

        // When
        boolean result = idempotentService.setIfAbsent(key, "value2", 60);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void should_return_null_when_getResultCalledWithNonExistentKey() {
        // Given
        String key = "non-existent-result-key";
        when(valueOperations.get(anyString())).thenReturn(null);

        // When
        String result = idempotentService.getResult(key, String.class);

        // Then
        assertThat(result).isNull();
    }

    @Test
    void should_cache_result_successfully() {
        // Given
        String key = "idempotent:result:1";
        String result = "cached-result";

        // When
        idempotentService.cacheResult(key, result, 60);

        // Then
        verify(valueOperations).set(anyString(), anyString(), eq(60L), eq(TimeUnit.SECONDS));
    }
}
