CREATE TABLE refresh_token_logs (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID NOT NULL REFERENCES users(id),
    token_jti   VARCHAR(255) NOT NULL,
    family_id   VARCHAR(255) NOT NULL,
    action      VARCHAR(20) NOT NULL,
    ip_address  VARCHAR(45),
    user_agent  TEXT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_refresh_token_logs_user ON refresh_token_logs(user_id);
CREATE INDEX idx_refresh_token_logs_jti ON refresh_token_logs(token_jti);
CREATE INDEX idx_refresh_token_logs_family ON refresh_token_logs(family_id);
