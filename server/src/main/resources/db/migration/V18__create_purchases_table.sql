-- 구매 내역 (접근 권한 관리)
CREATE TABLE purchases (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    buyer_id        UUID NOT NULL REFERENCES users(id),
    skill_id        UUID NOT NULL REFERENCES skills(id),
    transaction_id  UUID NOT NULL REFERENCES transactions(id),
    purchased_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_purchases_buyer_skill UNIQUE (buyer_id, skill_id)
);

CREATE INDEX idx_purchases_buyer ON purchases(buyer_id, purchased_at DESC);
CREATE INDEX idx_purchases_skill ON purchases(skill_id);
