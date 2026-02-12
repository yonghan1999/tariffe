package com.tariffe.common.redis.cache;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import com.tariffe.common.redis.config.TariffeRedisProperties;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RedisCacheServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    private TariffeRedisProperties properties;
    private RedisCacheService cacheService;

    @BeforeEach
    void setUp() {
        properties = new TariffeRedisProperties();
        properties.setDefaultExpireSeconds(3600);
        properties.setLockExpireSeconds(30);
        properties.setEnableCache(true);

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        cacheService = new RedisCacheService(redisTemplate, stringRedisTemplate, properties);
    }

    @Test
    void should_set_value_with_expiry_when_keyAndValueProvided() {
        // Given
        String key = "test:key";
        String value = "test-value";

        // When
        cacheService.set(key, value, 60);

        // Then
        verify(valueOperations).set(eq(key), anyString(), eq(60L), eq(TimeUnit.SECONDS));
    }

    @Test
    void should_set_value_with_default_expiry_when_onlyKeyAndValueProvided() {
        // Given
        String key = "test:key";
        String value = "test-value";

        // When
        cacheService.set(key, value);

        // Then
        verify(valueOperations).set(eq(key), anyString(), eq(3600L), eq(TimeUnit.SECONDS));
    }

    @Test
    void should_return_value_when_keyExists() {
        // Given
        String key = "test:key";
        String expectedValue = "\"test-value\"";
        when(valueOperations.get(key)).thenReturn(expectedValue);

        // When
        String result = cacheService.get(key);

        // Then
        assertThat(result).isEqualTo(expectedValue);
    }

    @Test
    void should_return_null_when_keyNotExists() {
        // Given
        String key = "non-exist-key";
        when(valueOperations.get(key)).thenReturn(null);

        // When
        String result = cacheService.get(key);

        // Then
        assertThat(result).isNull();
    }

    @Test
    void should_delete_key_successfully_when_keyExists() {
        // Given
        String key = "test:key";
        when(redisTemplate.delete(key)).thenReturn(true);

        // When
        boolean deleted = cacheService.delete(key);

        // Then
        assertThat(deleted).isTrue();
        verify(redisTemplate).delete(key);
    }

    @Test
    void should_return_false_when_deletingNonExistentKey() {
        // Given
        String key = "non-existent-key";
        when(redisTemplate.delete(key)).thenReturn(false);

        // When
        boolean deleted = cacheService.delete(key);

        // Then
        assertThat(deleted).isFalse();
    }

    @Test
    void should_delete_multiple_keys_when_collectionProvided() {
        // Given
        Collection<String> keys = Arrays.asList("key1", "key2", "key3");
        when(redisTemplate.delete(anyCollection())).thenReturn(3L);

        // When
        long deletedCount = cacheService.delete(keys);

        // Then
        assertThat(deletedCount).isEqualTo(3);
        verify(redisTemplate).delete(keys);
    }

    @Test
    void should_return_true_when_keyExists() {
        // Given
        String key = "test:key";
        when(redisTemplate.hasKey(key)).thenReturn(true);

        // When
        boolean exists = cacheService.hasKey(key);

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void should_return_false_when_keyNotExists() {
        // Given
        String key = "non-existent-key";
        when(redisTemplate.hasKey(key)).thenReturn(false);

        // When
        boolean exists = cacheService.hasKey(key);

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void should_set_expiry_when_expireCalled() {
        // Given
        String key = "test:key";
        when(redisTemplate.expire(eq(key), anyLong(), eq(TimeUnit.SECONDS))).thenReturn(true);

        // When
        boolean result = cacheService.expire(key, 120);

        // Then
        assertThat(result).isTrue();
        verify(redisTemplate).expire(key, 120, TimeUnit.SECONDS);
    }

    @Test
    void should_return_ttl_when_getExpireCalled() {
        // Given
        String key = "test:key";
        when(redisTemplate.getExpire(key, TimeUnit.SECONDS)).thenReturn(60L);

        // When
        long ttl = cacheService.getExpire(key);

        // Then
        assertThat(ttl).isEqualTo(60);
    }
}
