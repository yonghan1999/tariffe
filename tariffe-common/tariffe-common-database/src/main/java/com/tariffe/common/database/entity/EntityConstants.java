package com.tariffe.common.database.entity;

/**
 * Entity constants for soft delete and other entity-related values.
 */
public final class EntityConstants {

    private EntityConstants() {
        // Private constructor to prevent instantiation
    }

    /**
     * Value indicating the record is not deleted.
     */
    public static final String NOT_DELETED = "0";

    /**
     * Value indicating the record is deleted.
     */
    public static final String DELETED = "1";
}
