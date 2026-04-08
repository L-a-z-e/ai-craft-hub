-- ============================================================
-- V38: users 테이블 관심사별 분리
-- Phase R1 (F4, F6, F7, F8, F10)
--
-- users에서 프로필/보안상태/OAuth/이메일인증 데이터를 분리하고
-- 전문 분야 정규화 + 상태 변경 이력 테이블을 추가한다.
-- 소프트 삭제 컬럼도 users에 추가한다.
-- ============================================================

-- ────────────────────────────────────────────────
-- 1. users에 소프트 삭제 컬럼 추가
-- ────────────────────────────────────────────────
ALTER TABLE users ADD COLUMN status VARCHAR(15) NOT NULL DEFAULT 'ACTIVE';
ALTER TABLE users ADD COLUMN deactivated_at TIMESTAMPTZ;
ALTER TABLE users ADD COLUMN deletion_scheduled_at TIMESTAMPTZ;

-- ────────────────────────────────────────────────
-- 2. user_profiles 생성 + 데이터 마이그레이션
-- ────────────────────────────────────────────────
CREATE TABLE user_profiles (
    id                      BIGSERIAL PRIMARY KEY,
    user_id                 BIGINT NOT NULL UNIQUE,
    public_id               UUID NOT NULL DEFAULT gen_random_uuid() UNIQUE,
    nickname                VARCHAR(30) NOT NULL UNIQUE,
    profile_image_url       VARCHAR(500),
    bio                     VARCHAR(1000),
    reputation_score        INTEGER NOT NULL DEFAULT 0,
    onboarding_completed    BOOLEAN NOT NULL DEFAULT FALSE,
    follower_count          INTEGER NOT NULL DEFAULT 0,
    following_count         INTEGER NOT NULL DEFAULT 0,
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO user_profiles (user_id, nickname, profile_image_url, reputation_score, onboarding_completed, updated_at)
SELECT id, nickname, profile_image_url, reputation_score, onboarding_completed, updated_at
FROM users;

-- 팔로워/팔로잉 카운트 반정규화 채우기
UPDATE user_profiles up SET
    follower_count = (SELECT COUNT(*) FROM follows f WHERE f.following_id = up.user_id),
    following_count = (SELECT COUNT(*) FROM follows f WHERE f.follower_id = up.user_id);

CREATE INDEX idx_user_profiles_nickname ON user_profiles(nickname);

-- ────────────────────────────────────────────────
-- 3. user_auth_state 생성 + 데이터 마이그레이션
-- ────────────────────────────────────────────────
CREATE TABLE user_auth_state (
    user_id                 BIGINT PRIMARY KEY,
    login_fail_count        SMALLINT NOT NULL DEFAULT 0,
    locked_until            TIMESTAMPTZ,
    email_verified          BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO user_auth_state (user_id, login_fail_count, locked_until, email_verified, updated_at)
SELECT id, login_fail_count, locked_until, email_verified, updated_at
FROM users;

-- ────────────────────────────────────────────────
-- 4. user_oauth_providers 생성 + 데이터 마이그레이션
-- ────────────────────────────────────────────────
CREATE TABLE user_oauth_providers (
    id                      BIGSERIAL PRIMARY KEY,
    user_id                 BIGINT NOT NULL,
    provider                VARCHAR(20) NOT NULL,
    provider_id             VARCHAR(100) NOT NULL,
    provider_email          VARCHAR(254),
    provider_name           VARCHAR(100),
    linked_at               TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_oauth_provider UNIQUE (provider, provider_id)
);

-- EMAIL 프로바이더가 아닌 사용자의 소셜 로그인 정보 이동
INSERT INTO user_oauth_providers (user_id, provider, provider_id, provider_email, linked_at)
SELECT id, provider, provider_id, email, created_at
FROM users
WHERE provider != 'EMAIL' AND provider_id IS NOT NULL;

CREATE INDEX idx_user_oauth_user ON user_oauth_providers(user_id);

-- ────────────────────────────────────────────────
-- 5. email_verifications 생성 + 데이터 마이그레이션
-- ────────────────────────────────────────────────
CREATE TABLE email_verifications (
    id                      BIGSERIAL PRIMARY KEY,
    user_id                 BIGINT NOT NULL,
    token                   VARCHAR(64) NOT NULL,
    expires_at              TIMESTAMPTZ NOT NULL,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    verified_at             TIMESTAMPTZ
);

-- 미완료 인증만 마이그레이션 (토큰이 있는 경우)
INSERT INTO email_verifications (user_id, token, expires_at, created_at)
SELECT id, email_verify_token, email_verify_expires_at, NOW()
FROM users
WHERE email_verify_token IS NOT NULL AND email_verify_expires_at IS NOT NULL;

CREATE INDEX idx_email_verify_token ON email_verifications(token);
CREATE INDEX idx_email_verify_user ON email_verifications(user_id);

-- ────────────────────────────────────────────────
-- 6. expertise_areas 마스터 테이블 + 시드 데이터
-- ────────────────────────────────────────────────
CREATE TABLE expertise_areas (
    id                      BIGSERIAL PRIMARY KEY,
    name                    VARCHAR(50) NOT NULL UNIQUE,
    slug                    VARCHAR(50) NOT NULL UNIQUE,
    description             VARCHAR(500),
    parent_id               BIGINT,
    order_index             SMALLINT NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_expertise_areas_parent ON expertise_areas(parent_id);

-- 기본 전문 분야 시드
INSERT INTO expertise_areas (name, slug, description, order_index) VALUES
    ('AI/ML', 'ai-ml', 'AI 및 머신러닝', 1),
    ('Software Engineering', 'software-engineering', '소프트웨어 엔지니어링', 2),
    ('Data Science', 'data-science', '데이터 사이언스', 3),
    ('DevOps', 'devops', 'DevOps 및 인프라', 4),
    ('Product Management', 'product-management', '제품 관리', 5),
    ('Design', 'design', 'UI/UX 디자인', 6),
    ('Marketing', 'marketing', '마케팅', 7),
    ('Education', 'education', '교육', 8),
    ('Writing', 'writing', '글쓰기 및 콘텐츠', 9),
    ('Business', 'business', '비즈니스 및 전략', 10);

-- ────────────────────────────────────────────────
-- 7. user_expertise 매핑 테이블
-- ────────────────────────────────────────────────
CREATE TABLE user_expertise (
    user_id                 BIGINT NOT NULL,
    area_id                 BIGINT NOT NULL,
    is_primary              BOOLEAN NOT NULL DEFAULT FALSE,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, area_id)
);

CREATE INDEX idx_user_expertise_area ON user_expertise(area_id);

-- users.domains TEXT[] → user_expertise 마이그레이션
-- 기존 domains 배열 값을 expertise_areas와 매칭 (대소문자 무시)
INSERT INTO user_expertise (user_id, area_id, is_primary, created_at)
SELECT DISTINCT u.id, ea.id, FALSE, NOW()
FROM users u,
     LATERAL unnest(u.domains) AS d(domain_name),
     expertise_areas ea
WHERE LOWER(TRIM(d.domain_name)) = LOWER(ea.name)
   OR LOWER(TRIM(d.domain_name)) = LOWER(ea.slug);

-- ────────────────────────────────────────────────
-- 8. user_status_history 테이블
-- ────────────────────────────────────────────────
CREATE TABLE user_status_history (
    id                      BIGSERIAL PRIMARY KEY,
    user_id                 BIGINT NOT NULL,
    field                   VARCHAR(10) NOT NULL,
    old_value               VARCHAR(15) NOT NULL,
    new_value               VARCHAR(15) NOT NULL,
    reason                  VARCHAR(100),
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_user_status_history_user ON user_status_history(user_id, created_at DESC);

-- ────────────────────────────────────────────────
-- 9. users에서 분리된 컬럼 제거
-- ────────────────────────────────────────────────
ALTER TABLE users DROP COLUMN nickname;
ALTER TABLE users DROP COLUMN profile_image_url;
ALTER TABLE users DROP COLUMN domains;
ALTER TABLE users DROP COLUMN reputation_score;
ALTER TABLE users DROP COLUMN onboarding_completed;
ALTER TABLE users DROP COLUMN login_fail_count;
ALTER TABLE users DROP COLUMN locked_until;
ALTER TABLE users DROP COLUMN email_verified;
ALTER TABLE users DROP COLUMN email_verify_token;
ALTER TABLE users DROP COLUMN email_verify_expires_at;

-- provider/provider_id는 users에 유지 (EMAIL 사용자 인증에 필요)
-- OAuth 정보는 user_oauth_providers로 복제됨

-- ────────────────────────────────────────────────
-- 10. users 인덱스 재정비
-- ────────────────────────────────────────────────
DROP INDEX IF EXISTS idx_users_provider;
CREATE INDEX idx_users_provider ON users(provider, provider_id);
CREATE INDEX idx_users_status ON users(status) WHERE status != 'DELETED';
