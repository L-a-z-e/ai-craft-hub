CREATE TABLE subscription_payment_logs (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    subscription_id   UUID NOT NULL REFERENCES subscriptions(id),
    order_id          VARCHAR(64) NOT NULL UNIQUE,
    amount            NUMERIC(12,2) NOT NULL,
    status            VARCHAR(20) NOT NULL,
    payment_key       VARCHAR(200),
    failure_reason    TEXT,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_sub_payment_status CHECK (status IN ('SUCCESS', 'FAILED'))
);

CREATE INDEX idx_sub_payment_logs_subscription ON subscription_payment_logs(subscription_id, created_at DESC);
