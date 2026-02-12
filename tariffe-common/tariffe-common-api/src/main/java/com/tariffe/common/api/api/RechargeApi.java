package com.tariffe.common.api.api;

import com.tariffe.common.api.dto.request.OrderQueryRequest;
import com.tariffe.common.api.dto.request.RechargeRequest;
import com.tariffe.common.api.dto.response.OrderQueryResponse;
import com.tariffe.common.api.dto.response.RechargeResponse;
import com.tariffe.common.api.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Recharge API interface.
 */
@Tag(name = "Recharge API", description = "Phone recharge related interfaces")
public interface RechargeApi {

    /**
     * Initiate a recharge order.
     *
     * @param request recharge request
     * @return recharge response with order info
     */
    @Operation(summary = "Initiate recharge", description = "Create a recharge order")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Success"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Parameter error"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Signature error")
    })
    @PostMapping("/recharge")
    ApiResponse<RechargeResponse> recharge(@Valid @RequestBody RechargeRequest request);

    /**
     * Query order status.
     *
     * @param request order query request
     * @return order query response
     */
    @Operation(summary = "Query order", description = "Query order status by order number")
    @PostMapping("/order/query")
    ApiResponse<OrderQueryResponse> queryOrder(@Valid @RequestBody OrderQueryRequest request);
}
