-- RBAC 4테이블 추가 + users에서 role/tier 제거

-- 1. RBAC 테이블 생성
CREATE TABLE roles (
    id SERIAL PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE,
    description VARCHAR(200),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
COMMENT ON TABLE roles IS '역할 정의 테이블';
COMMENT ON COLUMN roles.name IS '역할 이름 (USER, CREATOR, MODERATOR, ADMIN)';

CREATE TABLE permissions (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(200),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
COMMENT ON TABLE permissions IS '권한 정의 테이블';

CREATE TABLE role_permissions (
    role_id INT NOT NULL,
    permission_id INT NOT NULL,
    PRIMARY KEY (role_id, permission_id)
);
COMMENT ON TABLE role_permissions IS '역할-권한 매핑 (N:M)';
CREATE INDEX idx_role_permissions_role_id ON role_permissions(role_id);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id INT NOT NULL,
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, role_id)
);
COMMENT ON TABLE user_roles IS '사용자-역할 매핑 (N:M)';
CREATE INDEX idx_user_roles_user_id ON user_roles(user_id);

-- 2. 역할 시드 데이터
INSERT INTO roles (name, description) VALUES
    ('USER', '일반 사용자'),
    ('CREATOR', '스킬/하네스 생성자'),
    ('MODERATOR', '신고 처리, 콘텐츠 관리'),
    ('ADMIN', '전체 시스템 관리');

-- 3. 권한 시드 데이터
INSERT INTO permissions (name, description) VALUES
    ('skill:read', '스킬 조회'),
    ('skill:create', '스킬 생성'),
    ('skill:publish', '스킬 게시'),
    ('skill:delete', '스킬 삭제'),
    ('skill:manage', '모든 스킬 관리'),
    ('review:create', '리뷰 작성'),
    ('review:moderate', '리뷰 관리'),
    ('report:manage', '신고 처리'),
    ('user:manage', '사용자 관리'),
    ('subscription:manage', '구독 관리'),
    ('admin:dashboard', '관리자 대시보드');

-- 4. role_permissions 매핑
-- USER: skill:read, skill:create, review:create
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'USER' AND p.name IN ('skill:read', 'skill:create', 'review:create');

-- CREATOR: USER 권한 + skill:publish, skill:delete
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'CREATOR' AND p.name IN ('skill:read', 'skill:create', 'skill:publish', 'skill:delete', 'review:create');

-- MODERATOR: USER 권한 + review:moderate, report:manage
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'MODERATOR' AND p.name IN ('skill:read', 'skill:create', 'review:create', 'review:moderate', 'report:manage');

-- ADMIN: 전체 권한
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.name = 'ADMIN';

-- 5. 기존 데이터 마이그레이션: users.role → user_roles
INSERT INTO user_roles (user_id, role_id, assigned_at)
SELECT u.id, r.id, u.created_at
FROM users u
JOIN roles r ON r.name = u.role;

-- 6. users에서 role/tier 제거
ALTER TABLE users DROP CONSTRAINT IF EXISTS ck_users_role;
ALTER TABLE users DROP CONSTRAINT IF EXISTS ck_users_tier;
DROP INDEX IF EXISTS idx_users_role;
DROP INDEX IF EXISTS idx_users_tier;
ALTER TABLE users DROP COLUMN IF EXISTS role;
ALTER TABLE users DROP COLUMN IF EXISTS tier;
