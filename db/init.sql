-- ============================================================================
-- Tariffe Platform Database Initialization Script
-- Version: 1.0.0
-- Date: 2025-02-12
-- Description: Creates all tables for the virtual goods supply platform
-- ============================================================================

-- ============================================================================
-- 1. Merchant Service Tables
-- ============================================================================

-- Merchant Table
CREATE TABLE IF NOT EXISTS tb_merchant (
    id                  BIGSERIAL PRIMARY KEY,
    merchant_code       VARCHAR(32) NOT NULL UNIQUE,
    merchant_name       VARCHAR(128) NOT NULL,
    contact_name        VARCHAR(64),
    contact_phone       VARCHAR(20),
    contact_email       VARCHAR(128),
    api_key             VARCHAR(64) NOT NULL UNIQUE,
    secret_key          VARCHAR(128) NOT NULL,
    notify_url          VARCHAR(512),
    status              VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    credit_limit        DECIMAL(15,2) DEFAULT 0,
    settlement_type     VARCHAR(20) NOT NULL DEFAULT 'PREPAID',
    rate_limit          INTEGER DEFAULT 100,
    ip_whitelist        TEXT,
    callback_retry      INTEGER DEFAULT 5,
    callback_timeout    INTEGER DEFAULT 30,
    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by          VARCHAR(64),
    updated_by          VARCHAR(64),
    version             INTEGER NOT NULL DEFAULT 0,
    is_deleted          CHAR(1) NOT NULL DEFAULT '0'
);

COMMENT ON TABLE tb_merchant IS 'Merchant information table';
COMMENT ON COLUMN tb_merchant.merchant_code IS 'Unique merchant code';
COMMENT ON COLUMN tb_merchant.api_key IS 'API key for authentication';
COMMENT ON COLUMN tb_merchant.secret_key IS 'Secret key for signature';

CREATE INDEX idx_merchant_status ON tb_merchant(status);
CREATE INDEX idx_merchant_code ON tb_merchant(merchant_code);

-- ============================================================================
-- 2. Account Service Tables
-- ============================================================================

-- Account Balance Table (Three-state balance model)
CREATE TABLE IF NOT EXISTS tb_account_balance (
    id                  BIGSERIAL PRIMARY KEY,
    account_id          BIGINT NOT NULL UNIQUE,

    -- Three-state balance
    available_balance   DECIMAL(15,2) NOT NULL DEFAULT 0,
    frozen_balance      DECIMAL(15,2) NOT NULL DEFAULT 0,
    pending_balance     DECIMAL(15,2) NOT NULL DEFAULT 0,

    -- Totals
    credit_limit        DECIMAL(15,2) NOT NULL DEFAULT 0,
    total_balance       DECIMAL(15,2) NOT NULL DEFAULT 0,

    -- Concurrency control
    version             INTEGER NOT NULL DEFAULT 0,
    last_update_time    TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    account_status      VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_account_balance CHECK (
        available_balance >= 0 AND
        frozen_balance >= 0 AND
        pending_balance >= 0
    )
);

COMMENT ON TABLE tb_account_balance IS 'Account balance with three-state model';
COMMENT ON COLUMN tb_account_balance.available_balance IS 'Available for consumption';
COMMENT ON COLUMN tb_account_balance.frozen_balance IS 'Frozen for pending orders';
COMMENT ON COLUMN tb_account_balance.pending_balance IS 'Consumed but not settled';

-- Account Freeze Record Table
CREATE TABLE IF NOT EXISTS tb_account_freeze (
    id                  BIGSERIAL PRIMARY KEY,
    freeze_no           VARCHAR(32) NOT NULL UNIQUE,
    account_id          BIGINT NOT NULL,
    related_order_no    VARCHAR(32) NOT NULL,

    freeze_amount       DECIMAL(15,2) NOT NULL,
    deducted_amount     DECIMAL(15,2) NOT NULL DEFAULT 0,
    refund_amount       DECIMAL(15,2) NOT NULL DEFAULT 0,

    freeze_status       VARCHAR(20) NOT NULL,

    freeze_time         TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deduct_time         TIMESTAMP(6),
    refund_time         TIMESTAMP(6),

    version             INTEGER NOT NULL DEFAULT 0,

    CONSTRAINT uk_freeze_order UNIQUE (related_order_no)
);

COMMENT ON TABLE tb_account_freeze IS 'Freeze record for each order';
COMMENT ON COLUMN tb_account_freeze.freeze_status IS 'FROZEN/DEDUCTED/REFUNDED/PARTIAL_REFUND';

CREATE INDEX idx_freeze_account ON tb_account_freeze(account_id);
CREATE INDEX idx_freeze_status ON tb_account_freeze(freeze_status);

-- Account Transaction Table
CREATE TABLE IF NOT EXISTS tb_account_transaction (
    id                  BIGSERIAL PRIMARY KEY,
    transaction_no      VARCHAR(32) NOT NULL UNIQUE,
    account_id          BIGINT NOT NULL,
    transaction_type    VARCHAR(20) NOT NULL,

    amount              DECIMAL(15,2) NOT NULL,
    direction           VARCHAR(10) NOT NULL,
    before_balance      DECIMAL(15,2) NOT NULL,
    after_balance       DECIMAL(15,2) NOT NULL,

    related_order_no    VARCHAR(32),
    related_freeze_no   VARCHAR(32),

    remark              VARCHAR(512),
    operator            VARCHAR(64),
    operator_type       VARCHAR(20),
    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE tb_account_transaction IS 'Account transaction history';
COMMENT ON COLUMN tb_account_transaction.transaction_type IS 'FREEZE/UNFREEZE/DEDUCT/REFUND/RECHARGE/WITHDRAW';

CREATE INDEX idx_trans_account ON tb_account_transaction(account_id);
CREATE INDEX idx_trans_order ON tb_account_transaction(related_order_no);
CREATE INDEX idx_trans_time ON tb_account_transaction(created_at);

-- ============================================================================
-- 3. Channel Service Tables
-- ============================================================================

-- Channel Table
CREATE TABLE IF NOT EXISTS tb_channel (
    id                  BIGSERIAL PRIMARY KEY,
    channel_code        VARCHAR(32) NOT NULL UNIQUE,
    channel_name        VARCHAR(128) NOT NULL,
    channel_type        VARCHAR(20) NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    priority            INTEGER NOT NULL DEFAULT 0,
    weight              INTEGER NOT NULL DEFAULT 100,

    cost_price          DECIMAL(10,2) NOT NULL,
    sell_price          DECIMAL(10,2) NOT NULL,
    min_face_value      DECIMAL(10,2),
    max_face_value      DECIMAL(10,2),

    supported_operators VARCHAR(100),
    daily_limit         INTEGER,
    monthly_limit       INTEGER,

    timeout_seconds     INTEGER DEFAULT 30,
    retry_supported     CHAR(1) DEFAULT '1',
    callback_url        VARCHAR(512),

    config_data         JSONB,

    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version             INTEGER NOT NULL DEFAULT 0,
    is_deleted          CHAR(1) NOT NULL DEFAULT '0'
);

COMMENT ON TABLE tb_channel IS 'Channel information table';

CREATE INDEX idx_channel_status ON tb_channel(status);
CREATE INDEX idx_channel_type ON tb_channel(channel_type);

-- Channel Health Statistics Table
CREATE TABLE IF NOT EXISTS tb_channel_stats (
    id                  BIGSERIAL PRIMARY KEY,
    channel_id          BIGINT NOT NULL,
    stat_date           DATE NOT NULL,

    total_count         INTEGER NOT NULL DEFAULT 0,
    success_count       INTEGER NOT NULL DEFAULT 0,
    fail_count          INTEGER NOT NULL DEFAULT 0,

    total_amount        DECIMAL(15,2) NOT NULL DEFAULT 0,
    avg_response_time   INTEGER,

    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_channel_stat_date UNIQUE (channel_id, stat_date)
);

CREATE INDEX idx_channel_stats_date ON tb_channel_stats(stat_date);

-- ============================================================================
-- 4. Order Service Tables
-- ============================================================================

-- Order Table (Partitioned by created_at)
CREATE TABLE IF NOT EXISTS tb_order (
    id                  BIGSERIAL PRIMARY KEY,
    order_no            VARCHAR(32) NOT NULL,
    merchant_order_no   VARCHAR(64) NOT NULL,
    merchant_id         BIGINT NOT NULL,
    channel_id          BIGINT,
    channel_code        VARCHAR(32),

    phone_number        VARCHAR(20) NOT NULL,
    face_value          DECIMAL(10,2) NOT NULL,
    sell_amount         DECIMAL(10,2) NOT NULL,
    cost_amount         DECIMAL(10,2),

    status              VARCHAR(20) NOT NULL,
    error_code          VARCHAR(32),
    error_message       VARCHAR(512),

    channel_order_no    VARCHAR(64),
    idempotent_key      VARCHAR(128) NOT NULL,

    request_ip          VARCHAR(64),
    callback_url        VARCHAR(512),

    freeze_no           VARCHAR(32),
    transaction_no      VARCHAR(32),

    complete_time       TIMESTAMP(6),
    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version             INTEGER NOT NULL DEFAULT 0,
    is_deleted          CHAR(1) NOT NULL DEFAULT '0',

    CONSTRAINT uk_order_merchant_no UNIQUE (merchant_id, merchant_order_no),
    CONSTRAINT uk_order_no UNIQUE (order_no)
);

COMMENT ON TABLE tb_order IS 'Order main table';
COMMENT ON COLUMN tb_order.status IS 'CREATED/PENDING/PROCESSING/SUCCESS/FAILED/TIMEOUT/CANCELLED';

CREATE INDEX idx_order_merchant_id ON tb_order(merchant_id);
CREATE INDEX idx_order_status ON tb_order(status);
CREATE INDEX idx_order_created_at ON tb_order(created_at);
CREATE INDEX idx_order_phone ON tb_order(phone_number);
CREATE INDEX idx_order_channel_id ON tb_order(channel_id);
CREATE INDEX idx_order_idempotent ON tb_order(idempotent_key);

-- Order Status Log Table
CREATE TABLE IF NOT EXISTS tb_order_status_log (
    id              BIGSERIAL PRIMARY KEY,
    order_id        BIGINT NOT NULL,
    order_no        VARCHAR(32) NOT NULL,
    from_status     VARCHAR(20) NOT NULL,
    to_status       VARCHAR(20) NOT NULL,
    operator        VARCHAR(64),
    remark          VARCHAR(512),
    change_time     TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    client_ip       VARCHAR(64),
    user_agent      VARCHAR(512),

    CONSTRAINT uk_log_order_time UNIQUE (order_id, change_time)
);

COMMENT ON TABLE tb_order_status_log IS 'Order status change audit log';

CREATE INDEX idx_status_log_order ON tb_order_status_log(order_id);
CREATE INDEX idx_status_log_no ON tb_order_status_log(order_no);
CREATE INDEX idx_status_log_time ON tb_order_status_log(change_time);

-- ============================================================================
-- 5. Callback Service Tables
-- ============================================================================

-- Callback Task Table
CREATE TABLE IF NOT EXISTS tb_callback_task (
    id                  BIGSERIAL PRIMARY KEY,
    task_no             VARCHAR(32) NOT NULL UNIQUE,
    order_id            BIGINT NOT NULL,
    order_no            VARCHAR(32) NOT NULL,
    merchant_id         BIGINT NOT NULL,
    merchant_order_no   VARCHAR(64) NOT NULL,

    notify_url          VARCHAR(512) NOT NULL,
    callback_method     VARCHAR(10) NOT NULL DEFAULT 'POST',
    callback_content    JSONB NOT NULL,

    callback_status     VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    retry_count         INTEGER NOT NULL DEFAULT 0,
    max_retry           INTEGER NOT NULL DEFAULT 5,
    next_retry_time     TIMESTAMP(6),

    last_response_code  INTEGER,
    last_response_body  TEXT,
    last_error          VARCHAR(512),

    priority            INTEGER NOT NULL DEFAULT 5,

    dead_letter         CHAR(1) NOT NULL DEFAULT '0',
    dead_letter_time    TIMESTAMP(6),
    handled             CHAR(1) NOT NULL DEFAULT '0',

    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at        TIMESTAMP(6),

    version             INTEGER NOT NULL DEFAULT 0,

    CONSTRAINT uk_callback_order UNIQUE (order_id)
);

COMMENT ON TABLE tb_callback_task IS 'Callback task for merchant notification';

CREATE INDEX idx_callback_status ON tb_callback_task(callback_status);
CREATE INDEX idx_callback_next_retry ON tb_callback_task(next_retry_time);
CREATE INDEX idx_callback_merchant ON tb_callback_task(merchant_id);
CREATE INDEX idx_callback_priority ON tb_callback_task(priority, next_retry_time);
CREATE INDEX idx_callback_dead ON tb_callback_task(dead_letter, handled);

-- ============================================================================
-- 6. Reconciliation Tables
-- ============================================================================

-- Reconciliation Summary Table
CREATE TABLE IF NOT EXISTS tb_reconcile (
    id                  BIGSERIAL PRIMARY KEY,
    reconcile_date      DATE NOT NULL,
    channel_code        VARCHAR(32) NOT NULL,

    total_count         INTEGER NOT NULL DEFAULT 0,
    success_count       INTEGER NOT NULL DEFAULT 0,
    fail_count          INTEGER NOT NULL DEFAULT 0,

    total_amount        DECIMAL(15,2) NOT NULL DEFAULT 0,
    cost_amount         DECIMAL(15,2) NOT NULL DEFAULT 0,
    profit_amount       DECIMAL(15,2) NOT NULL DEFAULT 0,

    status              VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    file_path           VARCHAR(512),
    error_message       TEXT,

    started_at          TIMESTAMP(6),
    completed_at        TIMESTAMP(6),
    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version             INTEGER NOT NULL DEFAULT 0,

    CONSTRAINT uk_reconcile_date_channel UNIQUE (reconcile_date, channel_code)
);

COMMENT ON TABLE tb_reconcile IS 'Daily reconciliation summary';

CREATE INDEX idx_reconcile_date ON tb_reconcile(reconcile_date);
CREATE INDEX idx_reconcile_status ON tb_reconcile(status);

-- Reconciliation Detail Table
CREATE TABLE IF NOT EXISTS tb_reconcile_detail (
    id                  BIGSERIAL PRIMARY KEY,
    reconcile_id        BIGINT NOT NULL,
    order_no            VARCHAR(32) NOT NULL,
    channel_order_no    VARCHAR(64),

    amount              DECIMAL(10,2) NOT NULL,
    platform_status     VARCHAR(20),
    channel_status      VARCHAR(20),

    is_matched          CHAR(1) NOT NULL,
    diff_type           VARCHAR(20),

    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE tb_reconcile_detail IS 'Reconciliation detail records';

CREATE INDEX idx_reconcile_detail_rid ON tb_reconcile_detail(reconcile_id);
CREATE INDEX idx_reconcile_detail_order ON tb_reconcile_detail(order_no);

-- ============================================================================
-- 7. Distributed Lock Table
-- ============================================================================

CREATE TABLE IF NOT EXISTS tb_distributed_lock (
    lock_key            VARCHAR(128) PRIMARY KEY,
    holder_id           VARCHAR(64),
    expire_time         TIMESTAMP(6),
    created_at          TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE tb_distributed_lock IS 'Database-based distributed lock';

-- ============================================================================
-- 8. Initial Data
-- ============================================================================

-- Insert default test merchant (password: test123, apikey: test_api_key_xxx)
-- Note: In production, use proper key generation
INSERT INTO tb_merchant (merchant_code, merchant_name, contact_name, contact_phone, api_key, secret_key, status, rate_limit)
VALUES ('TEST001', 'Test Merchant', 'Test User', '13800138000', 'test_api_key_001', 'test_secret_key_001_do_not_use_in_production', 'ACTIVE', 100)
ON CONFLICT (merchant_code) DO NOTHING;

-- Insert default channels
INSERT INTO tb_channel (channel_code, channel_name, channel_type, status, priority, weight, cost_price, sell_price, supported_operators)
VALUES
    ('CHANNEL_A', 'Channel A - Primary', 'RECHARGE', 'ACTIVE', 1, 100, 48.50, 50.00, 'MOBILE,UNICOM,TELECOM'),
    ('CHANNEL_B', 'Channel B - Backup', 'RECHARGE', 'ACTIVE', 2, 80, 47.80, 50.00, 'MOBILE,UNICOM')
ON CONFLICT (channel_code) DO NOTHING;

-- ============================================================================
-- 9. Create Views for Common Queries
-- ============================================================================

-- Active channel view with health stats
CREATE OR REPLACE VIEW v_active_channel AS
SELECT
    c.id,
    c.channel_code,
    c.channel_name,
    c.channel_type,
    c.priority,
    c.weight,
    c.cost_price,
    c.sell_price,
    c.supported_operators,
    COALESCE(s.success_count, 0) as today_success,
    COALESCE(s.total_count, 0) as today_total,
    CASE
        WHEN s.total_count > 0 THEN ROUND(s.success_count::DECIMAL / s.total_count * 100, 2)
        ELSE 100
    END as success_rate,
    s.avg_response_time
FROM tb_channel c
LEFT JOIN tb_channel_stats s ON c.id = s.channel_id AND s.stat_date = CURRENT_DATE
WHERE c.status = 'ACTIVE' AND c.is_deleted = '0';

-- Order summary view
CREATE OR REPLACE VIEW v_order_summary AS
SELECT
    DATE(created_at) as order_date,
    merchant_id,
    status,
    COUNT(*) as order_count,
    SUM(sell_amount) as total_amount
FROM tb_order
WHERE is_deleted = '0'
GROUP BY DATE(created_at), merchant_id, status;

-- ============================================================================
-- 10. Functions and Procedures
-- ============================================================================

-- Function to generate order number
CREATE OR REPLACE FUNCTION generate_order_no(prefix VARCHAR DEFAULT 'TF')
RETURNS VARCHAR AS $$
DECLARE
    ts VARCHAR;
    seq_val INTEGER;
    result VARCHAR;
BEGIN
    ts := TO_CHAR(NOW(), 'YYYYMMDDHH24MISS');
    seq_val := nextval('order_seq') % 10000;
    result := prefix || ts || LPAD(seq_val::TEXT, 4, '0');
    RETURN result;
END;
$$ LANGUAGE plpgsql;

-- Create sequence for order number generation
CREATE SEQUENCE IF NOT EXISTS order_seq START WITH 1 INCREMENT BY 1;

-- Function to update timestamp
CREATE OR REPLACE FUNCTION update_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    NEW.version = OLD.version + 1;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create triggers for version control
CREATE OR REPLACE TRIGGER trigger_merchant_version
BEFORE UPDATE ON tb_merchant
FOR EACH ROW EXECUTE FUNCTION update_timestamp();

CREATE OR REPLACE TRIGGER trigger_channel_version
BEFORE UPDATE ON tb_channel
FOR EACH ROW EXECUTE FUNCTION update_timestamp();

CREATE OR REPLACE TRIGGER trigger_order_version
BEFORE UPDATE ON tb_order
FOR EACH ROW EXECUTE FUNCTION update_timestamp();

-- ============================================================================
-- End of Script
-- ============================================================================
