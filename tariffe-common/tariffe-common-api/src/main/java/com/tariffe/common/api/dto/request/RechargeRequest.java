package com.tariffe.common.api.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Recharge request DTO.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RechargeRequest extends BaseRequest {

    /**
     * Merchant order number (unique per merchant)
     */
    @NotBlank(message = "Merchant order number cannot be empty")
    @Size(max = 64, message = "Merchant order number max length is 64 characters")
    private String merchantOrderNo;

    /**
     * Phone number to recharge (Chinese mobile format)
     */
    @NotBlank(message = "Phone number cannot be empty")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "Invalid phone number format")
    private String phoneNumber;

    /**
     * Recharge amount in Yuan
     */
    @NotNull(message = "Amount cannot be empty")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @DecimalMax(value = "10000.00", message = "Single amount cannot exceed 10000 Yuan")
    private BigDecimal amount;

    /**
     * Callback URL for status notification
     */
    @Size(max = 512, message = "Callback URL max length is 512 characters")
    private String callbackUrl;

    /**
     * Remark for the order
     */
    private String remark;
}
