-- 이메일 인증 필드 추가
ALTER TABLE users ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE users ADD COLUMN email_verify_token VARCHAR(64);
ALTER TABLE users ADD COLUMN email_verify_expires_at TIMESTAMPTZ;

-- 토큰 조회 최적화 (non-null만)
CREATE INDEX idx_users_verify_token ON users(email_verify_token) WHERE email_verify_token IS NOT NULL;
