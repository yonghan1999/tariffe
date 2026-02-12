package com.tariffe.common.core.exception;

/**
 * Exception thrown when duplicate order is detected.
 */
public class DuplicateOrderException extends BusinessException {

    private final String orderNo;
    private final String merchantOrderNo;

    public DuplicateOrderException(String orderNo, String merchantOrderNo) {
        super("3002", String.format("订单已存在: %s", merchantOrderNo));
        this.orderNo = orderNo;
        this.merchantOrderNo = merchantOrderNo;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public String getMerchantOrderNo() {
        return merchantOrderNo;
    }
}
