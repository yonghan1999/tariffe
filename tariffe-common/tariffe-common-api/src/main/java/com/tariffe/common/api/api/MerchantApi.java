package com.tariffe.common.api.api;

import com.tariffe.common.api.dto.request.MerchantRegisterRequest;
import com.tariffe.common.api.dto.response.MerchantInfoResponse;
import com.tariffe.common.api.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Merchant API interface.
 */
@Tag(name = "Merchant API", description = "Merchant management related interfaces")
public interface MerchantApi {

    /**
     * Register a new merchant.
     *
     * @param request merchant registration request
     * @return merchant info response
     */
    @Operation(summary = "Merchant registration", description = "Register a new merchant")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Success"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Parameter error")
    })
    @PostMapping("/merchant/register")
    ApiResponse<MerchantInfoResponse> register(@Valid @RequestBody MerchantRegisterRequest request);

    /**
     * Get merchant balance.
     *
     * @param merchantId merchant ID from header
     * @return merchant info response with balance
     */
    @Operation(summary = "Query balance", description = "Get merchant balance information")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Success"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/merchant/balance")
    ApiResponse<MerchantInfoResponse> getBalance(@RequestHeader("X-Merchant-Id") Long merchantId);
}
