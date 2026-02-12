package com.tariffe.common.core.enums;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Order status enum with state transition matrix.
 *
 * State transitions:
 * CREATED → PENDING → PROCESSING → SUCCESS
 *               ↓           ↓
 *            FAILED    TIMEOUT/FAILED
 */
public enum OrderStatus {
    CREATED("已创建", 1),
    PENDING("待处理", 2),
    PROCESSING("处理中", 3),
    SUCCESS("成功", 4),
    FAILED("失败", 5),
    TIMEOUT("超时", 6),
    CANCELLED("已取消", 7);

    private final String description;
    private final int level;

    /**
     * State transition matrix - defines valid state transitions.
     */
    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITION_MATRIX;

    static {
        TRANSITION_MATRIX = new HashMap<>();
        TRANSITION_MATRIX.put(CREATED, createSet(PENDING, FAILED, CANCELLED));
        TRANSITION_MATRIX.put(PENDING, createSet(PROCESSING, FAILED, TIMEOUT));
        TRANSITION_MATRIX.put(PROCESSING, createSet(SUCCESS, FAILED, TIMEOUT));
        TRANSITION_MATRIX.put(TIMEOUT, createSet(PROCESSING, FAILED));
        TRANSITION_MATRIX.put(SUCCESS, Collections.emptySet());
        TRANSITION_MATRIX.put(FAILED, Collections.emptySet());
        TRANSITION_MATRIX.put(CANCELLED, Collections.emptySet());
    }

    private static Set<OrderStatus> createSet(OrderStatus... statuses) {
        Set<OrderStatus> set = new HashSet<>();
        Collections.addAll(set, statuses);
        return Collections.unmodifiableSet(set);
    }

    OrderStatus(String description, int level) {
        this.description = description;
        this.level = level;
    }

    public String getDescription() {
        return description;
    }

    public int getLevel() {
        return level;
    }

    /**
     * Check if transition to target status is allowed.
     */
    public boolean canTransitionTo(OrderStatus target) {
        Set<OrderStatus> allowedTargets = TRANSITION_MATRIX.get(this);
        return allowedTargets != null && allowedTargets.contains(target);
    }

    /**
     * Check if this is a final status (no further transitions allowed).
     */
    public boolean isFinalStatus() {
        return this == SUCCESS || this == FAILED || this == CANCELLED;
    }

    /**
     * Check if this is a failure status.
     */
    public boolean isFailureStatus() {
        return this == FAILED || this == CANCELLED;
    }

    /**
     * Check if the order in this status can be retried.
     */
    public boolean isRetryable() {
        return this == TIMEOUT || this == PENDING;
    }

    /**
     * Get allowed target statuses.
     */
    public Set<OrderStatus> getAllowedTransitions() {
        return TRANSITION_MATRIX.getOrDefault(this, Collections.emptySet());
    }
}
