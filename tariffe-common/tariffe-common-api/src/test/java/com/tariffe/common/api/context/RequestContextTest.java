package com.tariffe.common.api.context;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TDD Test for RequestContext
 */
@DisplayName("RequestContext Tests")
class RequestContextTest {

    @AfterEach
    void cleanup() {
        RequestContext.clear();
    }

    @Test
    @DisplayName("should store and retrieve context")
    void should_store_and_retrieve_context() {
        // Given
        RequestContext context = RequestContext.builder()
                .merchantId(1L)
                .merchantCode("M001")
                .apiKey("test-api-key")
                .clientIp("127.0.0.1")
                .traceId(UUID.randomUUID().toString())
                .requestTime(System.currentTimeMillis())
                .userAgent("TestClient/1.0")
                .build();

        // When
        RequestContext.setCurrent(context);
        RequestContext retrieved = RequestContext.getCurrent();

        // Then
        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getMerchantId()).isEqualTo(1L);
        assertThat(retrieved.getMerchantCode()).isEqualTo("M001");
        assertThat(retrieved.getApiKey()).isEqualTo("test-api-key");
        assertThat(retrieved.getClientIp()).isEqualTo("127.0.0.1");
        assertThat(retrieved.getTraceId()).isNotNull();
        assertThat(retrieved.getRequestTime()).isNotNull();
        assertThat(retrieved.getUserAgent()).isEqualTo("TestClient/1.0");
    }

    @Test
    @DisplayName("should return null when no context set")
    void should_return_null_when_no_context_set() {
        // When
        RequestContext retrieved = RequestContext.getCurrent();

        // Then
        assertThat(retrieved).isNull();
    }

    @Test
    @DisplayName("should return null after clear")
    void should_return_null_after_clear() {
        // Given
        RequestContext context = RequestContext.builder()
                .merchantId(1L)
                .traceId("trace-123")
                .build();
        RequestContext.setCurrent(context);

        // When
        RequestContext.clear();
        RequestContext retrieved = RequestContext.getCurrent();

        // Then
        assertThat(retrieved).isNull();
    }

    @Test
    @DisplayName("should override existing context")
    void should_override_existing_context() {
        // Given
        RequestContext context1 = RequestContext.builder()
                .merchantId(1L)
                .traceId("trace-1")
                .build();
        RequestContext.setCurrent(context1);

        RequestContext context2 = RequestContext.builder()
                .merchantId(2L)
                .traceId("trace-2")
                .build();

        // When
        RequestContext.setCurrent(context2);
        RequestContext retrieved = RequestContext.getCurrent();

        // Then
        assertThat(retrieved.getMerchantId()).isEqualTo(2L);
        assertThat(retrieved.getTraceId()).isEqualTo("trace-2");
    }

    @Test
    @DisplayName("should build context with all fields")
    void should_build_context_with_all_fields() {
        // Given
        Long merchantId = 12345L;
        String merchantCode = "MERCHANT001";
        String apiKey = "api-key-123";
        String clientIp = "192.168.1.100";
        String traceId = UUID.randomUUID().toString();
        Long requestTime = System.currentTimeMillis();
        String userAgent = "Mozilla/5.0";

        // When
        RequestContext context = RequestContext.builder()
                .merchantId(merchantId)
                .merchantCode(merchantCode)
                .apiKey(apiKey)
                .clientIp(clientIp)
                .traceId(traceId)
                .requestTime(requestTime)
                .userAgent(userAgent)
                .build();

        // Then
        assertThat(context.getMerchantId()).isEqualTo(merchantId);
        assertThat(context.getMerchantCode()).isEqualTo(merchantCode);
        assertThat(context.getApiKey()).isEqualTo(apiKey);
        assertThat(context.getClientIp()).isEqualTo(clientIp);
        assertThat(context.getTraceId()).isEqualTo(traceId);
        assertThat(context.getRequestTime()).isEqualTo(requestTime);
        assertThat(context.getUserAgent()).isEqualTo(userAgent);
    }

    @Test
    @DisplayName("should handle null fields in context")
    void should_handle_null_fields_in_context() {
        // When
        RequestContext context = RequestContext.builder()
                .merchantId(1L)
                .build();

        // Then
        assertThat(context.getMerchantId()).isEqualTo(1L);
        assertThat(context.getMerchantCode()).isNull();
        assertThat(context.getClientIp()).isNull();
        assertThat(context.getTraceId()).isNull();
    }
}
