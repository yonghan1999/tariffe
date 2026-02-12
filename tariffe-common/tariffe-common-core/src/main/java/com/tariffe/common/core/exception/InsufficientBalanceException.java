package com.tariffe.common.core.exception;

import java.math.BigDecimal;

/**
 * Exception thrown when account balance is insufficient.
 */
public class InsufficientBalanceException extends BusinessException {

    private final BigDecimal availableBalance;
    private final BigDecimal requiredAmount;

    public InsufficientBalanceException(BigDecimal availableBalance, BigDecimal requiredAmount) {
        super("2003", String.format("余额不足。可用: %s, 需要: %s", availableBalance, requiredAmount));
        this.availableBalance = availableBalance;
        this.requiredAmount = requiredAmount;
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    public BigDecimal getRequiredAmount() {
        return requiredAmount;
    }
}
