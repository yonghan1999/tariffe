package com.tariffe.common.core.enums;

/**
 * Transaction type enum for account operations.
 */
public enum TransactionType {
    FREEZE("冻结", "OUT"),
    UNFREEZE("解冻", "IN"),
    DEDUCT("扣款", "OUT"),
    REFUND("退款", "IN"),
    RECHARGE("充值", "IN"),
    WITHDRAW("提现", "OUT"),
    SETTLE("结算", "OUT");

    private final String description;
    private final String direction;

    TransactionType(String description, String direction) {
        this.description = description;
        this.direction = direction;
    }

    public String getDescription() {
        return description;
    }

    public String getDirection() {
        return direction;
    }

    public boolean isIncoming() {
        return "IN".equals(direction);
    }

    public boolean isOutgoing() {
        return "OUT".equals(direction);
    }
}
