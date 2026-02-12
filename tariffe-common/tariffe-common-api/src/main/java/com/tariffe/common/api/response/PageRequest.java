package com.tariffe.common.api.response;

/**
 * Interface for pagination request parameters.
 */
public interface PageRequest {

    /**
     * Get the page number (1-based).
     *
     * @return page number
     */
    Integer getPageNum();

    /**
     * Get the page size.
     *
     * @return page size
     */
    Integer getPageSize();
}
