-- 결제 트랜잭션 테이블
CREATE TABLE transactions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    buyer_id        UUID NOT NULL REFERENCES users(id),
    skill_id        UUID NOT NULL REFERENCES skills(id),
    order_id        VARCHAR(64) NOT NULL UNIQUE,
    amount          NUMERIC(12,2) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_transactions_status CHECK (status IN (
        'PENDING', 'CONFIRMED', 'FAILED', 'CANCELLED', 'REFUNDED'
    )),
    CONSTRAINT ck_transactions_amount CHECK (amount > 0)
);

CREATE INDEX idx_transactions_buyer ON transactions(buyer_id, created_at DESC);
CREATE INDEX idx_transactions_skill ON transactions(skill_id);
CREATE INDEX idx_transactions_status ON transactions(status);
