package com.tariffe.common.core.exception;

import com.tariffe.common.core.enums.OrderStatus;

/**
 * Exception thrown when illegal status transition is attempted.
 */
public class IllegalStatusTransitionException extends BusinessException {

    private final String orderNo;
    private final OrderStatus fromStatus;
    private final OrderStatus toStatus;

    public IllegalStatusTransitionException(String orderNo, OrderStatus fromStatus, OrderStatus toStatus) {
        super(
                "3003",
                String.format(
                        "非法状态转换。订单: %s, 从 %s 到 %s", orderNo, fromStatus.getDescription(), toStatus.getDescription()));
        this.orderNo = orderNo;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public OrderStatus getFromStatus() {
        return fromStatus;
    }

    public OrderStatus getToStatus() {
        return toStatus;
    }
}
