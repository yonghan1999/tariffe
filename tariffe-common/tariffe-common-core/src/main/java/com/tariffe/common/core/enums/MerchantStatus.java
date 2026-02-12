package com.tariffe.common.core.enums;

/**
 * Merchant status enum.
 */
public enum MerchantStatus {
    ACTIVE("正常"),
    INACTIVE("停用"),
    SUSPENDED("冻结");

    private final String description;

    MerchantStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean canProcessOrders() {
        return this == ACTIVE;
    }
}
