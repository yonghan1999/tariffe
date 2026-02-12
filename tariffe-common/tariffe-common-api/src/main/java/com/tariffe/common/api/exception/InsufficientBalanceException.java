package com.tariffe.common.api.exception;

import com.tariffe.common.api.response.CommonErrorCode;
import java.io.Serial;
import java.math.BigDecimal;

/**
 * Exception thrown when merchant has insufficient balance.
 */
public class InsufficientBalanceException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final BigDecimal availableBalance;
    private final BigDecimal requiredAmount;

    /**
     * Create an insufficient balance exception.
     *
     * @param availableBalance the available balance
     * @param requiredAmount   the required amount
     */
    public InsufficientBalanceException(BigDecimal availableBalance, BigDecimal requiredAmount) {
        super(CommonErrorCode.BALANCE_INSUFFICIENT,
                String.format("Insufficient balance. Available: %s, Required: %s",
                        availableBalance, requiredAmount));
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
