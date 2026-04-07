-- UNIQUE(user_id)를 partial unique index로 변경하여 재구독 허용
ALTER TABLE subscriptions DROP CONSTRAINT uq_subscriptions_user;

CREATE UNIQUE INDEX uq_subscriptions_user_active ON subscriptions(user_id) WHERE status IN ('ACTIVE', 'PAST_DUE');
