package com.tariffe.common.api.context;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TDD Test for RequestContextHolder
 */
@DisplayName("RequestContextHolder Tests")
class RequestContextHolderTest {

    private RequestContextHolder holder;

    @BeforeEach
    void setUp() {
        holder = new RequestContextHolder();
    }

    @AfterEach
    void cleanup() {
        holder.clearContext();
    }

    @Test
    @DisplayName("should get and set context through holder")
    void should_get_and_set_context_through_holder() {
        // Given
        RequestContext context = RequestContext.builder()
                .merchantId(1L)
                .traceId("trace-123")
                .build();

        // When
        holder.setContext(context);
        RequestContext retrieved = holder.getContext();

        // Then
        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getMerchantId()).isEqualTo(1L);
        assertThat(retrieved.getTraceId()).isEqualTo("trace-123");
    }

    @Test
    @DisplayName("should clear context through holder")
    void should_clear_context_through_holder() {
        // Given
        RequestContext context = RequestContext.builder()
                .merchantId(1L)
                .build();
        holder.setContext(context);

        // When
        holder.clearContext();
        RequestContext retrieved = holder.getContext();

        // Then
        assertThat(retrieved).isNull();
    }

    @Test
    @DisplayName("should return null when no context set")
    void should_return_null_when_no_context_set() {
        // When
        RequestContext retrieved = holder.getContext();

        // Then
        assertThat(retrieved).isNull();
    }
}
