CREATE TABLE skill_usage_logs (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    skill_id    UUID NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    user_id     UUID REFERENCES users(id),
    action      VARCHAR(20) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_usage_action CHECK (action IN ('VIEW', 'DOWNLOAD', 'FORK'))
);

CREATE INDEX idx_skill_usage_logs_skill ON skill_usage_logs (skill_id, action);
CREATE INDEX idx_skill_usage_logs_user ON skill_usage_logs (user_id) WHERE user_id IS NOT NULL;
