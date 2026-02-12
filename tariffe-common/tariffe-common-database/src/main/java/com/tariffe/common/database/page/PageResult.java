package com.tariffe.common.database.page;

import com.tariffe.common.core.constants.CommonConstants;
import java.util.Collections;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Page result containing paginated data and metadata.
 *
 * @param <T> the type of records in the page
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    /**
     * List of records in the current page.
     */
    private List<T> records;

    /**
     * Total number of records.
     */
    private Long total;

    /**
     * Current page number (1-indexed).
     */
    private Integer pageNum;

    /**
     * Number of records per page.
     */
    private Integer pageSize;

    /**
     * Total number of pages.
     */
    private Integer totalPages;

    /**
     * Create a PageResult from records, total count, and page request.
     *
     * @param records the list of records
     * @param total   the total number of records
     * @param request the page request
     * @param <T>     the type of records
     * @return the PageResult
     */
    public static <T> PageResult<T> of(List<T> records, Long total, PageRequest request) {
        PageResult<T> result = new PageResult<>();
        result.setRecords(records != null ? records : Collections.emptyList());
        result.setTotal(total != null ? total : 0L);
        result.setPageNum(request.getPageNum());
        result.setPageSize(request.getPageSize());
        result.setTotalPages(calculateTotalPages(total, request.getPageSize()));
        return result;
    }

    /**
     * Create an empty PageResult.
     *
     * @param <T> the type of records
     * @return an empty PageResult
     */
    public static <T> PageResult<T> empty() {
        PageResult<T> result = new PageResult<>();
        result.setRecords(Collections.emptyList());
        result.setTotal(0L);
        result.setPageNum(1);
        result.setPageSize(CommonConstants.DEFAULT_PAGE_SIZE);
        result.setTotalPages(0);
        return result;
    }

    /**
     * Calculate total pages based on total count and page size.
     *
     * @param total    the total number of records
     * @param pageSize the number of records per page
     * @return the total number of pages
     */
    private static int calculateTotalPages(Long total, Integer pageSize) {
        if (total == null || total == 0 || pageSize == null || pageSize == 0) {
            return 0;
        }
        return (int) Math.ceil((double) total / pageSize);
    }

    /**
     * Check if there is a next page.
     *
     * @return true if there is a next page
     */
    public boolean hasNext() {
        return pageNum < totalPages;
    }

    /**
     * Check if there is a previous page.
     *
     * @return true if there is a previous page
     */
    public boolean hasPrevious() {
        return pageNum > 1;
    }

    /**
     * Check if the result is empty.
     *
     * @return true if no records
     */
    public boolean isEmpty() {
        return records == null || records.isEmpty();
    }
}
