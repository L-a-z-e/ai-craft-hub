-- ============================================================
-- V41: 기타 테이블 재설계
-- Phase R1 (F17, F18, F19)
--
-- follows/harness_skills → 복합 PK
-- discussions → depth + soft delete
-- notifications → action_url + read_at (파티셔닝은 별도)
-- subscriptions → 토스 종속 제거
-- experiments → result_summary
-- skill_usage_logs → ip_address 추가
-- ============================================================

-- ────────────────────────────────────────────────
-- 1. follows → 복합 PK 전환
-- ────────────────────────────────────────────────
-- 현재: id BIGSERIAL PK + UNIQUE(follower_id, following_id)
-- 목표: (follower_id, following_id) 복합 PK, 대리키 제거

-- 기존 PK/UNIQUE 제거
ALTER TABLE follows DROP CONSTRAINT IF EXISTS follows_pkey;
ALTER TABLE follows DROP CONSTRAINT IF EXISTS uq_follows_pair;

-- 대리키 제거
ALTER TABLE follows DROP COLUMN id;

-- 복합 PK 설정
ALTER TABLE follows ADD PRIMARY KEY (follower_id, following_id);

-- ────────────────────────────────────────────────
-- 2. harness_skills → 복합 PK 전환
-- ────────────────────────────────────────────────
-- 현재: id BIGSERIAL PK + UNIQUE(harness_id, skill_id)
-- 목표: (harness_id, skill_id) 복합 PK, 대리키 제거

ALTER TABLE harness_skills DROP CONSTRAINT IF EXISTS harness_skills_pkey;
ALTER TABLE harness_skills DROP CONSTRAINT IF EXISTS uq_harness_skills_pair;

ALTER TABLE harness_skills DROP COLUMN id;

ALTER TABLE harness_skills ADD PRIMARY KEY (harness_id, skill_id);

-- order_index 타입 변경: INT → SMALLINT
ALTER TABLE harness_skills ALTER COLUMN order_index TYPE SMALLINT;

-- ────────────────────────────────────────────────
-- 3. discussions → depth + soft delete
-- ────────────────────────────────────────────────
-- depth 추가
ALTER TABLE discussions ADD COLUMN depth SMALLINT NOT NULL DEFAULT 0;
-- 기존 데이터: parent_id가 NULL이면 root(0), NOT NULL이면 reply(1)
UPDATE discussions SET depth = 1 WHERE parent_id IS NOT NULL;
-- 더 깊은 대댓글은 현재 없으므로 1단계까지만 설정

-- soft delete
ALTER TABLE discussions ADD COLUMN deleted_at TIMESTAMPTZ;

-- content 타입 변경
ALTER TABLE discussions ALTER COLUMN content TYPE VARCHAR(5000);

-- 인덱스 업데이트: 삭제되지 않은 root 토론만
DROP INDEX IF EXISTS idx_discussions_skill_root;
CREATE INDEX idx_discussions_skill_root ON discussions(skill_id, created_at DESC)
    WHERE parent_id IS NULL AND deleted_at IS NULL;

-- ────────────────────────────────────────────────
-- 4. notifications → action_url + read_at
-- ────────────────────────────────────────────────
-- action_url 추가
ALTER TABLE notifications ADD COLUMN action_url VARCHAR(500);

-- is_read → read_at 변환
ALTER TABLE notifications ADD COLUMN read_at TIMESTAMPTZ;
UPDATE notifications SET read_at = updated_at WHERE is_read = TRUE;
ALTER TABLE notifications DROP COLUMN is_read;

-- message 타입 변경
ALTER TABLE notifications ALTER COLUMN message TYPE VARCHAR(1000);

-- reference_id 타입 변경: UUID → VARCHAR(100)
ALTER TABLE notifications ALTER COLUMN reference_id TYPE VARCHAR(100) USING reference_id::VARCHAR;

-- 인덱스 업데이트
DROP INDEX IF EXISTS idx_notifications_user_unread;
CREATE INDEX idx_notifications_user_unread ON notifications(user_id, created_at DESC)
    WHERE read_at IS NULL;

-- ────────────────────────────────────────────────
-- 5. subscriptions → 토스 종속 제거
-- ────────────────────────────────────────────────
-- pg_provider DEFAULT 제거 (이미 V40에서 payment_orders에 적용)
-- subscriptions에도 동일 적용이 필요한지 확인
-- 현재 subscriptions에는 pg_provider 컬럼이 없음 — billing_key만 있음
-- plan → plan_type 리네이밍
ALTER TABLE subscriptions RENAME COLUMN plan TO plan_type;

-- plan_amount + currency 추가
ALTER TABLE subscriptions ADD COLUMN plan_amount NUMERIC(19,4);
ALTER TABLE subscriptions ADD COLUMN currency VARCHAR(3) DEFAULT 'KRW';

-- billing_key 길이 조정 (이미 V34에서 200으로 변경됨)

-- ────────────────────────────────────────────────
-- 6. subscription_payment_logs 보강
-- ────────────────────────────────────────────────
-- pg_provider 추가
ALTER TABLE subscription_payment_logs ADD COLUMN pg_provider VARCHAR(20);

-- amount 타입 변경
ALTER TABLE subscription_payment_logs ALTER COLUMN amount TYPE NUMERIC(19,4);

-- currency 추가
ALTER TABLE subscription_payment_logs ADD COLUMN currency VARCHAR(3) NOT NULL DEFAULT 'KRW';

-- psp_raw_data 추가
ALTER TABLE subscription_payment_logs ADD COLUMN psp_raw_data JSONB;

-- order_id → pg_order_id 리네이밍
ALTER TABLE subscription_payment_logs RENAME COLUMN order_id TO pg_order_id;

-- ────────────────────────────────────────────────
-- 7. experiments 보강
-- ────────────────────────────────────────────────
-- result_summary 추가
ALTER TABLE experiments ADD COLUMN result_summary JSONB;

-- variant_label 크기 변경: VARCHAR(1) → VARCHAR(5) (A/B/C 확장)
ALTER TABLE experiment_variants ALTER COLUMN variant_label TYPE VARCHAR(5);

-- ────────────────────────────────────────────────
-- 8. skill_usage_logs 보강
-- ────────────────────────────────────────────────
-- ip_address 추가
ALTER TABLE skill_usage_logs ADD COLUMN ip_address VARCHAR(45);
