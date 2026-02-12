package com.tariffe.common.database.mapper;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.tariffe.common.database.entity.BaseEntity;
import com.tariffe.common.database.entity.EntityConstants;
import java.io.Serializable;
import java.util.Collection;

/**
 * Extended BaseMapper with additional common operations.
 * Provides soft delete, batch soft delete, and pessimistic lock operations.
 *
 * @param <T> the entity type
 */
public interface BaseMapper<T extends BaseEntity> extends com.baomidou.mybatisplus.core.mapper.BaseMapper<T> {

    /**
     * Soft delete a record by ID.
     * Uses LambdaUpdateWrapper for table name resolution.
     *
     * @param id the record ID
     * @return the number of affected rows
     */
    default int softDeleteById(Serializable id) {
        T entity = selectById(id);
        if (entity == null) {
            return 0;
        }
        entity.setIsDeleted(EntityConstants.DELETED);
        return updateById(entity);
    }

    /**
     * Soft delete multiple records by IDs.
     *
     * @param ids the collection of record IDs
     * @return the number of affected rows
     */
    default int softDeleteBatchIds(Collection<? extends Serializable> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        LambdaUpdateWrapper<T> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(BaseEntity::getId, ids)
               .set(BaseEntity::getIsDeleted, EntityConstants.DELETED);
        return update(null, wrapper);
    }

    /**
     * Select a record by ID, excluding soft-deleted records.
     * Note: MyBatis-Plus @TableLogic handles soft delete filtering automatically.
     *
     * @param id the record ID
     * @return the record, or null if not found or deleted
     */
    default T selectByIdNotDeleted(Serializable id) {
        return selectById(id);
    }

    /**
     * Select a record by ID with FOR UPDATE lock.
     * This method should be overridden in concrete mapper interfaces
     * with proper @Select annotation including the table name.
     *
     * Example:
     * <pre>
     * &#064;Select("SELECT * FROM your_table WHERE id = #{id} FOR UPDATE")
     * YourEntity selectByIdForUpdate(Serializable id);
     * </pre>
     *
     * @param id the record ID
     * @return the locked record, or null if not found
     * @throws UnsupportedOperationException if not overridden
     */
    default T selectByIdForUpdate(Serializable id) {
        throw new UnsupportedOperationException(
            "selectByIdForUpdate must be overridden in the concrete mapper " +
            "with @Select annotation including the table name");
    }
}
