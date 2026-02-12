package com.tariffe.common.database.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for EntityConstants.
 */
class EntityConstantsTest {

    @Test
    @DisplayName("should have NOT_DELETED value equal to '0'")
    void should_haveNotDeletedValueEqualToZero() {
        assertThat(EntityConstants.NOT_DELETED).isEqualTo("0");
    }

    @Test
    @DisplayName("should have DELETED value equal to '1'")
    void should_haveDeletedValueEqualToOne() {
        assertThat(EntityConstants.DELETED).isEqualTo("1");
    }

    @Test
    @DisplayName("should have different values for NOT_DELETED and DELETED")
    void should_haveDifferentValuesForNotDeletedAndDeleted() {
        assertThat(EntityConstants.NOT_DELETED).isNotEqualTo(EntityConstants.DELETED);
    }
}
