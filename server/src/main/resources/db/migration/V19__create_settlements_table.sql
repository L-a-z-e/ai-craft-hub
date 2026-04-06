-- 정산 기록
CREATE TABLE settlements (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    seller_id       UUID NOT NULL REFERENCES users(id),
    transaction_id  UUID NOT NULL REFERENCES transactions(id),
    gross_amount    NUMERIC(12,2) NOT NULL,
    fee_amount      NUMERIC(12,2) NOT NULL DEFAULT 0,
    net_amount      NUMERIC(12,2) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    settled_at      TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_settlements_status CHECK (status IN (
        'PENDING', 'PROCESSING', 'COMPLETED', 'FAILED'
    )),
    CONSTRAINT ck_settlements_amounts CHECK (
        gross_amount > 0 AND fee_amount >= 0 AND net_amount >= 0
    )
);

CREATE INDEX idx_settlements_seller ON settlements(seller_id, created_at DESC);
CREATE INDEX idx_settlements_status ON settlements(status);
