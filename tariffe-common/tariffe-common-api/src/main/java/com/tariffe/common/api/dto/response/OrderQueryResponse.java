package com.tariffe.common.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Order query response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderQueryResponse {

    /**
     * Platform order number
     */
    private String orderNo;

    /**
     * Merchant order number
     */
    private String merchantOrderNo;

    /**
     * Phone number
     */
    private String phoneNumber;

    /**
     * Recharge amount
     */
    private BigDecimal amount;

    /**
     * Order status
     */
    private String status;

    /**
     * Channel ID
     */
    private String channelId;

    /**
     * Error code (if failed)
     */
    private String errorCode;

    /**
     * Error message (if failed)
     */
    private String errorMessage;

    /**
     * Order creation time
     */
    private LocalDateTime createTime;

    /**
     * Order completion time
     */
    private LocalDateTime completeTime;
}
