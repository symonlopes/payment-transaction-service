ALTER TABLE payment_transactions ADD COLUMN created_at TIMESTAMP;

UPDATE payment_transactions SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL;
