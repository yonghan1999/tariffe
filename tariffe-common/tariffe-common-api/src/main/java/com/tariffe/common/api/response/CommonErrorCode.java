package com.tariffe.common.api.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Common error codes for the Tariffe Platform API.
 * Error code naming convention:
 * - 0xxx: Success/General
 * - 1xxx: Parameter/Request errors
 * - 2xxx: Merchant related errors
 * - 3xxx: Order related errors
 * - 4xxx: Channel/Recharge related errors
 * - 5xxx: System errors
 */
@Getter
@AllArgsConstructor
public enum CommonErrorCode implements ErrorCode {

    // Success
    SUCCESS("0000", "Success"),

    // Parameter/Request errors (1xxx)
    PARAM_ERROR("1001", "Parameter error"),
    SIGN_ERROR("1002", "Signature error"),
    TIMESTAMP_EXPIRED("1003", "Timestamp expired"),
    REQUEST_TOO_FREQUENT("1004", "Request too frequent"),

    // Merchant related errors (2xxx)
    MERCHANT_NOT_FOUND("2001", "Merchant not found"),
    MERCHANT_INACTIVE("2002", "Merchant status abnormal"),
    BALANCE_INSUFFICIENT("2003", "Insufficient balance"),

    // Order related errors (3xxx)
    ORDER_NOT_FOUND("3001", "Order not found"),
    ORDER_ALREADY_PROCESSED("3002", "Order already processed"),
    ORDER_STATUS_ERROR("3003", "Order status abnormal"),

    // Channel/Recharge related errors (4xxx)
    CHANNEL_UNAVAILABLE("4001", "Channel unavailable"),
    RECHARGE_FAILED("4002", "Recharge failed"),

    // System errors (5xxx)
    SYSTEM_ERROR("5000", "System error"),
    SERVICE_UNAVAILABLE("5001", "Service unavailable");

    private final String code;
    private final String message;
}
