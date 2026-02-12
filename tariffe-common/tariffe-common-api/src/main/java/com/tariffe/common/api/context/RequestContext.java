package com.tariffe.common.api.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request context for storing request-scoped information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestContext {

    /**
     * Merchant ID
     */
    private Long merchantId;

    /**
     * Merchant code
     */
    private String merchantCode;

    /**
     * API key
     */
    private String apiKey;

    /**
     * Client IP address
     */
    private String clientIp;

    /**
     * Trace ID for request tracking
     */
    private String traceId;

    /**
     * Request timestamp
     */
    private Long requestTime;

    /**
     * User agent
     */
    private String userAgent;

    /**
     * ThreadLocal storage for request context
     */
    private static final ThreadLocal<RequestContext> CONTEXT = new ThreadLocal<>();

    /**
     * Get the current request context.
     *
     * @return current context or null if not set
     */
    public static RequestContext getCurrent() {
        return CONTEXT.get();
    }

    /**
     * Set the current request context.
     *
     * @param context the context to set
     */
    public static void setCurrent(RequestContext context) {
        CONTEXT.set(context);
    }

    /**
     * Clear the current request context.
     */
    public static void clear() {
        CONTEXT.remove();
    }
}
