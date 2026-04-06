-- PG 결제 기록 (TossPayments 응답 원본 보존)
CREATE TABLE payment_records (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_id  UUID NOT NULL REFERENCES transactions(id),
    payment_key     VARCHAR(200) NOT NULL UNIQUE,
    pg_provider     VARCHAR(30) NOT NULL DEFAULT 'TOSS',
    method          VARCHAR(30),
    raw_response    JSONB,
    confirmed_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_payment_records_pg_provider CHECK (pg_provider IN ('TOSS'))
);

CREATE INDEX idx_payment_records_transaction ON payment_records(transaction_id);
