CREATE UNIQUE INDEX unique_active_subscription ON subscriptions (usuario_id) WHERE status = 'ATIVA';
