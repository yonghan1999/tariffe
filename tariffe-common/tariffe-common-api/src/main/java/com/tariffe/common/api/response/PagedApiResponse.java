package com.tariffe.common.api.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Paged API response format for list endpoints.
 *
 * @param <T> the type of items in the list
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PagedApiResponse<T> extends ApiResponse<List<T>> {

    /**
     * Current page number (1-based)
     */
    private Integer pageNum;

    /**
     * Page size
     */
    private Integer pageSize;

    /**
     * Total number of records
     */
    private Long total;

    /**
     * Total number of pages
     */
    private Integer totalPages;

    /**
     * Create a paged response from records and pagination info.
     *
     * @param records the list of records for current page
     * @param total   total number of records
     * @param request pagination request parameters
     * @param <T>     the type of items in the list
     * @return paged response
     */
    public static <T> PagedApiResponse<T> of(List<T> records, Long total, PageRequest request) {
        int pageSize = request.getPageSize() != null ? request.getPageSize() : 10;
        int totalPages = calculateTotalPages(total, pageSize);

        return PagedApiResponse.<T>builder()
                .code(CommonErrorCode.SUCCESS.getCode())
                .message(CommonErrorCode.SUCCESS.getMessage())
                .data(records)
                .pageNum(request.getPageNum())
                .pageSize(pageSize)
                .total(total)
                .totalPages(totalPages)
                .build();
    }

    /**
     * Calculate total number of pages.
     *
     * @param total    total number of records
     * @param pageSize page size
     * @return total pages
     */
    private static int calculateTotalPages(Long total, int pageSize) {
        if (total == null || total == 0 || pageSize <= 0) {
            return 0;
        }
        return (int) Math.ceil((double) total / pageSize);
    }
}
