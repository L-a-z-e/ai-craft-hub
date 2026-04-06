-- 알림 테이블
CREATE TABLE notifications (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL REFERENCES users(id),
    type            VARCHAR(30) NOT NULL,
    title           VARCHAR(200) NOT NULL,
    message         TEXT NOT NULL,
    reference_id    UUID,
    reference_type  VARCHAR(30),
    is_read         BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_notifications_type CHECK (type IN (
        'PURCHASE_COMPLETE', 'REVIEW_RECEIVED', 'SETTLEMENT_COMPLETE',
        'EMAIL_VERIFICATION', 'SYSTEM'
    ))
);

-- 미읽음 조회 최적화 (user_id + is_read + created_at DESC)
CREATE INDEX idx_notifications_user_unread ON notifications(user_id, is_read, created_at DESC);

-- 전체 알림 목록 조회 최적화
CREATE INDEX idx_notifications_user_created ON notifications(user_id, created_at DESC);
