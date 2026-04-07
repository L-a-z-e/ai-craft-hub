-- 사용자 역할(USER/CREATOR/ADMIN)과 구독 티어(FREE/PRO) 추가
ALTER TABLE users ADD COLUMN role VARCHAR(10) NOT NULL DEFAULT 'USER';
ALTER TABLE users ADD COLUMN tier VARCHAR(10) NOT NULL DEFAULT 'FREE';

ALTER TABLE users ADD CONSTRAINT ck_users_role CHECK (role IN ('USER', 'CREATOR', 'ADMIN'));
ALTER TABLE users ADD CONSTRAINT ck_users_tier CHECK (tier IN ('FREE', 'PRO'));

CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_tier ON users(tier);
