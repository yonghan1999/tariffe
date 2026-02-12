package com.tariffe.common.core.exception;

/**
 * Exception thrown when signature verification fails.
 */
public class InvalidSignatureException extends BusinessException {

    public InvalidSignatureException() {
        super("1002", "签名验证失败");
    }

    public InvalidSignatureException(String message) {
        super("1002", message);
    }
}
