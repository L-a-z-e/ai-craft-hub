-- role_permissions, user_roles FK 컬럼 인덱스 추가
-- PostgreSQL은 FK 인덱스를 자동 생성하지 않으므로 명시적 생성 필수

CREATE INDEX idx_role_permissions_permission_id ON role_permissions(permission_id);
CREATE INDEX idx_user_roles_role_id ON user_roles(role_id);
