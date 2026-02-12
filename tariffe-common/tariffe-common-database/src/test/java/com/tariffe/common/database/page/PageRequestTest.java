package com.tariffe.common.database.page;

import static org.assertj.core.api.Assertions.assertThat;

import com.tariffe.common.core.constants.CommonConstants;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for PageRequest.
 */
class PageRequestTest {

    @Test
    @DisplayName("should have default values when created")
    void should_haveDefaultValues_when_created() {
        // Given / When
        PageRequest request = new PageRequest();

        // Then
        assertThat(request.getPageNum()).isEqualTo(CommonConstants.DEFAULT_PAGE_NUM);
        assertThat(request.getPageSize()).isEqualTo(CommonConstants.DEFAULT_PAGE_SIZE);
        assertThat(request.getOrderBy()).isNull();
        assertThat(request.getOrderDirection()).isEqualTo("DESC");
    }

    @Test
    @DisplayName("should calculate correct offset for first page")
    void should_calculateCorrectOffset_forFirstPage() {
        // Given
        PageRequest request = new PageRequest();
        request.setPageNum(1);
        request.setPageSize(10);

        // When
        long offset = request.getOffset();

        // Then
        assertThat(offset).isEqualTo(0L);
    }

    @Test
    @DisplayName("should calculate correct offset for second page")
    void should_calculateCorrectOffset_forSecondPage() {
        // Given
        PageRequest request = new PageRequest();
        request.setPageNum(2);
        request.setPageSize(10);

        // When
        long offset = request.getOffset();

        // Then
        assertThat(offset).isEqualTo(10L);
    }

    @Test
    @DisplayName("should calculate correct offset for third page with 20 items per page")
    void should_calculateCorrectOffset_forThirdPageWith20Items() {
        // Given
        PageRequest request = new PageRequest();
        request.setPageNum(3);
        request.setPageSize(20);

        // When
        long offset = request.getOffset();

        // Then
        assertThat(offset).isEqualTo(40L);
    }

    @Test
    @DisplayName("should return true when ordering is specified")
    void should_returnTrue_when_orderingIsSpecified() {
        // Given
        PageRequest request = new PageRequest();
        request.setOrderBy("created_at");

        // When
        boolean hasOrdering = request.hasOrdering();

        // Then
        assertThat(hasOrdering).isTrue();
    }

    @Test
    @DisplayName("should return false when ordering is not specified")
    void should_returnFalse_when_orderingIsNotSpecified() {
        // Given
        PageRequest request = new PageRequest();

        // When
        boolean hasOrdering = request.hasOrdering();

        // Then
        assertThat(hasOrdering).isFalse();
    }

    @Test
    @DisplayName("should return false when ordering is empty string")
    void should_returnFalse_when_orderingIsEmptyString() {
        // Given
        PageRequest request = new PageRequest();
        request.setOrderBy("   ");

        // When
        boolean hasOrdering = request.hasOrdering();

        // Then
        assertThat(hasOrdering).isFalse();
    }

    @Test
    @DisplayName("should return ASC for ascending order direction")
    void should_returnAsc_forAscendingOrderDirection() {
        // Given
        PageRequest request = new PageRequest();
        request.setOrderDirection("ASC");

        // When
        String direction = request.getSafeOrderDirection();

        // Then
        assertThat(direction).isEqualTo("ASC");
    }

    @Test
    @DisplayName("should return ASC for lowercase ascending order direction")
    void should_returnAsc_forLowercaseAscendingOrderDirection() {
        // Given
        PageRequest request = new PageRequest();
        request.setOrderDirection("asc");

        // When
        String direction = request.getSafeOrderDirection();

        // Then
        assertThat(direction).isEqualTo("ASC");
    }

    @Test
    @DisplayName("should return DESC for invalid order direction")
    void should_returnDesc_forInvalidOrderDirection() {
        // Given
        PageRequest request = new PageRequest();
        request.setOrderDirection("INVALID");

        // When
        String direction = request.getSafeOrderDirection();

        // Then
        assertThat(direction).isEqualTo("DESC");
    }

    @Test
    @DisplayName("should return DESC for null order direction")
    void should_returnDesc_forNullOrderDirection() {
        // Given
        PageRequest request = new PageRequest();
        request.setOrderDirection(null);

        // When
        String direction = request.getSafeOrderDirection();

        // Then
        assertThat(direction).isEqualTo("DESC");
    }
}
