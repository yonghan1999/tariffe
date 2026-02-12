package com.tariffe.common.database.page;

import com.tariffe.common.core.constants.CommonConstants;
import lombok.Data;

/**
 * Page request parameters for pagination queries.
 */
@Data
public class PageRequest {

    /**
     * Page number (1-indexed).
     */
    private Integer pageNum = CommonConstants.DEFAULT_PAGE_NUM;

    /**
     * Number of records per page.
     */
    private Integer pageSize = CommonConstants.DEFAULT_PAGE_SIZE;

    /**
     * Order by field name.
     */
    private String orderBy;

    /**
     * Order direction (ASC or DESC).
     */
    private String orderDirection = "DESC";

    /**
     * Get the offset for database queries.
     *
     * @return the offset value
     */
    public long getOffset() {
        return (long) (pageNum - 1) * pageSize;
    }

    /**
     * Check if ordering is specified.
     *
     * @return true if ordering is specified
     */
    public boolean hasOrdering() {
        return orderBy != null && !orderBy.trim().isEmpty();
    }

    /**
     * Get the safe order direction (defaults to DESC).
     *
     * @return the order direction
     */
    public String getSafeOrderDirection() {
        if ("ASC".equalsIgnoreCase(orderDirection)) {
            return "ASC";
        }
        return "DESC";
    }
}
