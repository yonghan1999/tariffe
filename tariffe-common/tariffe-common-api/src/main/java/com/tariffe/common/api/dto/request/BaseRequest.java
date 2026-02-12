package com.tariffe.common.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Base request class with common fields for API requests.
 */
@Data
public abstract class BaseRequest {

    /**
     * Merchant ID
     */
    @NotBlank(message = "Merchant ID cannot be empty")
    private String merchantId;

    /**
     * Request timestamp in milliseconds
     */
    @NotNull(message = "Timestamp cannot be empty")
    private Long timestamp;

    /**
     * Request signature
     */
    @NotBlank(message = "Signature cannot be empty")
    private String sign;
}
