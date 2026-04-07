-- Harness: 스킬 조합 체계
CREATE TABLE harnesses (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    creator_id  UUID NOT NULL REFERENCES users(id),
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    is_public   BOOLEAN NOT NULL DEFAULT FALSE,
    status      VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_harnesses_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED'))
);

CREATE INDEX idx_harnesses_creator ON harnesses(creator_id);
CREATE INDEX idx_harnesses_status ON harnesses(status);
CREATE INDEX idx_harnesses_public ON harnesses(is_public, status) WHERE is_public = TRUE AND status = 'PUBLISHED';

-- Harness-Skill 바인딩
CREATE TABLE harness_skills (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    harness_id    UUID NOT NULL REFERENCES harnesses(id) ON DELETE CASCADE,
    skill_id      UUID NOT NULL REFERENCES skills(id),
    order_index   INT NOT NULL,
    configuration JSONB NOT NULL DEFAULT '{}',
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_harness_skills_pair UNIQUE (harness_id, skill_id)
);

CREATE INDEX idx_harness_skills_harness ON harness_skills(harness_id, order_index);
