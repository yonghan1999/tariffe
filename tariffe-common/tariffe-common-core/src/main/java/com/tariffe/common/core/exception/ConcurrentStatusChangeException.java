package com.tariffe.common.core.exception;

/**
 * Exception thrown when concurrent status change is detected.
 */
public class ConcurrentStatusChangeException extends BusinessException {

    public ConcurrentStatusChangeException(String message) {
        super("3004", message);
    }

    public ConcurrentStatusChangeException() {
        super("3004", "订单状态正在被修改，请稍后重试");
    }
}
