package com.tariffe.common.redis.idempotent;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation for idempotent method execution.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Idempotent {
    /**
     * SpEL expression for the idempotent key.
     */
    String keyExpression();

    /**
     * Expiration time in seconds for the idempotent key.
     */
    int expireSeconds() default 600;

    /**
     * Message to return when duplicate request is detected.
     */
    String message() default "Duplicate request detected";
}
