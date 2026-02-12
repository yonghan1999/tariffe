package com.tariffe.common.kafka.topic;

/**
 * Kafka Topic常量定义
 * 定义系统中所有的Kafka主题
 */
public final class TopicConstants {

    private TopicConstants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }

    // ==================== 订单相关Topic ====================

    /**
     * 订单创建
     */
    public static final String ORDER_CREATED = "tariffe.order.created";

    /**
     * 订单完成
     */
    public static final String ORDER_COMPLETED = "tariffe.order.completed";

    /**
     * 订单失败
     */
    public static final String ORDER_FAILED = "tariffe.order.failed";

    /**
     * 订单状态变更
     */
    public static final String ORDER_STATUS_CHANGED = "tariffe.order.status.changed";

    // ==================== 回调相关Topic ====================

    /**
     * 回调任务
     */
    public static final String CALLBACK_TASK = "tariffe.callback.task";

    /**
     * 回调重试
     */
    public static final String CALLBACK_RETRY = "tariffe.callback.retry";

    /**
     * 回调死信队列
     */
    public static final String CALLBACK_DEAD_LETTER = "tariffe.callback.dead-letter";

    // ==================== 账户相关Topic ====================

    /**
     * 账户冻结
     */
    public static final String ACCOUNT_FROZEN = "tariffe.account.frozen";

    /**
     * 账户扣款
     */
    public static final String ACCOUNT_DEDUCTED = "tariffe.account.deducted";

    /**
     * 账户退款
     */
    public static final String ACCOUNT_REFUNDED = "tariffe.account.refunded";

    // ==================== 对账相关Topic ====================

    /**
     * 对账任务
     */
    public static final String RECONCILE_TASK = "tariffe.reconcile.task";

    /**
     * 对账结果
     */
    public static final String RECONCILE_RESULT = "tariffe.reconcile.result";

    // ==================== 通知相关Topic ====================

    /**
     * 商户通知
     */
    public static final String NOTIFY_MERCHANT = "tariffe.notify.merchant";
}
