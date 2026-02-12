package com.tariffe.common.database.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tariffe.common.database.entity.BaseEntity;
import com.tariffe.common.database.entity.EntityConstants;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for BaseMapper default methods.
 * Tests the interface contract without database dependency.
 */
class BaseMapperTest {

    @Test
    @DisplayName("should have softDeleteById method defined in interface")
    void should_haveSoftDeleteByIdMethodDefined() {
        // Given / When / Then - Verify method exists
        assertThat(BaseMapper.class).isInterface();
        try {
            BaseMapper.class.getMethod("softDeleteById", Serializable.class);
        } catch (NoSuchMethodException e) {
            throw new AssertionError("softDeleteById method should exist", e);
        }
    }

    @Test
    @DisplayName("should have softDeleteBatchIds method defined in interface")
    void should_haveSoftDeleteBatchIdsMethodDefined() {
        // Given / When / Then - Verify method exists
        try {
            BaseMapper.class.getMethod("softDeleteBatchIds", java.util.Collection.class);
        } catch (NoSuchMethodException e) {
            throw new AssertionError("softDeleteBatchIds method should exist", e);
        }
    }

    @Test
    @DisplayName("should have selectByIdNotDeleted method defined in interface")
    void should_haveSelectByIdNotDeletedMethodDefined() {
        // Given / When / Then - Verify method exists
        try {
            BaseMapper.class.getMethod("selectByIdNotDeleted", Serializable.class);
        } catch (NoSuchMethodException e) {
            throw new AssertionError("selectByIdNotDeleted method should exist", e);
        }
    }

    @Test
    @DisplayName("should have selectByIdForUpdate method defined in interface")
    void should_haveSelectByIdForUpdateMethodDefined() {
        // Given / When / Then - Verify method exists
        try {
            BaseMapper.class.getMethod("selectByIdForUpdate", Serializable.class);
        } catch (NoSuchMethodException e) {
            throw new AssertionError("selectByIdForUpdate method should exist", e);
        }
    }

    @Test
    @DisplayName("should extend MyBatis-Plus BaseMapper")
    void should_extendMyBatisPlusBaseMapper() {
        // Given / When / Then
        assertThat(com.baomidou.mybatisplus.core.mapper.BaseMapper.class)
                .isAssignableFrom(BaseMapper.class);
    }

    /**
     * Test entity class.
     */
    @Getter
    @Setter
    static class TestEntity extends BaseEntity {

        private static final long serialVersionUID = 1L;
        private String name;
    }
}
