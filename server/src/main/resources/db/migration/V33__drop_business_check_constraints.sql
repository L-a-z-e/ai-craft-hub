-- ============================================================
-- V33: 비즈니스 CHECK 제약조건 제거
-- Phase R1 (DB 설계 4대 원칙 - CHECK 정리)
-- 비즈니스 Enum은 앱 레벨에서만 제어. 물리적 CHECK만 유지.
-- ============================================================

-- skills
ALTER TABLE skills DROP CONSTRAINT IF EXISTS ck_skills_status;
ALTER TABLE skills DROP CONSTRAINT IF EXISTS ck_skills_license;

-- skill_components
ALTER TABLE skill_components DROP CONSTRAINT IF EXISTS ck_skill_components_type;

-- skill_usage_logs
ALTER TABLE skill_usage_logs DROP CONSTRAINT IF EXISTS ck_usage_action;

-- skill_reports
ALTER TABLE skill_reports DROP CONSTRAINT IF EXISTS ck_report_reason;
ALTER TABLE skill_reports DROP CONSTRAINT IF EXISTS ck_report_status;

-- transactions
ALTER TABLE transactions DROP CONSTRAINT IF EXISTS ck_transactions_status;
-- 유지: ck_transactions_amount (amount > 0) — 물리적 제약

-- payment_records
ALTER TABLE payment_records DROP CONSTRAINT IF EXISTS ck_payment_records_pg_provider;

-- settlements
ALTER TABLE settlements DROP CONSTRAINT IF EXISTS ck_settlements_status;
-- 유지: ck_settlements_amounts — 물리적/수학적 제약

-- notifications
ALTER TABLE notifications DROP CONSTRAINT IF EXISTS ck_notifications_type;

-- users
ALTER TABLE users DROP CONSTRAINT IF EXISTS ck_users_role;
ALTER TABLE users DROP CONSTRAINT IF EXISTS ck_users_tier;

-- subscriptions
ALTER TABLE subscriptions DROP CONSTRAINT IF EXISTS ck_subscriptions_status;

-- subscription_payment_logs
ALTER TABLE subscription_payment_logs DROP CONSTRAINT IF EXISTS ck_sub_payment_status;

-- harnesses
ALTER TABLE harnesses DROP CONSTRAINT IF EXISTS ck_harnesses_status;

-- experiments
ALTER TABLE experiments DROP CONSTRAINT IF EXISTS ck_experiments_status;

-- experiment_variants
ALTER TABLE experiment_variants DROP CONSTRAINT IF EXISTS ck_experiment_variants_label;
-- 유지: ck_experiment_variants_traffic (0~100) — 물리적 제약

-- device_tokens
ALTER TABLE device_tokens DROP CONSTRAINT IF EXISTS ck_device_tokens_platform;

-- ============================================================
-- 유지된 물리적 CHECK 목록:
-- ck_transactions_amount (amount > 0) — transactions
-- ck_review_rating (1~5) — skill_reviews
-- ck_settlements_amounts (net = sell - fee, amounts >= 0) — settlements
-- ck_follows_no_self (follower != following) — follows
-- ck_experiment_variants_traffic (0~100) — experiment_variants
-- ============================================================
