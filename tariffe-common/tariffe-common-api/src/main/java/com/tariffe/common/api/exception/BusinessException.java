package com.tariffe.common.api.exception;

import com.tariffe.common.api.response.CommonErrorCode;
import com.tariffe.common.api.response.ErrorCode;
import java.io.Serial;
import lombok.Getter;

/**
 * Base exception for all business exceptions.
 */
@Getter
public class BusinessException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Error code
     */
    private final String code;

    /**
     * Create a business exception with error code.
     *
     * @param errorCode the error code
     */
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    /**
     * Create a business exception with error code and custom message.
     *
     * @param errorCode the error code
     * @param message   the custom message
     */
    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
    }

    /**
     * Create a business exception with code and message.
     *
     * @param code    the error code
     * @param message the error message
     */
    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * Create a business exception with error code and cause.
     *
     * @param errorCode the error code
     * @param cause     the cause
     */
    public BusinessException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.code = errorCode.getCode();
    }
}
