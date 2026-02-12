package com.tariffe.common.api.api;

import com.tariffe.common.api.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Callback API interface for receiving channel notifications.
 */
@Tag(name = "Callback API", description = "Channel callback related interfaces")
public interface CallbackApi {

    /**
     * Receive callback from channel.
     *
     * @param channelCode  channel code
     * @param callbackData callback data from channel
     * @return success response
     */
    @Operation(summary = "Receive channel callback", description = "Channel notifies recharge result")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Success"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid callback data")
    })
    @PostMapping("/callback/{channelCode}")
    ApiResponse<Void> receiveCallback(
            @PathVariable String channelCode,
            @RequestBody String callbackData);
}
