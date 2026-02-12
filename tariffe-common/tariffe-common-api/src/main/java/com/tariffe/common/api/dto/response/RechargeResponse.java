package com.tariffe.common.api.dto.response;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Recharge response DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RechargeResponse {

    /**
     * Platform order number
     */
    private String orderNo;

    /**
     * Merchant order number
     */
    private String merchantOrderNo;

    /**
     * Order status
     */
    private String status;

    /**
     * Order creation time
     */
    private LocalDateTime createTime;
}
