package com.tariffe.common.api.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TDD Test for PagedApiResponse
 */
@DisplayName("PagedApiResponse Tests")
class PagedApiResponseTest {

    @Test
    @DisplayName("should create paged response with records and pagination info")
    void should_create_paged_response_with_records_and_pagination_info() {
        // Given
        List<String> records = Arrays.asList("item1", "item2", "item3");
        long total = 100L;
        PageRequest request = new PageRequest(1, 10);

        // When
        PagedApiResponse<String> response = PagedApiResponse.of(records, total, request);

        // Then
        assertThat(response.getCode()).isEqualTo("0000");
        assertThat(response.getMessage()).isEqualTo("Success");
        assertThat(response.getData()).isEqualTo(records);
        assertThat(response.getPageNum()).isEqualTo(1);
        assertThat(response.getPageSize()).isEqualTo(10);
        assertThat(response.getTotal()).isEqualTo(100L);
        assertThat(response.getTotalPages()).isEqualTo(10);
    }

    @Test
    @DisplayName("should calculate total pages correctly when not divisible")
    void should_calculate_total_pages_correctly_when_not_divisible() {
        // Given
        List<String> records = Arrays.asList("item1", "item2");
        long total = 25L;
        PageRequest request = new PageRequest(2, 10);

        // When
        PagedApiResponse<String> response = PagedApiResponse.of(records, total, request);

        // Then
        assertThat(response.getTotalPages()).isEqualTo(3);
    }

    @Test
    @DisplayName("should handle empty records")
    void should_handle_empty_records() {
        // Given
        List<String> records = List.of();
        long total = 0L;
        PageRequest request = new PageRequest(1, 10);

        // When
        PagedApiResponse<String> response = PagedApiResponse.of(records, total, request);

        // Then
        assertThat(response.getData()).isEmpty();
        assertThat(response.getTotal()).isEqualTo(0L);
        assertThat(response.getTotalPages()).isEqualTo(0);
    }

    @Test
    @DisplayName("should handle single page results")
    void should_handle_single_page_results() {
        // Given
        List<String> records = Arrays.asList("item1", "item2");
        long total = 2L;
        PageRequest request = new PageRequest(1, 10);

        // When
        PagedApiResponse<String> response = PagedApiResponse.of(records, total, request);

        // Then
        assertThat(response.getTotalPages()).isEqualTo(1);
    }

    @Test
    @DisplayName("should include timestamp in paged response")
    void should_include_timestamp_in_paged_response() {
        // Given
        List<String> records = List.of("item1");
        PageRequest request = new PageRequest(1, 10);

        // When
        PagedApiResponse<String> response = PagedApiResponse.of(records, 1L, request);

        // Then
        assertThat(response.getTimestamp()).isNotNull();
        assertThat(response.getTimestamp()).isGreaterThan(0);
    }

    /**
     * Simple PageRequest stub for testing
     */
    record PageRequest(Integer pageNum, Integer pageSize) {}
}
