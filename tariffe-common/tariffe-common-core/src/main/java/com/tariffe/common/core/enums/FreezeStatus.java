package com.tariffe.common.core.enums;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Freeze status enum with state transition matrix for fund operations.
 *
 * State transitions:
 * FROZEN → DEDUCTED/REFUNDED/PARTIAL_REFUND
 */
public enum FreezeStatus {
    FROZEN("已冻结", 1),
    DEDUCTED("已扣减", 2),
    REFUNDED("已退款", 3),
    PARTIAL_REFUND("部分退款", 4);

    private final String description;
    private final int level;

    /**
     * State transition matrix.
     */
    private static final Map<FreezeStatus, Set<FreezeStatus>> TRANSITIONS;

    static {
        TRANSITIONS = new HashMap<>();
        TRANSITIONS.put(FROZEN, createSet(DEDUCTED, REFUNDED, PARTIAL_REFUND));
        TRANSITIONS.put(DEDUCTED, createSet(PARTIAL_REFUND));
        TRANSITIONS.put(REFUNDED, Collections.emptySet());
        TRANSITIONS.put(PARTIAL_REFUND, Collections.emptySet());
    }

    private static Set<FreezeStatus> createSet(FreezeStatus... statuses) {
        Set<FreezeStatus> set = new HashSet<>();
        Collections.addAll(set, statuses);
        return Collections.unmodifiableSet(set);
    }

    FreezeStatus(String description, int level) {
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
    public boolean canTransitionTo(FreezeStatus target) {
        Set<FreezeStatus> allowed = TRANSITIONS.get(this);
        return allowed != null && allowed.contains(target);
    }

    /**
     * Check if this is a final status.
     */
    public boolean isFinal() {
        return this == REFUNDED || this == PARTIAL_REFUND;
    }

    /**
     * Check if funds have been deducted.
     */
    public boolean isDeducted() {
        return this == DEDUCTED || this == PARTIAL_REFUND;
    }

    /**
     * Get allowed target statuses.
     */
    public Set<FreezeStatus> getAllowedTransitions() {
        return TRANSITIONS.getOrDefault(this, Collections.emptySet());
    }
}
