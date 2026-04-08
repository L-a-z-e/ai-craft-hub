-- ============================================================
-- V35: 모든 테이블 PK UUID → BIGSERIAL 전환
-- Phase R1 (DB 리팩토링 — 정수 PK 채택)
--
-- 배경:
--   - UUID PK는 인덱스 단편화가 심하고 JOIN 비용이 높음
--   - BIGSERIAL(순차 정수)로 전환하여 삽입 성능 및 인덱스 효율 개선
--   - API 노출 테이블은 public_id(UUID)를 별도 보유하여 외부 식별자 유지
--
-- 전환 전제:
--   - V32: 모든 FK 제약조건 제거 완료
--   - V33: 비즈니스 CHECK 제약조건 제거 완료
--
-- 3-Phase 구성:
--   Phase A: 모든 테이블에 BIGSERIAL(new_id) + public_id(해당 테이블) 컬럼 추가
--   Phase B: 모든 FK 컬럼을 UUID→BIGINT로 변환 (parent new_id와 JOIN)
--   Phase C: 이전 컬럼 제거 + 새 PK 설정 + 인덱스 재생성
-- ============================================================


-- ============================================================
-- Phase A: BIGSERIAL 컬럼 추가 + public_id 세팅
-- ============================================================

-- ── users (API 노출 — public_id 필요) ──
ALTER TABLE users ADD COLUMN new_id BIGSERIAL;
ALTER TABLE users ADD COLUMN public_id UUID;
UPDATE users SET public_id = id;
ALTER TABLE users ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE users ALTER COLUMN public_id SET DEFAULT gen_random_uuid();

-- ── categories (API 노출 — public_id 필요) ──
ALTER TABLE categories ADD COLUMN new_id BIGSERIAL;
ALTER TABLE categories ADD COLUMN public_id UUID;
UPDATE categories SET public_id = id;
ALTER TABLE categories ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE categories ALTER COLUMN public_id SET DEFAULT gen_random_uuid();

-- ── skills (API 노출 — public_id 필요) ──
ALTER TABLE skills ADD COLUMN new_id BIGSERIAL;
ALTER TABLE skills ADD COLUMN public_id UUID;
UPDATE skills SET public_id = id;
ALTER TABLE skills ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE skills ALTER COLUMN public_id SET DEFAULT gen_random_uuid();

-- ── skill_reviews (API 노출 — public_id 필요) ──
ALTER TABLE skill_reviews ADD COLUMN new_id BIGSERIAL;
ALTER TABLE skill_reviews ADD COLUMN public_id UUID;
UPDATE skill_reviews SET public_id = id;
ALTER TABLE skill_reviews ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE skill_reviews ALTER COLUMN public_id SET DEFAULT gen_random_uuid();

-- ── skill_reports (API 노출 — public_id 필요) ──
ALTER TABLE skill_reports ADD COLUMN new_id BIGSERIAL;
ALTER TABLE skill_reports ADD COLUMN public_id UUID;
UPDATE skill_reports SET public_id = id;
ALTER TABLE skill_reports ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE skill_reports ALTER COLUMN public_id SET DEFAULT gen_random_uuid();

-- ── transactions (API 노출 — public_id 필요) ──
ALTER TABLE transactions ADD COLUMN new_id BIGSERIAL;
ALTER TABLE transactions ADD COLUMN public_id UUID;
UPDATE transactions SET public_id = id;
ALTER TABLE transactions ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE transactions ALTER COLUMN public_id SET DEFAULT gen_random_uuid();

-- ── purchases (API 노출 — public_id 필요) ──
ALTER TABLE purchases ADD COLUMN new_id BIGSERIAL;
ALTER TABLE purchases ADD COLUMN public_id UUID;
UPDATE purchases SET public_id = id;
ALTER TABLE purchases ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE purchases ALTER COLUMN public_id SET DEFAULT gen_random_uuid();

-- ── notifications (API 노출 — public_id 필요) ──
ALTER TABLE notifications ADD COLUMN new_id BIGSERIAL;
ALTER TABLE notifications ADD COLUMN public_id UUID;
UPDATE notifications SET public_id = id;
ALTER TABLE notifications ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE notifications ALTER COLUMN public_id SET DEFAULT gen_random_uuid();

-- ── subscriptions (API 노출 — public_id 필요) ──
ALTER TABLE subscriptions ADD COLUMN new_id BIGSERIAL;
ALTER TABLE subscriptions ADD COLUMN public_id UUID;
UPDATE subscriptions SET public_id = id;
ALTER TABLE subscriptions ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE subscriptions ALTER COLUMN public_id SET DEFAULT gen_random_uuid();

-- ── discussions (API 노출 — public_id 필요) ──
ALTER TABLE discussions ADD COLUMN new_id BIGSERIAL;
ALTER TABLE discussions ADD COLUMN public_id UUID;
UPDATE discussions SET public_id = id;
ALTER TABLE discussions ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE discussions ALTER COLUMN public_id SET DEFAULT gen_random_uuid();

-- ── harnesses (API 노출 — public_id 필요) ──
ALTER TABLE harnesses ADD COLUMN new_id BIGSERIAL;
ALTER TABLE harnesses ADD COLUMN public_id UUID;
UPDATE harnesses SET public_id = id;
ALTER TABLE harnesses ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE harnesses ALTER COLUMN public_id SET DEFAULT gen_random_uuid();

-- ── experiments (API 노출 — public_id 필요) ──
ALTER TABLE experiments ADD COLUMN new_id BIGSERIAL;
ALTER TABLE experiments ADD COLUMN public_id UUID;
UPDATE experiments SET public_id = id;
ALTER TABLE experiments ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE experiments ALTER COLUMN public_id SET DEFAULT gen_random_uuid();

-- ── refresh_token_logs (내부/로그 — public_id 불필요) ──
ALTER TABLE refresh_token_logs ADD COLUMN new_id BIGSERIAL;

-- ── skill_versions (내부/로그 — public_id 불필요) ──
ALTER TABLE skill_versions ADD COLUMN new_id BIGSERIAL;

-- ── skill_components (내부/로그 — public_id 불필요) ──
ALTER TABLE skill_components ADD COLUMN new_id BIGSERIAL;

-- ── skill_usage_logs (내부/로그 — public_id 불필요) ──
ALTER TABLE skill_usage_logs ADD COLUMN new_id BIGSERIAL;

-- ── payment_records (내부/로그 — public_id 불필요) ──
ALTER TABLE payment_records ADD COLUMN new_id BIGSERIAL;

-- ── settlements (내부/로그 — public_id 불필요) ──
ALTER TABLE settlements ADD COLUMN new_id BIGSERIAL;

-- ── subscription_payment_logs (내부/로그 — public_id 불필요) ──
ALTER TABLE subscription_payment_logs ADD COLUMN new_id BIGSERIAL;

-- ── follows (내부/로그 — public_id 불필요) ──
ALTER TABLE follows ADD COLUMN new_id BIGSERIAL;

-- ── harness_skills (내부/로그 — public_id 불필요) ──
ALTER TABLE harness_skills ADD COLUMN new_id BIGSERIAL;

-- ── experiment_variants (내부/로그 — public_id 불필요) ──
ALTER TABLE experiment_variants ADD COLUMN new_id BIGSERIAL;

-- ── experiment_impressions (내부/로그 — public_id 불필요) ──
ALTER TABLE experiment_impressions ADD COLUMN new_id BIGSERIAL;

-- ── device_tokens (내부/로그 — public_id 불필요) ──
ALTER TABLE device_tokens ADD COLUMN new_id BIGSERIAL;

-- ── skill_tags: composite PK — new_id 없음, FK 컬럼(skill_id)만 변환 대상 ──
-- (Phase B에서 직접 처리)


-- ============================================================
-- Phase B: FK 컬럼을 UUID → BIGINT로 변환
-- 패턴: 신규 BIGINT 컬럼 추가 → parent.new_id와 JOIN으로 채움
-- ============================================================

-- ── refresh_token_logs.user_id → users ──
ALTER TABLE refresh_token_logs ADD COLUMN user_id_new BIGINT;
UPDATE refresh_token_logs r SET user_id_new = u.new_id FROM users u WHERE u.id = r.user_id;

-- ── skills.author_id → users (NOT NULL) ──
ALTER TABLE skills ADD COLUMN author_id_new BIGINT;
UPDATE skills s SET author_id_new = u.new_id FROM users u WHERE u.id = s.author_id;

-- ── skills.category_id → categories (NULLABLE) ──
ALTER TABLE skills ADD COLUMN category_id_new BIGINT;
UPDATE skills s SET category_id_new = c.new_id FROM categories c WHERE c.id = s.category_id;

-- ── skill_versions.skill_id → skills (NOT NULL) ──
ALTER TABLE skill_versions ADD COLUMN skill_id_new BIGINT;
UPDATE skill_versions sv SET skill_id_new = sk.new_id FROM skills sk WHERE sk.id = sv.skill_id;

-- ── skill_components.skill_id → skills (NOT NULL) ──
ALTER TABLE skill_components ADD COLUMN skill_id_new BIGINT;
UPDATE skill_components sc SET skill_id_new = sk.new_id FROM skills sk WHERE sk.id = sc.skill_id;

-- ── skill_tags.skill_id → skills (NOT NULL, composite PK 구성 컬럼) ──
ALTER TABLE skill_tags ADD COLUMN skill_id_new BIGINT;
UPDATE skill_tags st SET skill_id_new = sk.new_id FROM skills sk WHERE sk.id = st.skill_id;

-- ── skill_reviews.skill_id → skills (NOT NULL) ──
ALTER TABLE skill_reviews ADD COLUMN skill_id_new BIGINT;
UPDATE skill_reviews sr SET skill_id_new = sk.new_id FROM skills sk WHERE sk.id = sr.skill_id;

-- ── skill_reviews.reviewer_id → users (NOT NULL) ──
ALTER TABLE skill_reviews ADD COLUMN reviewer_id_new BIGINT;
UPDATE skill_reviews sr SET reviewer_id_new = u.new_id FROM users u WHERE u.id = sr.reviewer_id;

-- ── skill_usage_logs.skill_id → skills (NOT NULL) ──
ALTER TABLE skill_usage_logs ADD COLUMN skill_id_new BIGINT;
UPDATE skill_usage_logs sul SET skill_id_new = sk.new_id FROM skills sk WHERE sk.id = sul.skill_id;

-- ── skill_usage_logs.user_id → users (NULLABLE) ──
ALTER TABLE skill_usage_logs ADD COLUMN user_id_new BIGINT;
UPDATE skill_usage_logs sul SET user_id_new = u.new_id FROM users u WHERE u.id = sul.user_id;

-- ── skill_reports.reporter_id → users (NOT NULL) ──
ALTER TABLE skill_reports ADD COLUMN reporter_id_new BIGINT;
UPDATE skill_reports sr SET reporter_id_new = u.new_id FROM users u WHERE u.id = sr.reporter_id;

-- ── skill_reports.skill_id → skills (NOT NULL) ──
ALTER TABLE skill_reports ADD COLUMN skill_id_new BIGINT;
UPDATE skill_reports sr SET skill_id_new = sk.new_id FROM skills sk WHERE sk.id = sr.skill_id;

-- ── transactions.buyer_id → users (NOT NULL) ──
ALTER TABLE transactions ADD COLUMN buyer_id_new BIGINT;
UPDATE transactions t SET buyer_id_new = u.new_id FROM users u WHERE u.id = t.buyer_id;

-- ── transactions.skill_id → skills (NOT NULL) ──
ALTER TABLE transactions ADD COLUMN skill_id_new BIGINT;
UPDATE transactions t SET skill_id_new = sk.new_id FROM skills sk WHERE sk.id = t.skill_id;

-- ── payment_records.transaction_id → transactions (NOT NULL) ──
ALTER TABLE payment_records ADD COLUMN transaction_id_new BIGINT;
UPDATE payment_records pr SET transaction_id_new = t.new_id FROM transactions t WHERE t.id = pr.transaction_id;

-- ── purchases.buyer_id → users (NOT NULL) ──
ALTER TABLE purchases ADD COLUMN buyer_id_new BIGINT;
UPDATE purchases p SET buyer_id_new = u.new_id FROM users u WHERE u.id = p.buyer_id;

-- ── purchases.skill_id → skills (NOT NULL) ──
ALTER TABLE purchases ADD COLUMN skill_id_new BIGINT;
UPDATE purchases p SET skill_id_new = sk.new_id FROM skills sk WHERE sk.id = p.skill_id;

-- ── purchases.transaction_id → transactions (NOT NULL) ──
ALTER TABLE purchases ADD COLUMN transaction_id_new BIGINT;
UPDATE purchases p SET transaction_id_new = t.new_id FROM transactions t WHERE t.id = p.transaction_id;

-- ── settlements.seller_id → users (NOT NULL) ──
ALTER TABLE settlements ADD COLUMN seller_id_new BIGINT;
UPDATE settlements s SET seller_id_new = u.new_id FROM users u WHERE u.id = s.seller_id;

-- ── settlements.transaction_id → transactions (NOT NULL) ──
ALTER TABLE settlements ADD COLUMN transaction_id_new BIGINT;
UPDATE settlements s SET transaction_id_new = t.new_id FROM transactions t WHERE t.id = s.transaction_id;

-- ── notifications.user_id → users (NOT NULL) ──
--   주의: notifications.reference_id는 polymorphic UUID — 변환하지 않음
ALTER TABLE notifications ADD COLUMN user_id_new BIGINT;
UPDATE notifications n SET user_id_new = u.new_id FROM users u WHERE u.id = n.user_id;

-- ── subscriptions.user_id → users (NOT NULL) ──
ALTER TABLE subscriptions ADD COLUMN user_id_new BIGINT;
UPDATE subscriptions s SET user_id_new = u.new_id FROM users u WHERE u.id = s.user_id;

-- ── subscription_payment_logs.subscription_id → subscriptions (NOT NULL) ──
ALTER TABLE subscription_payment_logs ADD COLUMN subscription_id_new BIGINT;
UPDATE subscription_payment_logs spl SET subscription_id_new = s.new_id FROM subscriptions s WHERE s.id = spl.subscription_id;

-- ── follows.follower_id → users (NOT NULL) ──
ALTER TABLE follows ADD COLUMN follower_id_new BIGINT;
UPDATE follows f SET follower_id_new = u.new_id FROM users u WHERE u.id = f.follower_id;

-- ── follows.following_id → users (NOT NULL) ──
ALTER TABLE follows ADD COLUMN following_id_new BIGINT;
UPDATE follows f SET following_id_new = u.new_id FROM users u WHERE u.id = f.following_id;

-- ── discussions.skill_id → skills (NOT NULL) ──
ALTER TABLE discussions ADD COLUMN skill_id_new BIGINT;
UPDATE discussions d SET skill_id_new = sk.new_id FROM skills sk WHERE sk.id = d.skill_id;

-- ── discussions.author_id → users (NOT NULL) ──
ALTER TABLE discussions ADD COLUMN author_id_new BIGINT;
UPDATE discussions d SET author_id_new = u.new_id FROM users u WHERE u.id = d.author_id;

-- ── discussions.parent_id → discussions 자기참조 (NULLABLE) ──
ALTER TABLE discussions ADD COLUMN parent_id_new BIGINT;
UPDATE discussions d SET parent_id_new = p.new_id FROM discussions p WHERE p.id = d.parent_id;

-- ── categories.parent_id → categories 자기참조 (NULLABLE) ──
ALTER TABLE categories ADD COLUMN parent_id_new BIGINT;
UPDATE categories c SET parent_id_new = p.new_id FROM categories p WHERE p.id = c.parent_id;

-- ── harnesses.creator_id → users (NOT NULL) ──
ALTER TABLE harnesses ADD COLUMN creator_id_new BIGINT;
UPDATE harnesses h SET creator_id_new = u.new_id FROM users u WHERE u.id = h.creator_id;

-- ── harness_skills.harness_id → harnesses (NOT NULL) ──
ALTER TABLE harness_skills ADD COLUMN harness_id_new BIGINT;
UPDATE harness_skills hs SET harness_id_new = h.new_id FROM harnesses h WHERE h.id = hs.harness_id;

-- ── harness_skills.skill_id → skills (NOT NULL) ──
ALTER TABLE harness_skills ADD COLUMN skill_id_new BIGINT;
UPDATE harness_skills hs SET skill_id_new = sk.new_id FROM skills sk WHERE sk.id = hs.skill_id;

-- ── experiments.creator_id → users (NOT NULL) ──
ALTER TABLE experiments ADD COLUMN creator_id_new BIGINT;
UPDATE experiments e SET creator_id_new = u.new_id FROM users u WHERE u.id = e.creator_id;

-- ── experiments.winner_variant_id → experiment_variants (NULLABLE) ──
ALTER TABLE experiments ADD COLUMN winner_variant_id_new BIGINT;
UPDATE experiments e SET winner_variant_id_new = ev.new_id FROM experiment_variants ev WHERE ev.id = e.winner_variant_id AND e.winner_variant_id IS NOT NULL;

-- ── experiment_variants.experiment_id → experiments (NOT NULL) ──
ALTER TABLE experiment_variants ADD COLUMN experiment_id_new BIGINT;
UPDATE experiment_variants ev SET experiment_id_new = e.new_id FROM experiments e WHERE e.id = ev.experiment_id;

-- ── experiment_variants.skill_id → skills (NOT NULL) ──
ALTER TABLE experiment_variants ADD COLUMN skill_id_new BIGINT;
UPDATE experiment_variants ev SET skill_id_new = sk.new_id FROM skills sk WHERE sk.id = ev.skill_id;

-- ── experiment_impressions.experiment_id → experiments (NOT NULL) ──
ALTER TABLE experiment_impressions ADD COLUMN experiment_id_new BIGINT;
UPDATE experiment_impressions ei SET experiment_id_new = e.new_id FROM experiments e WHERE e.id = ei.experiment_id;

-- ── experiment_impressions.variant_id → experiment_variants (NOT NULL) ──
ALTER TABLE experiment_impressions ADD COLUMN variant_id_new BIGINT;
UPDATE experiment_impressions ei SET variant_id_new = ev.new_id FROM experiment_variants ev WHERE ev.id = ei.variant_id;

-- ── experiment_impressions.user_id → users (NOT NULL) ──
ALTER TABLE experiment_impressions ADD COLUMN user_id_new BIGINT;
UPDATE experiment_impressions ei SET user_id_new = u.new_id FROM users u WHERE u.id = ei.user_id;

-- ── device_tokens.user_id → users (NOT NULL) ──
ALTER TABLE device_tokens ADD COLUMN user_id_new BIGINT;
UPDATE device_tokens dt SET user_id_new = u.new_id FROM users u WHERE u.id = dt.user_id;


-- ============================================================
-- Phase C: 이전 컬럼 제거 + 새 PK 설정 + 제약조건/인덱스 재생성
-- ============================================================

-- ─────────────────────────────────────────────
-- users
-- ─────────────────────────────────────────────
ALTER TABLE users DROP CONSTRAINT users_pkey;
ALTER TABLE users DROP COLUMN id;
ALTER TABLE users RENAME COLUMN new_id TO id;
ALTER TABLE users ADD PRIMARY KEY (id);
ALTER TABLE users ADD CONSTRAINT uq_users_public_id UNIQUE (public_id);

-- ─────────────────────────────────────────────
-- categories
-- ─────────────────────────────────────────────
-- parent_id FK 컬럼 교체 (자기참조 — 먼저 처리)
ALTER TABLE categories DROP COLUMN parent_id;
ALTER TABLE categories RENAME COLUMN parent_id_new TO parent_id;
-- PK 교체
ALTER TABLE categories DROP CONSTRAINT categories_pkey;
ALTER TABLE categories DROP COLUMN id;
ALTER TABLE categories RENAME COLUMN new_id TO id;
ALTER TABLE categories ADD PRIMARY KEY (id);
ALTER TABLE categories ADD CONSTRAINT uq_categories_public_id UNIQUE (public_id);

-- ─────────────────────────────────────────────
-- skills
-- ─────────────────────────────────────────────
-- FK 컬럼 교체
ALTER TABLE skills DROP COLUMN author_id;
ALTER TABLE skills RENAME COLUMN author_id_new TO author_id;
ALTER TABLE skills ALTER COLUMN author_id SET NOT NULL;
ALTER TABLE skills DROP COLUMN category_id;
ALTER TABLE skills RENAME COLUMN category_id_new TO category_id;
-- PK 교체
ALTER TABLE skills DROP CONSTRAINT skills_pkey;
ALTER TABLE skills DROP COLUMN id;
ALTER TABLE skills RENAME COLUMN new_id TO id;
ALTER TABLE skills ADD PRIMARY KEY (id);
ALTER TABLE skills ADD CONSTRAINT uq_skills_public_id UNIQUE (public_id);

-- ─────────────────────────────────────────────
-- refresh_token_logs
-- ─────────────────────────────────────────────
ALTER TABLE refresh_token_logs DROP COLUMN user_id;
ALTER TABLE refresh_token_logs RENAME COLUMN user_id_new TO user_id;
ALTER TABLE refresh_token_logs ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE refresh_token_logs DROP CONSTRAINT refresh_token_logs_pkey;
ALTER TABLE refresh_token_logs DROP COLUMN id;
ALTER TABLE refresh_token_logs RENAME COLUMN new_id TO id;
ALTER TABLE refresh_token_logs ADD PRIMARY KEY (id);

-- ─────────────────────────────────────────────
-- skill_versions
-- ─────────────────────────────────────────────
ALTER TABLE skill_versions DROP COLUMN skill_id;
ALTER TABLE skill_versions RENAME COLUMN skill_id_new TO skill_id;
ALTER TABLE skill_versions ALTER COLUMN skill_id SET NOT NULL;
ALTER TABLE skill_versions DROP CONSTRAINT skill_versions_pkey;
ALTER TABLE skill_versions DROP COLUMN id;
ALTER TABLE skill_versions RENAME COLUMN new_id TO id;
ALTER TABLE skill_versions ADD PRIMARY KEY (id);

-- ─────────────────────────────────────────────
-- skill_components
-- ─────────────────────────────────────────────
ALTER TABLE skill_components DROP COLUMN skill_id;
ALTER TABLE skill_components RENAME COLUMN skill_id_new TO skill_id;
ALTER TABLE skill_components ALTER COLUMN skill_id SET NOT NULL;
ALTER TABLE skill_components DROP CONSTRAINT skill_components_pkey;
ALTER TABLE skill_components DROP COLUMN id;
ALTER TABLE skill_components RENAME COLUMN new_id TO id;
ALTER TABLE skill_components ADD PRIMARY KEY (id);

-- ─────────────────────────────────────────────
-- skill_tags (composite PK — id 없음, skill_id 컬럼만 변환)
-- ─────────────────────────────────────────────
-- composite PK 제거 → skill_id 변환 → composite PK 재생성
ALTER TABLE skill_tags DROP CONSTRAINT skill_tags_pkey;
ALTER TABLE skill_tags DROP COLUMN skill_id;
ALTER TABLE skill_tags RENAME COLUMN skill_id_new TO skill_id;
ALTER TABLE skill_tags ALTER COLUMN skill_id SET NOT NULL;
ALTER TABLE skill_tags ADD PRIMARY KEY (skill_id, tag);

-- ─────────────────────────────────────────────
-- skill_reviews
-- ─────────────────────────────────────────────
-- UNIQUE constraint 제거 (FK 컬럼 변경 후 재생성)
ALTER TABLE skill_reviews DROP CONSTRAINT IF EXISTS uq_skill_reviews_skill_reviewer;
ALTER TABLE skill_reviews DROP COLUMN skill_id;
ALTER TABLE skill_reviews RENAME COLUMN skill_id_new TO skill_id;
ALTER TABLE skill_reviews ALTER COLUMN skill_id SET NOT NULL;
ALTER TABLE skill_reviews DROP COLUMN reviewer_id;
ALTER TABLE skill_reviews RENAME COLUMN reviewer_id_new TO reviewer_id;
ALTER TABLE skill_reviews ALTER COLUMN reviewer_id SET NOT NULL;
ALTER TABLE skill_reviews DROP CONSTRAINT skill_reviews_pkey;
ALTER TABLE skill_reviews DROP COLUMN id;
ALTER TABLE skill_reviews RENAME COLUMN new_id TO id;
ALTER TABLE skill_reviews ADD PRIMARY KEY (id);
ALTER TABLE skill_reviews ADD CONSTRAINT uq_skill_reviews_skill_reviewer UNIQUE (skill_id, reviewer_id);
ALTER TABLE skill_reviews ADD CONSTRAINT uq_skill_reviews_public_id UNIQUE (public_id);

-- ─────────────────────────────────────────────
-- skill_usage_logs
-- ─────────────────────────────────────────────
ALTER TABLE skill_usage_logs DROP COLUMN skill_id;
ALTER TABLE skill_usage_logs RENAME COLUMN skill_id_new TO skill_id;
ALTER TABLE skill_usage_logs ALTER COLUMN skill_id SET NOT NULL;
ALTER TABLE skill_usage_logs DROP COLUMN user_id;
ALTER TABLE skill_usage_logs RENAME COLUMN user_id_new TO user_id;
-- user_id는 NULLABLE — SET NOT NULL 생략
ALTER TABLE skill_usage_logs DROP CONSTRAINT skill_usage_logs_pkey;
ALTER TABLE skill_usage_logs DROP COLUMN id;
ALTER TABLE skill_usage_logs RENAME COLUMN new_id TO id;
ALTER TABLE skill_usage_logs ADD PRIMARY KEY (id);

-- ─────────────────────────────────────────────
-- skill_reports
-- ─────────────────────────────────────────────
ALTER TABLE skill_reports DROP COLUMN reporter_id;
ALTER TABLE skill_reports RENAME COLUMN reporter_id_new TO reporter_id;
ALTER TABLE skill_reports ALTER COLUMN reporter_id SET NOT NULL;
ALTER TABLE skill_reports DROP COLUMN skill_id;
ALTER TABLE skill_reports RENAME COLUMN skill_id_new TO skill_id;
ALTER TABLE skill_reports ALTER COLUMN skill_id SET NOT NULL;
ALTER TABLE skill_reports DROP CONSTRAINT skill_reports_pkey;
ALTER TABLE skill_reports DROP COLUMN id;
ALTER TABLE skill_reports RENAME COLUMN new_id TO id;
ALTER TABLE skill_reports ADD PRIMARY KEY (id);
ALTER TABLE skill_reports ADD CONSTRAINT uq_skill_reports_public_id UNIQUE (public_id);

-- ─────────────────────────────────────────────
-- transactions
-- ─────────────────────────────────────────────
ALTER TABLE transactions DROP COLUMN buyer_id;
ALTER TABLE transactions RENAME COLUMN buyer_id_new TO buyer_id;
ALTER TABLE transactions ALTER COLUMN buyer_id SET NOT NULL;
ALTER TABLE transactions DROP COLUMN skill_id;
ALTER TABLE transactions RENAME COLUMN skill_id_new TO skill_id;
ALTER TABLE transactions ALTER COLUMN skill_id SET NOT NULL;
ALTER TABLE transactions DROP CONSTRAINT transactions_pkey;
ALTER TABLE transactions DROP COLUMN id;
ALTER TABLE transactions RENAME COLUMN new_id TO id;
ALTER TABLE transactions ADD PRIMARY KEY (id);
ALTER TABLE transactions ADD CONSTRAINT uq_transactions_public_id UNIQUE (public_id);

-- ─────────────────────────────────────────────
-- payment_records
-- ─────────────────────────────────────────────
ALTER TABLE payment_records DROP COLUMN transaction_id;
ALTER TABLE payment_records RENAME COLUMN transaction_id_new TO transaction_id;
ALTER TABLE payment_records ALTER COLUMN transaction_id SET NOT NULL;
ALTER TABLE payment_records DROP CONSTRAINT payment_records_pkey;
ALTER TABLE payment_records DROP COLUMN id;
ALTER TABLE payment_records RENAME COLUMN new_id TO id;
ALTER TABLE payment_records ADD PRIMARY KEY (id);

-- ─────────────────────────────────────────────
-- purchases
-- ─────────────────────────────────────────────
-- UNIQUE constraint 제거 (FK 컬럼 변경 후 재생성)
ALTER TABLE purchases DROP CONSTRAINT IF EXISTS uq_purchases_buyer_skill;
ALTER TABLE purchases DROP COLUMN buyer_id;
ALTER TABLE purchases RENAME COLUMN buyer_id_new TO buyer_id;
ALTER TABLE purchases ALTER COLUMN buyer_id SET NOT NULL;
ALTER TABLE purchases DROP COLUMN skill_id;
ALTER TABLE purchases RENAME COLUMN skill_id_new TO skill_id;
ALTER TABLE purchases ALTER COLUMN skill_id SET NOT NULL;
ALTER TABLE purchases DROP COLUMN transaction_id;
ALTER TABLE purchases RENAME COLUMN transaction_id_new TO transaction_id;
ALTER TABLE purchases ALTER COLUMN transaction_id SET NOT NULL;
ALTER TABLE purchases DROP CONSTRAINT purchases_pkey;
ALTER TABLE purchases DROP COLUMN id;
ALTER TABLE purchases RENAME COLUMN new_id TO id;
ALTER TABLE purchases ADD PRIMARY KEY (id);
ALTER TABLE purchases ADD CONSTRAINT uq_purchases_buyer_skill UNIQUE (buyer_id, skill_id);
ALTER TABLE purchases ADD CONSTRAINT uq_purchases_public_id UNIQUE (public_id);

-- ─────────────────────────────────────────────
-- settlements
-- ─────────────────────────────────────────────
ALTER TABLE settlements DROP COLUMN seller_id;
ALTER TABLE settlements RENAME COLUMN seller_id_new TO seller_id;
ALTER TABLE settlements ALTER COLUMN seller_id SET NOT NULL;
ALTER TABLE settlements DROP COLUMN transaction_id;
ALTER TABLE settlements RENAME COLUMN transaction_id_new TO transaction_id;
ALTER TABLE settlements ALTER COLUMN transaction_id SET NOT NULL;
ALTER TABLE settlements DROP CONSTRAINT settlements_pkey;
ALTER TABLE settlements DROP COLUMN id;
ALTER TABLE settlements RENAME COLUMN new_id TO id;
ALTER TABLE settlements ADD PRIMARY KEY (id);

-- ─────────────────────────────────────────────
-- notifications
-- ─────────────────────────────────────────────
-- reference_id는 polymorphic UUID — 변환하지 않고 그대로 유지
ALTER TABLE notifications DROP COLUMN user_id;
ALTER TABLE notifications RENAME COLUMN user_id_new TO user_id;
ALTER TABLE notifications ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE notifications DROP CONSTRAINT notifications_pkey;
ALTER TABLE notifications DROP COLUMN id;
ALTER TABLE notifications RENAME COLUMN new_id TO id;
ALTER TABLE notifications ADD PRIMARY KEY (id);
ALTER TABLE notifications ADD CONSTRAINT uq_notifications_public_id UNIQUE (public_id);

-- ─────────────────────────────────────────────
-- subscriptions
-- ─────────────────────────────────────────────
-- partial unique index 제거 (user_id 컬럼 변경 후 재생성)
DROP INDEX IF EXISTS uq_subscriptions_user_active;
ALTER TABLE subscriptions DROP COLUMN user_id;
ALTER TABLE subscriptions RENAME COLUMN user_id_new TO user_id;
ALTER TABLE subscriptions ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE subscriptions DROP CONSTRAINT subscriptions_pkey;
ALTER TABLE subscriptions DROP COLUMN id;
ALTER TABLE subscriptions RENAME COLUMN new_id TO id;
ALTER TABLE subscriptions ADD PRIMARY KEY (id);
ALTER TABLE subscriptions ADD CONSTRAINT uq_subscriptions_public_id UNIQUE (public_id);

-- ─────────────────────────────────────────────
-- subscription_payment_logs
-- ─────────────────────────────────────────────
ALTER TABLE subscription_payment_logs DROP COLUMN subscription_id;
ALTER TABLE subscription_payment_logs RENAME COLUMN subscription_id_new TO subscription_id;
ALTER TABLE subscription_payment_logs ALTER COLUMN subscription_id SET NOT NULL;
ALTER TABLE subscription_payment_logs DROP CONSTRAINT subscription_payment_logs_pkey;
ALTER TABLE subscription_payment_logs DROP COLUMN id;
ALTER TABLE subscription_payment_logs RENAME COLUMN new_id TO id;
ALTER TABLE subscription_payment_logs ADD PRIMARY KEY (id);

-- ─────────────────────────────────────────────
-- follows
-- ─────────────────────────────────────────────
-- UNIQUE constraint 제거 (FK 컬럼 변경 후 재생성)
ALTER TABLE follows DROP CONSTRAINT IF EXISTS uq_follows_pair;
ALTER TABLE follows DROP COLUMN follower_id;
ALTER TABLE follows RENAME COLUMN follower_id_new TO follower_id;
ALTER TABLE follows ALTER COLUMN follower_id SET NOT NULL;
ALTER TABLE follows DROP COLUMN following_id;
ALTER TABLE follows RENAME COLUMN following_id_new TO following_id;
ALTER TABLE follows ALTER COLUMN following_id SET NOT NULL;
ALTER TABLE follows DROP CONSTRAINT follows_pkey;
ALTER TABLE follows DROP COLUMN id;
ALTER TABLE follows RENAME COLUMN new_id TO id;
ALTER TABLE follows ADD PRIMARY KEY (id);
ALTER TABLE follows ADD CONSTRAINT uq_follows_pair UNIQUE (follower_id, following_id);

-- ─────────────────────────────────────────────
-- discussions
-- ─────────────────────────────────────────────
-- parent_id(자기참조 NULLABLE) 먼저 처리
ALTER TABLE discussions DROP COLUMN skill_id;
ALTER TABLE discussions RENAME COLUMN skill_id_new TO skill_id;
ALTER TABLE discussions ALTER COLUMN skill_id SET NOT NULL;
ALTER TABLE discussions DROP COLUMN author_id;
ALTER TABLE discussions RENAME COLUMN author_id_new TO author_id;
ALTER TABLE discussions ALTER COLUMN author_id SET NOT NULL;
ALTER TABLE discussions DROP COLUMN parent_id;
ALTER TABLE discussions RENAME COLUMN parent_id_new TO parent_id;
-- parent_id는 NULLABLE — SET NOT NULL 생략
ALTER TABLE discussions DROP CONSTRAINT discussions_pkey;
ALTER TABLE discussions DROP COLUMN id;
ALTER TABLE discussions RENAME COLUMN new_id TO id;
ALTER TABLE discussions ADD PRIMARY KEY (id);
ALTER TABLE discussions ADD CONSTRAINT uq_discussions_public_id UNIQUE (public_id);

-- ─────────────────────────────────────────────
-- harnesses
-- ─────────────────────────────────────────────
ALTER TABLE harnesses DROP COLUMN creator_id;
ALTER TABLE harnesses RENAME COLUMN creator_id_new TO creator_id;
ALTER TABLE harnesses ALTER COLUMN creator_id SET NOT NULL;
ALTER TABLE harnesses DROP CONSTRAINT harnesses_pkey;
ALTER TABLE harnesses DROP COLUMN id;
ALTER TABLE harnesses RENAME COLUMN new_id TO id;
ALTER TABLE harnesses ADD PRIMARY KEY (id);
ALTER TABLE harnesses ADD CONSTRAINT uq_harnesses_public_id UNIQUE (public_id);

-- ─────────────────────────────────────────────
-- harness_skills
-- ─────────────────────────────────────────────
-- UNIQUE constraint 제거 (FK 컬럼 변경 후 재생성)
ALTER TABLE harness_skills DROP CONSTRAINT IF EXISTS uq_harness_skills_pair;
ALTER TABLE harness_skills DROP COLUMN harness_id;
ALTER TABLE harness_skills RENAME COLUMN harness_id_new TO harness_id;
ALTER TABLE harness_skills ALTER COLUMN harness_id SET NOT NULL;
ALTER TABLE harness_skills DROP COLUMN skill_id;
ALTER TABLE harness_skills RENAME COLUMN skill_id_new TO skill_id;
ALTER TABLE harness_skills ALTER COLUMN skill_id SET NOT NULL;
ALTER TABLE harness_skills DROP CONSTRAINT harness_skills_pkey;
ALTER TABLE harness_skills DROP COLUMN id;
ALTER TABLE harness_skills RENAME COLUMN new_id TO id;
ALTER TABLE harness_skills ADD PRIMARY KEY (id);
ALTER TABLE harness_skills ADD CONSTRAINT uq_harness_skills_pair UNIQUE (harness_id, skill_id);

-- ─────────────────────────────────────────────
-- experiments
-- ─────────────────────────────────────────────
-- winner_variant_id는 아직 UUID 타입이지만 experiment_variants PK 전환 후에 처리
-- 순환 참조(experiments ↔ experiment_variants) 해소:
--   experiments.winner_variant_id_new 컬럼은 Phase B에서 이미 채워짐
--   PK 전환 전에 winner_variant_id 구버전 컬럼을 제거하고 새 컬럼으로 교체
ALTER TABLE experiments DROP COLUMN creator_id;
ALTER TABLE experiments RENAME COLUMN creator_id_new TO creator_id;
ALTER TABLE experiments ALTER COLUMN creator_id SET NOT NULL;
ALTER TABLE experiments DROP COLUMN winner_variant_id;
ALTER TABLE experiments RENAME COLUMN winner_variant_id_new TO winner_variant_id;
-- winner_variant_id는 NULLABLE — SET NOT NULL 생략
ALTER TABLE experiments DROP CONSTRAINT experiments_pkey;
ALTER TABLE experiments DROP COLUMN id;
ALTER TABLE experiments RENAME COLUMN new_id TO id;
ALTER TABLE experiments ADD PRIMARY KEY (id);
ALTER TABLE experiments ADD CONSTRAINT uq_experiments_public_id UNIQUE (public_id);

-- ─────────────────────────────────────────────
-- experiment_variants
-- ─────────────────────────────────────────────
-- UNIQUE constraints 제거 (FK 컬럼 변경 후 재생성)
ALTER TABLE experiment_variants DROP CONSTRAINT IF EXISTS uq_experiment_variants_label;
ALTER TABLE experiment_variants DROP CONSTRAINT IF EXISTS uq_experiment_variants_skill;
ALTER TABLE experiment_variants DROP COLUMN experiment_id;
ALTER TABLE experiment_variants RENAME COLUMN experiment_id_new TO experiment_id;
ALTER TABLE experiment_variants ALTER COLUMN experiment_id SET NOT NULL;
ALTER TABLE experiment_variants DROP COLUMN skill_id;
ALTER TABLE experiment_variants RENAME COLUMN skill_id_new TO skill_id;
ALTER TABLE experiment_variants ALTER COLUMN skill_id SET NOT NULL;
ALTER TABLE experiment_variants DROP CONSTRAINT experiment_variants_pkey;
ALTER TABLE experiment_variants DROP COLUMN id;
ALTER TABLE experiment_variants RENAME COLUMN new_id TO id;
ALTER TABLE experiment_variants ADD PRIMARY KEY (id);
ALTER TABLE experiment_variants ADD CONSTRAINT uq_experiment_variants_label UNIQUE (experiment_id, variant_label);
ALTER TABLE experiment_variants ADD CONSTRAINT uq_experiment_variants_skill UNIQUE (experiment_id, skill_id);

-- ─────────────────────────────────────────────
-- experiment_impressions
-- ─────────────────────────────────────────────
-- UNIQUE constraint 제거 (FK 컬럼 변경 후 재생성)
ALTER TABLE experiment_impressions DROP CONSTRAINT IF EXISTS uq_experiment_impressions_user;
ALTER TABLE experiment_impressions DROP COLUMN experiment_id;
ALTER TABLE experiment_impressions RENAME COLUMN experiment_id_new TO experiment_id;
ALTER TABLE experiment_impressions ALTER COLUMN experiment_id SET NOT NULL;
ALTER TABLE experiment_impressions DROP COLUMN variant_id;
ALTER TABLE experiment_impressions RENAME COLUMN variant_id_new TO variant_id;
ALTER TABLE experiment_impressions ALTER COLUMN variant_id SET NOT NULL;
ALTER TABLE experiment_impressions DROP COLUMN user_id;
ALTER TABLE experiment_impressions RENAME COLUMN user_id_new TO user_id;
ALTER TABLE experiment_impressions ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE experiment_impressions DROP CONSTRAINT experiment_impressions_pkey;
ALTER TABLE experiment_impressions DROP COLUMN id;
ALTER TABLE experiment_impressions RENAME COLUMN new_id TO id;
ALTER TABLE experiment_impressions ADD PRIMARY KEY (id);
ALTER TABLE experiment_impressions ADD CONSTRAINT uq_experiment_impressions_user UNIQUE (experiment_id, user_id);

-- ─────────────────────────────────────────────
-- device_tokens
-- ─────────────────────────────────────────────
ALTER TABLE device_tokens DROP COLUMN user_id;
ALTER TABLE device_tokens RENAME COLUMN user_id_new TO user_id;
ALTER TABLE device_tokens ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE device_tokens DROP CONSTRAINT device_tokens_pkey;
ALTER TABLE device_tokens DROP COLUMN id;
ALTER TABLE device_tokens RENAME COLUMN new_id TO id;
ALTER TABLE device_tokens ADD PRIMARY KEY (id);


-- ============================================================
-- Phase C 마지막: 인덱스 재생성
-- FK 컬럼명은 동일하게 유지되므로 DROP + 재생성
-- V34에서 이미 삭제된 인덱스: idx_users_email, idx_users_nickname,
--   idx_users_role, idx_users_tier, idx_categories_slug — 재생성 불필요
-- ============================================================

-- ── users ──
DROP INDEX IF EXISTS idx_users_provider;
CREATE INDEX idx_users_provider ON users(provider, provider_id);

-- ── categories ──
DROP INDEX IF EXISTS idx_categories_parent;
CREATE INDEX idx_categories_parent ON categories(parent_id);

-- ── skills ──
DROP INDEX IF EXISTS idx_skills_author;
DROP INDEX IF EXISTS idx_skills_category;
DROP INDEX IF EXISTS idx_skills_status;
DROP INDEX IF EXISTS idx_skills_created_at;
DROP INDEX IF EXISTS idx_skills_status_created;
CREATE INDEX idx_skills_author ON skills(author_id);
CREATE INDEX idx_skills_category ON skills(category_id);
CREATE INDEX idx_skills_status ON skills(status);
CREATE INDEX idx_skills_created_at ON skills(created_at DESC);
CREATE INDEX idx_skills_status_created ON skills(status, created_at DESC);

-- ── refresh_token_logs ──
DROP INDEX IF EXISTS idx_refresh_token_logs_user;
DROP INDEX IF EXISTS idx_refresh_token_logs_jti;
DROP INDEX IF EXISTS idx_refresh_token_logs_family;
CREATE INDEX idx_refresh_token_logs_user ON refresh_token_logs(user_id);
CREATE INDEX idx_refresh_token_logs_jti ON refresh_token_logs(token_jti);
CREATE INDEX idx_refresh_token_logs_family ON refresh_token_logs(family_id);

-- ── skill_versions ──
DROP INDEX IF EXISTS idx_skill_versions_skill;
CREATE INDEX idx_skill_versions_skill ON skill_versions(skill_id, created_at DESC);
-- UNIQUE constraint uq_skill_versions_skill_version은 skill_id 컬럼 변경 후 유효하지 않으므로 재생성
ALTER TABLE skill_versions DROP CONSTRAINT IF EXISTS uq_skill_versions_skill_version;
ALTER TABLE skill_versions ADD CONSTRAINT uq_skill_versions_skill_version UNIQUE (skill_id, version);

-- ── skill_components ──
DROP INDEX IF EXISTS idx_skill_components_skill;
CREATE INDEX idx_skill_components_skill ON skill_components(skill_id, order_index);

-- ── skill_tags ──
DROP INDEX IF EXISTS idx_skill_tags_tag;
CREATE INDEX idx_skill_tags_tag ON skill_tags(tag);

-- ── skill_reviews ──
DROP INDEX IF EXISTS idx_skill_reviews_skill;
DROP INDEX IF EXISTS idx_skill_reviews_reviewer;
CREATE INDEX idx_skill_reviews_skill ON skill_reviews(skill_id, created_at DESC);
CREATE INDEX idx_skill_reviews_reviewer ON skill_reviews(reviewer_id);

-- ── skill_usage_logs ──
DROP INDEX IF EXISTS idx_skill_usage_logs_skill;
DROP INDEX IF EXISTS idx_skill_usage_logs_user;
CREATE INDEX idx_skill_usage_logs_skill ON skill_usage_logs(skill_id, action);
CREATE INDEX idx_skill_usage_logs_user ON skill_usage_logs(user_id) WHERE user_id IS NOT NULL;

-- ── skill_reports ──
DROP INDEX IF EXISTS idx_skill_reports_skill;
DROP INDEX IF EXISTS idx_skill_reports_status;
DROP INDEX IF EXISTS idx_skill_reports_reporter;
CREATE INDEX idx_skill_reports_skill ON skill_reports(skill_id);
CREATE INDEX idx_skill_reports_status ON skill_reports(status);
CREATE INDEX idx_skill_reports_reporter ON skill_reports(reporter_id);

-- ── transactions ──
DROP INDEX IF EXISTS idx_transactions_buyer;
DROP INDEX IF EXISTS idx_transactions_skill;
DROP INDEX IF EXISTS idx_transactions_status;
CREATE INDEX idx_transactions_buyer ON transactions(buyer_id, created_at DESC);
CREATE INDEX idx_transactions_skill ON transactions(skill_id);
CREATE INDEX idx_transactions_status ON transactions(status);

-- ── payment_records ──
DROP INDEX IF EXISTS idx_payment_records_transaction;
CREATE INDEX idx_payment_records_transaction ON payment_records(transaction_id);

-- ── purchases ──
DROP INDEX IF EXISTS idx_purchases_buyer;
DROP INDEX IF EXISTS idx_purchases_skill;
DROP INDEX IF EXISTS idx_purchases_watermark;
CREATE INDEX idx_purchases_buyer ON purchases(buyer_id, purchased_at DESC);
CREATE INDEX idx_purchases_skill ON purchases(skill_id);
CREATE INDEX idx_purchases_watermark ON purchases(watermark_hash) WHERE watermark_hash IS NOT NULL;

-- ── settlements ──
DROP INDEX IF EXISTS idx_settlements_seller;
DROP INDEX IF EXISTS idx_settlements_status;
CREATE INDEX idx_settlements_seller ON settlements(seller_id, created_at DESC);
CREATE INDEX idx_settlements_status ON settlements(status);

-- ── notifications ──
DROP INDEX IF EXISTS idx_notifications_user_unread;
DROP INDEX IF EXISTS idx_notifications_user_created;
CREATE INDEX idx_notifications_user_unread ON notifications(user_id, is_read, created_at DESC);
CREATE INDEX idx_notifications_user_created ON notifications(user_id, created_at DESC);

-- ── subscriptions ──
DROP INDEX IF EXISTS idx_subscriptions_status;
DROP INDEX IF EXISTS idx_subscriptions_period_end;
CREATE INDEX idx_subscriptions_status ON subscriptions(status);
CREATE INDEX idx_subscriptions_period_end ON subscriptions(current_period_end) WHERE status = 'ACTIVE';
-- partial unique index 재생성 (user_id 컬럼 변경 완료 후)
CREATE UNIQUE INDEX uq_subscriptions_user_active ON subscriptions(user_id) WHERE status IN ('ACTIVE', 'PAST_DUE');

-- ── subscription_payment_logs ──
DROP INDEX IF EXISTS idx_sub_payment_logs_subscription;
CREATE INDEX idx_sub_payment_logs_subscription ON subscription_payment_logs(subscription_id, created_at DESC);

-- ── follows ──
DROP INDEX IF EXISTS idx_follows_follower;
DROP INDEX IF EXISTS idx_follows_following;
CREATE INDEX idx_follows_follower ON follows(follower_id);
CREATE INDEX idx_follows_following ON follows(following_id);

-- ── discussions ──
DROP INDEX IF EXISTS idx_discussions_skill;
DROP INDEX IF EXISTS idx_discussions_author;
DROP INDEX IF EXISTS idx_discussions_parent;
DROP INDEX IF EXISTS idx_discussions_skill_root;
CREATE INDEX idx_discussions_skill ON discussions(skill_id);
CREATE INDEX idx_discussions_author ON discussions(author_id);
CREATE INDEX idx_discussions_parent ON discussions(parent_id);
CREATE INDEX idx_discussions_skill_root ON discussions(skill_id, created_at DESC)
    WHERE parent_id IS NULL;

-- ── harnesses ──
DROP INDEX IF EXISTS idx_harnesses_creator;
DROP INDEX IF EXISTS idx_harnesses_status;
DROP INDEX IF EXISTS idx_harnesses_public;
CREATE INDEX idx_harnesses_creator ON harnesses(creator_id);
CREATE INDEX idx_harnesses_status ON harnesses(status);
CREATE INDEX idx_harnesses_public ON harnesses(is_public, status) WHERE is_public = TRUE AND status = 'PUBLISHED';

-- ── harness_skills ──
DROP INDEX IF EXISTS idx_harness_skills_harness;
CREATE INDEX idx_harness_skills_harness ON harness_skills(harness_id, order_index);

-- ── experiments ──
DROP INDEX IF EXISTS idx_experiments_creator;
DROP INDEX IF EXISTS idx_experiments_status;
CREATE INDEX idx_experiments_creator ON experiments(creator_id);
CREATE INDEX idx_experiments_status ON experiments(status);

-- ── experiment_variants ──
DROP INDEX IF EXISTS idx_experiment_variants_experiment;
CREATE INDEX idx_experiment_variants_experiment ON experiment_variants(experiment_id);

-- ── experiment_impressions ──
DROP INDEX IF EXISTS idx_experiment_impressions_variant;
CREATE INDEX idx_experiment_impressions_variant ON experiment_impressions(variant_id);

-- ── device_tokens ──
DROP INDEX IF EXISTS idx_device_tokens_user;
CREATE INDEX idx_device_tokens_user ON device_tokens(user_id);
