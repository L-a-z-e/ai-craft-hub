-- ============================================================
-- V34: VARCHAR 크기 조정 + 인덱스 정리
-- Phase R1 (F9: VARCHAR 길이 근거 확보, 인덱스 중복 제거)
-- ============================================================

-- users
ALTER TABLE users ALTER COLUMN email TYPE VARCHAR(254);             -- RFC 5321 최대
ALTER TABLE users ALTER COLUMN nickname TYPE VARCHAR(30);           -- 도메인 규칙 2~20 + 여유
ALTER TABLE users ALTER COLUMN provider_id TYPE VARCHAR(100);       -- 카카오 숫자열, 구글 21자

-- UNIQUE가 있으면 별도 인덱스 불필요 — 중복 제거
DROP INDEX IF EXISTS idx_users_email;       -- users.email UNIQUE가 이미 인덱스 생성
DROP INDEX IF EXISTS idx_users_nickname;    -- users.nickname UNIQUE가 이미 인덱스 생성

-- 카디널리티 낮은 단독 인덱스 제거
DROP INDEX IF EXISTS idx_users_role;        -- role 3값 (USER/CREATOR/ADMIN)
DROP INDEX IF EXISTS idx_users_tier;        -- tier 2값 (FREE/PRO)

-- categories.slug UNIQUE가 이미 인덱스이므로 별도 인덱스 불필요
DROP INDEX IF EXISTS idx_categories_slug;

-- skills
ALTER TABLE skills ALTER COLUMN description TYPE VARCHAR(2000);
ALTER TABLE skills ALTER COLUMN status TYPE VARCHAR(15);
ALTER TABLE skills ALTER COLUMN license TYPE VARCHAR(25);
ALTER TABLE skills ALTER COLUMN version TYPE VARCHAR(15);

-- skill_versions
ALTER TABLE skill_versions ALTER COLUMN version TYPE VARCHAR(15);

-- skill_usage_logs
ALTER TABLE skill_usage_logs ALTER COLUMN action TYPE VARCHAR(10);

-- skill_reports
ALTER TABLE skill_reports ALTER COLUMN description TYPE VARCHAR(2000);

-- harnesses
ALTER TABLE harnesses ALTER COLUMN description TYPE VARCHAR(2000);

-- experiments
ALTER TABLE experiments ALTER COLUMN description TYPE VARCHAR(2000);

-- device_tokens
ALTER TABLE device_tokens ALTER COLUMN token TYPE VARCHAR(300);

-- subscriptions
ALTER TABLE subscriptions ALTER COLUMN billing_key TYPE VARCHAR(200);
