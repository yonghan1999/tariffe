package com.tariffe.common.core.exception;

/**
 * Exception thrown when order is not found.
 */
public class OrderNotFoundException extends BusinessException {

    private final String orderNo;

    public OrderNotFoundException(String orderNo) {
        super("3001", String.format("订单不存在: %s", orderNo));
        this.orderNo = orderNo;
    }

    public String getOrderNo() {
        return orderNo;
    }
}
