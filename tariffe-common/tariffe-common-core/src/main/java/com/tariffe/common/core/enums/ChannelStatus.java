package com.tariffe.common.core.enums;

/**
 * Channel status enum.
 */
public enum ChannelStatus {
    ACTIVE("正常"),
    INACTIVE("停用"),
    MAINTENANCE("维护中");

    private final String description;

    ChannelStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean isAvailable() {
        return this == ACTIVE;
    }
}
