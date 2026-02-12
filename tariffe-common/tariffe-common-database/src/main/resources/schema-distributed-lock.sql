-- Distributed Lock Table for database-based distributed locking
-- Run this script to create the lock table

CREATE TABLE IF NOT EXISTS tb_distributed_lock (
    lock_key VARCHAR(128) PRIMARY KEY,
    holder_id VARCHAR(64),
    expire_time TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create index on expire_time for efficient cleanup queries
CREATE INDEX IF NOT EXISTS idx_distributed_lock_expire_time ON tb_distributed_lock(expire_time);

-- Optional: Create a function to clean up expired locks
CREATE OR REPLACE FUNCTION cleanup_expired_locks()
RETURNS void AS $$
BEGIN
    DELETE FROM tb_distributed_lock WHERE expire_time < CURRENT_TIMESTAMP;
END;
$$ LANGUAGE plpgsql;

-- Optional: Create a cron job to periodically clean up expired locks
-- You can use pg_cron extension if available:
-- SELECT cron.schedule('cleanup_locks', '*/5 * * * *', 'SELECT cleanup_expired_locks()');
