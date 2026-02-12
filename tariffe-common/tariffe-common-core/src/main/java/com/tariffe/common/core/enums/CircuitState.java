package com.tariffe.common.core.enums;

/**
 * Circuit breaker state enum.
 *
 * State transitions:
 * CLOSED → (failure threshold reached) → OPEN
 * OPEN → (timeout elapsed) → HALF_OPEN
 * HALF_OPEN → (success) → CLOSED
 * HALF_OPEN → (failure) → OPEN
 */
public enum CircuitState {
    CLOSED("闭合", "正常状态，允许所有请求通过"),
    OPEN("打开", "熔断状态，拒绝所有请求"),
    HALF_OPEN("半开", "探测状态，允许部分请求通过");

    private final String name;
    private final String description;

    CircuitState(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getStateName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean allowRequest() {
        return this == CLOSED || this == HALF_OPEN;
    }
}
