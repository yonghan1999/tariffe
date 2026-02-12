package com.tariffe.common.api.context;

import org.springframework.stereotype.Component;

/**
 * Holder for request context that delegates to RequestContext ThreadLocal.
 * This component can be injected into Spring beans.
 */
@Component
public class RequestContextHolder {

    /**
     * Get the current request context.
     *
     * @return current context or null if not set
     */
    public RequestContext getContext() {
        return RequestContext.getCurrent();
    }

    /**
     * Set the current request context.
     *
     * @param context the context to set
     */
    public void setContext(RequestContext context) {
        RequestContext.setCurrent(context);
    }

    /**
     * Clear the current request context.
     */
    public void clearContext() {
        RequestContext.clear();
    }
}
