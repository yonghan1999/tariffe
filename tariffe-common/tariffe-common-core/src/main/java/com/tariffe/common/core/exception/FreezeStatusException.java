package com.tariffe.common.core.exception;

import com.tariffe.common.core.enums.FreezeStatus;

/**
 * Exception thrown when freeze status is invalid for the operation.
 */
public class FreezeStatusException extends BusinessException {

    private final FreezeStatus currentStatus;
    private final String expectedStatus;

    public FreezeStatusException(FreezeStatus currentStatus, String expectedStatus) {
        super("6002", String.format("冻结状态异常。当前状态: %s, 期望状态: %s", currentStatus.getDescription(), expectedStatus));
        this.currentStatus = currentStatus;
        this.expectedStatus = expectedStatus;
    }

    public FreezeStatusException(String message) {
        super("6002", message);
        this.currentStatus = null;
        this.expectedStatus = null;
    }

    public FreezeStatus getCurrentStatus() {
        return currentStatus;
    }

    public String getExpectedStatus() {
        return expectedStatus;
    }
}
