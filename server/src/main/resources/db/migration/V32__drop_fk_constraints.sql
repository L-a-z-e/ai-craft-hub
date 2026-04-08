-- ============================================================
-- V32: FK 제약조건 전체 제거
-- Phase R1 (DB 설계 4대 원칙 - FK 제거)
-- 앱 레벨 검증 + 고아 탐지 배치로 전환
-- ============================================================

-- refresh_token_logs
ALTER TABLE refresh_token_logs DROP CONSTRAINT IF EXISTS refresh_token_logs_user_id_fkey;

-- skills
ALTER TABLE skills DROP CONSTRAINT IF EXISTS skills_author_id_fkey;
ALTER TABLE skills DROP CONSTRAINT IF EXISTS skills_category_id_fkey;

-- skill_versions
ALTER TABLE skill_versions DROP CONSTRAINT IF EXISTS skill_versions_skill_id_fkey;

-- skill_components
ALTER TABLE skill_components DROP CONSTRAINT IF EXISTS skill_components_skill_id_fkey;

-- skill_tags
ALTER TABLE skill_tags DROP CONSTRAINT IF EXISTS skill_tags_skill_id_fkey;

-- skill_reviews
ALTER TABLE skill_reviews DROP CONSTRAINT IF EXISTS skill_reviews_skill_id_fkey;
ALTER TABLE skill_reviews DROP CONSTRAINT IF EXISTS skill_reviews_reviewer_id_fkey;

-- skill_usage_logs
ALTER TABLE skill_usage_logs DROP CONSTRAINT IF EXISTS skill_usage_logs_skill_id_fkey;
ALTER TABLE skill_usage_logs DROP CONSTRAINT IF EXISTS skill_usage_logs_user_id_fkey;

-- skill_reports
ALTER TABLE skill_reports DROP CONSTRAINT IF EXISTS skill_reports_reporter_id_fkey;
ALTER TABLE skill_reports DROP CONSTRAINT IF EXISTS skill_reports_skill_id_fkey;

-- categories (self-reference)
ALTER TABLE categories DROP CONSTRAINT IF EXISTS categories_parent_id_fkey;

-- transactions
ALTER TABLE transactions DROP CONSTRAINT IF EXISTS transactions_buyer_id_fkey;
ALTER TABLE transactions DROP CONSTRAINT IF EXISTS transactions_skill_id_fkey;

-- payment_records
ALTER TABLE payment_records DROP CONSTRAINT IF EXISTS payment_records_transaction_id_fkey;

-- purchases
ALTER TABLE purchases DROP CONSTRAINT IF EXISTS purchases_buyer_id_fkey;
ALTER TABLE purchases DROP CONSTRAINT IF EXISTS purchases_skill_id_fkey;
ALTER TABLE purchases DROP CONSTRAINT IF EXISTS purchases_transaction_id_fkey;

-- settlements
ALTER TABLE settlements DROP CONSTRAINT IF EXISTS settlements_seller_id_fkey;
ALTER TABLE settlements DROP CONSTRAINT IF EXISTS settlements_transaction_id_fkey;

-- notifications
ALTER TABLE notifications DROP CONSTRAINT IF EXISTS notifications_user_id_fkey;

-- subscriptions
ALTER TABLE subscriptions DROP CONSTRAINT IF EXISTS subscriptions_user_id_fkey;

-- subscription_payment_logs
ALTER TABLE subscription_payment_logs DROP CONSTRAINT IF EXISTS subscription_payment_logs_subscription_id_fkey;

-- follows
ALTER TABLE follows DROP CONSTRAINT IF EXISTS follows_follower_id_fkey;
ALTER TABLE follows DROP CONSTRAINT IF EXISTS follows_following_id_fkey;

-- discussions
ALTER TABLE discussions DROP CONSTRAINT IF EXISTS discussions_skill_id_fkey;
ALTER TABLE discussions DROP CONSTRAINT IF EXISTS discussions_author_id_fkey;
ALTER TABLE discussions DROP CONSTRAINT IF EXISTS discussions_parent_id_fkey;

-- harnesses
ALTER TABLE harnesses DROP CONSTRAINT IF EXISTS harnesses_creator_id_fkey;

-- harness_skills
ALTER TABLE harness_skills DROP CONSTRAINT IF EXISTS harness_skills_harness_id_fkey;
ALTER TABLE harness_skills DROP CONSTRAINT IF EXISTS harness_skills_skill_id_fkey;

-- experiments
ALTER TABLE experiments DROP CONSTRAINT IF EXISTS experiments_creator_id_fkey;

-- experiment_variants
ALTER TABLE experiment_variants DROP CONSTRAINT IF EXISTS experiment_variants_experiment_id_fkey;
ALTER TABLE experiment_variants DROP CONSTRAINT IF EXISTS experiment_variants_skill_id_fkey;

-- experiment_impressions
ALTER TABLE experiment_impressions DROP CONSTRAINT IF EXISTS experiment_impressions_experiment_id_fkey;
ALTER TABLE experiment_impressions DROP CONSTRAINT IF EXISTS experiment_impressions_variant_id_fkey;
ALTER TABLE experiment_impressions DROP CONSTRAINT IF EXISTS experiment_impressions_user_id_fkey;

-- device_tokens
ALTER TABLE device_tokens DROP CONSTRAINT IF EXISTS device_tokens_user_id_fkey;
