package com.tariffe.common.core.exception;

/**
 * Exception thrown when merchant is not found.
 */
public class MerchantNotFoundException extends BusinessException {

    private final Long merchantId;
    private final String merchantCode;

    public MerchantNotFoundException(Long merchantId) {
        super("2001", String.format("商户不存在: %d", merchantId));
        this.merchantId = merchantId;
        this.merchantCode = null;
    }

    public MerchantNotFoundException(String merchantCode) {
        super("2001", String.format("商户不存在: %s", merchantCode));
        this.merchantId = null;
        this.merchantCode = merchantCode;
    }

    public Long getMerchantId() {
        return merchantId;
    }

    public String getMerchantCode() {
        return merchantCode;
    }
}
