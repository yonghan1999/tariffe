package com.tariffe.common.api.dto.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Merchant information response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantInfoResponse {

    /**
     * Merchant ID
     */
    private Long merchantId;

    /**
     * Merchant code
     */
    private String merchantCode;

    /**
     * Merchant name
     */
    private String merchantName;

    /**
     * Merchant status
     */
    private String status;

    /**
     * Available balance
     */
    private BigDecimal availableBalance;

    /**
     * Frozen balance
     */
    private BigDecimal frozenBalance;

    /**
     * Pending balance
     */
    private BigDecimal pendingBalance;

    /**
     * Notification URL
     */
    private String notifyUrl;
}
