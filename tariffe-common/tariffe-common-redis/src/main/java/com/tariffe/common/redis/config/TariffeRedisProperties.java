package com.tariffe.common.redis.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * Redis configuration properties for Tariffe platform.
 */
@Data
@Component
@ConfigurationProperties(prefix = "tariffe.redis")
public class TariffeRedisProperties {
    /**
     * Default expiration time in seconds for cache entries.
     */
    private Integer defaultExpireSeconds = 3600;

    /**
     * Default expiration time in seconds for distributed locks.
     */
    private Integer lockExpireSeconds = 30;

    /**
     * Enable or disable caching functionality.
     */
    private Boolean enableCache = true;
}
