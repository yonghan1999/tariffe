package com.tariffe.common.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Callback notification request DTO (sent to merchants).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallbackNotifyRequest {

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
     * Error code (if failed)
     */
    private String errorCode;

    /**
     * Error message (if failed)
     */
    private String errorMessage;

    /**
     * Order completion time
     */
    private LocalDateTime completeTime;

    /**
     * Request timestamp
     */
    private Long timestamp;

    /**
     * Request signature
     */
    private String sign;
}
