package com.tariffe.common.database.page;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for PageResult.
 */
class PageResultTest {

    @Test
    @DisplayName("should create page result correctly when using factory method")
    void should_createPageResultCorrectly_when_usingFactoryMethod() {
        // Given
        List<String> records = Arrays.asList("a", "b", "c");
        PageRequest request = new PageRequest();
        request.setPageNum(1);
        request.setPageSize(10);

        // When
        PageResult<String> result = PageResult.of(records, 100L, request);

        // Then
        assertThat(result.getRecords()).hasSize(3);
        assertThat(result.getTotal()).isEqualTo(100L);
        assertThat(result.getPageNum()).isEqualTo(1);
        assertThat(result.getPageSize()).isEqualTo(10);
        assertThat(result.getTotalPages()).isEqualTo(10);
    }

    @Test
    @DisplayName("should calculate total pages correctly for exact division")
    void should_calculateTotalPagesCorrectly_forExactDivision() {
        // Given
        List<String> records = Arrays.asList("a", "b");
        PageRequest request = new PageRequest();
        request.setPageNum(1);
        request.setPageSize(10);

        // When
        PageResult<String> result = PageResult.of(records, 100L, request);

        // Then
        assertThat(result.getTotalPages()).isEqualTo(10);
    }

    @Test
    @DisplayName("should calculate total pages correctly for non-exact division")
    void should_calculateTotalPagesCorrectly_forNonExactDivision() {
        // Given
        List<String> records = Arrays.asList("a", "b");
        PageRequest request = new PageRequest();
        request.setPageNum(1);
        request.setPageSize(10);

        // When
        PageResult<String> result = PageResult.of(records, 95L, request);

        // Then
        assertThat(result.getTotalPages()).isEqualTo(10);
    }

    @Test
    @DisplayName("should return zero total pages when total is zero")
    void should_returnZeroTotalPages_when_totalIsZero() {
        // Given
        List<String> records = Collections.emptyList();
        PageRequest request = new PageRequest();
        request.setPageNum(1);
        request.setPageSize(10);

        // When
        PageResult<String> result = PageResult.of(records, 0L, request);

        // Then
        assertThat(result.getTotalPages()).isEqualTo(0);
    }

    @Test
    @DisplayName("should handle null records gracefully")
    void should_handleNullRecordsGracefully() {
        // Given
        PageRequest request = new PageRequest();
        request.setPageNum(1);
        request.setPageSize(10);

        // When
        PageResult<String> result = PageResult.of(null, 0L, request);

        // Then
        assertThat(result.getRecords()).isEmpty();
    }

    @Test
    @DisplayName("should handle null total gracefully")
    void should_handleNullTotalGracefully() {
        // Given
        List<String> records = Arrays.asList("a");
        PageRequest request = new PageRequest();
        request.setPageNum(1);
        request.setPageSize(10);

        // When
        PageResult<String> result = PageResult.of(records, null, request);

        // Then
        assertThat(result.getTotal()).isEqualTo(0L);
        assertThat(result.getTotalPages()).isEqualTo(0);
    }

    @Test
    @DisplayName("should create empty page result")
    void should_createEmptyPageResult() {
        // When
        PageResult<String> result = PageResult.empty();

        // Then
        assertThat(result.getRecords()).isEmpty();
        assertThat(result.getTotal()).isEqualTo(0L);
        assertThat(result.getPageNum()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(0);
        assertThat(result.isEmpty()).isTrue();
    }

    @Test
    @DisplayName("should return true for hasNext when more pages exist")
    void should_returnTrueForHasNext_when_morePagesExist() {
        // Given
        PageResult<String> result = new PageResult<>();
        result.setPageNum(1);
        result.setTotalPages(5);

        // When / Then
        assertThat(result.hasNext()).isTrue();
    }

    @Test
    @DisplayName("should return false for hasNext when on last page")
    void should_returnFalseForHasNext_when_onLastPage() {
        // Given
        PageResult<String> result = new PageResult<>();
        result.setPageNum(5);
        result.setTotalPages(5);

        // When / Then
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    @DisplayName("should return true for hasPrevious when not on first page")
    void should_returnTrueForHasPrevious_when_notOnFirstPage() {
        // Given
        PageResult<String> result = new PageResult<>();
        result.setPageNum(2);
        result.setTotalPages(5);

        // When / Then
        assertThat(result.hasPrevious()).isTrue();
    }

    @Test
    @DisplayName("should return false for hasPrevious when on first page")
    void should_returnFalseForHasPrevious_when_onFirstPage() {
        // Given
        PageResult<String> result = new PageResult<>();
        result.setPageNum(1);
        result.setTotalPages(5);

        // When / Then
        assertThat(result.hasPrevious()).isFalse();
    }

    @Test
    @DisplayName("should return true for isEmpty when records are empty")
    void should_returnTrueForIsEmpty_when_recordsAreEmpty() {
        // Given
        PageResult<String> result = new PageResult<>();
        result.setRecords(Collections.emptyList());

        // When / Then
        assertThat(result.isEmpty()).isTrue();
    }

    @Test
    @DisplayName("should return false for isEmpty when records exist")
    void should_returnFalseForIsEmpty_when_recordsExist() {
        // Given
        PageResult<String> result = new PageResult<>();
        result.setRecords(Arrays.asList("a", "b"));

        // When / Then
        assertThat(result.isEmpty()).isFalse();
    }

    @Test
    @DisplayName("should return true for isEmpty when records are null")
    void should_returnTrueForIsEmpty_when_recordsAreNull() {
        // Given
        PageResult<String> result = new PageResult<>();
        result.setRecords(null);

        // When / Then
        assertThat(result.isEmpty()).isTrue();
    }
}
