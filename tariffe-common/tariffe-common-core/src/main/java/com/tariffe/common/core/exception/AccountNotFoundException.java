package com.tariffe.common.core.exception;

/**
 * Exception thrown when account is not found.
 */
public class AccountNotFoundException extends BusinessException {

    private final Long accountId;

    public AccountNotFoundException(Long accountId) {
        super("2004", String.format("账户不存在: %d", accountId));
        this.accountId = accountId;
    }

    public Long getAccountId() {
        return accountId;
    }
}
