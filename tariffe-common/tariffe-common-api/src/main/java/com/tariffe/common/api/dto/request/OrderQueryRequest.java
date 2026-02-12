package com.tariffe.common.api.dto.request;

import jakarta.validation.constraints.AssertTrue;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Order query request DTO.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderQueryRequest extends BaseRequest {

    /**
     * Platform order number
     */
    private String orderNo;

    /**
     * Merchant order number
     */
    private String merchantOrderNo;

    /**
     * Validate that at least one order number is provided.
     *
     * @return true if at least one order number is provided
     */
    @AssertTrue(message = "Order number or merchant order number must be provided")
    @SuppressWarnings("unused")
    public boolean isAtLeastOneOrderNumberProvided() {
        return (orderNo != null && !orderNo.isBlank())
                || (merchantOrderNo != null && !merchantOrderNo.isBlank());
    }
}
