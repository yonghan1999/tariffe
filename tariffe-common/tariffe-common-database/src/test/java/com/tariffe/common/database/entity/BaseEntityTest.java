package com.tariffe.common.database.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for BaseEntity.
 */
class BaseEntityTest {

    @Test
    @DisplayName("should have default values when entity is created")
    void should_haveDefaultValues_when_entityIsCreated() {
        // Given / When
        TestEntity entity = new TestEntity();

        // Then
        assertThat(entity.getId()).isNull();
        assertThat(entity.getCreatedAt()).isNull();
        assertThat(entity.getUpdatedAt()).isNull();
        assertThat(entity.getCreatedBy()).isNull();
        assertThat(entity.getUpdatedBy()).isNull();
        assertThat(entity.getVersion()).isNull();
        assertThat(entity.getIsDeleted()).isNull();
    }

    @Test
    @DisplayName("should set all fields correctly when values are provided")
    void should_setAllFieldsCorrectly_when_valuesAreProvided() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        // When
        TestEntity entity = new TestEntity();
        entity.setId(1L);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        entity.setCreatedBy("test-user");
        entity.setUpdatedBy("test-user");
        entity.setVersion(1);
        entity.setIsDeleted(EntityConstants.NOT_DELETED);

        // Then
        assertThat(entity.getId()).isEqualTo(1L);
        assertThat(entity.getCreatedAt()).isEqualTo(now);
        assertThat(entity.getUpdatedAt()).isEqualTo(now);
        assertThat(entity.getCreatedBy()).isEqualTo("test-user");
        assertThat(entity.getUpdatedBy()).isEqualTo("test-user");
        assertThat(entity.getVersion()).isEqualTo(1);
        assertThat(entity.getIsDeleted()).isEqualTo(EntityConstants.NOT_DELETED);
    }

    @Test
    @DisplayName("should use NOT_DELETED constant for active records")
    void should_useNotDeletedConstant_forActiveRecords() {
        // Given / When
        TestEntity entity = new TestEntity();
        entity.setIsDeleted(EntityConstants.NOT_DELETED);

        // Then
        assertThat(entity.getIsDeleted()).isEqualTo("0");
    }

    @Test
    @DisplayName("should use DELETED constant for deleted records")
    void should_useDeletedConstant_forDeletedRecords() {
        // Given / When
        TestEntity entity = new TestEntity();
        entity.setIsDeleted(EntityConstants.DELETED);

        // Then
        assertThat(entity.getIsDeleted()).isEqualTo("1");
    }

    /**
     * Test entity class for testing BaseEntity.
     */
    static class TestEntity extends BaseEntity {

        private static final long serialVersionUID = 1L;
    }
}
