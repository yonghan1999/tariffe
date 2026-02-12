package com.tariffe.common.database.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.tariffe.common.core.constants.CommonConstants;
import com.tariffe.common.database.entity.EntityConstants;
import java.time.LocalDateTime;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

/**
 * Custom meta object handler for MyBatis-Plus automatic field filling.
 */
@Component
public class CustomMetaObjectHandler implements MetaObjectHandler {

    /**
     * Get the current user for audit fields.
     * Can be overridden in subclasses to integrate with security context.
     *
     * @return the current user
     */
    protected String getCurrentUser() {
        // TODO: Integrate with security context when available
        return CommonConstants.SYSTEM_USER;
    }

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        String currentUser = getCurrentUser();

        this.strictInsertFill(metaObject, "createdAt", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updatedAt", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "createdBy", String.class, currentUser);
        this.strictInsertFill(metaObject, "updatedBy", String.class, currentUser);
        this.strictInsertFill(metaObject, "version", Integer.class, 0);
        this.strictInsertFill(metaObject, "isDeleted", String.class, EntityConstants.NOT_DELETED);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        String currentUser = getCurrentUser();

        this.strictUpdateFill(metaObject, "updatedAt", LocalDateTime.class, now);
        this.strictUpdateFill(metaObject, "updatedBy", String.class, currentUser);
    }
}
