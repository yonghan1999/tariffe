package com.tariffe.common.core.exception;

/**
 * Exception thrown when channel is unavailable.
 */
public class ChannelUnavailableException extends BusinessException {

    private final String channelCode;

    public ChannelUnavailableException(String channelCode) {
        super("4001", String.format("渠道不可用: %s", channelCode));
        this.channelCode = channelCode;
    }

    public ChannelUnavailableException(String channelCode, String reason) {
        super("4001", String.format("渠道不可用: %s, 原因: %s", channelCode, reason));
        this.channelCode = channelCode;
    }

    public String getChannelCode() {
        return channelCode;
    }
}
