CREATE INDEX idx_subscriptions_renewal ON subscriptions (data_expiracao, status, auto_renew);

CREATE INDEX idx_payment_transactions_subscription_id ON payment_transactions (subscription_id);
CREATE INDEX idx_payment_pending_queue ON payment_transactions (data_inicio) WHERE status = 'CREATED';
