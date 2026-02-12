package com.tariffe.common.core.enums;

/**
 * Callback task status enum.
 */
public enum CallbackStatus {
    PENDING("待发送"),
    SUCCESS("成功"),
    FAILED("失败"),
    RETRYING("重试中"),
    DEAD_LETTER("死信");

    private final String description;

    CallbackStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean canRetry() {
        return this == PENDING || this == RETRYING || this == FAILED;
    }

    public boolean isCompleted() {
        return this == SUCCESS || this == DEAD_LETTER;
    }
}
