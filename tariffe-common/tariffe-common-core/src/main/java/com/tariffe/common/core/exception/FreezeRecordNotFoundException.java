package com.tariffe.common.core.exception;

/**
 * Exception thrown when freeze record is not found.
 */
public class FreezeRecordNotFoundException extends BusinessException {

    private final String orderNo;

    public FreezeRecordNotFoundException(String orderNo) {
        super("6001", String.format("冻结记录不存在: %s", orderNo));
        this.orderNo = orderNo;
    }

    public String getOrderNo() {
        return orderNo;
    }
}
