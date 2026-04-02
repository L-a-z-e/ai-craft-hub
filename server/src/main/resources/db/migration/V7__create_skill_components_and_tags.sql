CREATE TABLE skill_components (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    skill_id    UUID NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    type        VARCHAR(20) NOT NULL,
    content     TEXT NOT NULL DEFAULT '',
    order_index INTEGER NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_skill_components_type CHECK (type IN ('PROMPT', 'CONTEXT', 'TOOL', 'OUTPUT'))
);

CREATE INDEX idx_skill_components_skill ON skill_components(skill_id, order_index);

CREATE TABLE skill_tags (
    skill_id    UUID NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    tag         VARCHAR(50) NOT NULL,
    PRIMARY KEY (skill_id, tag)
);

CREATE INDEX idx_skill_tags_tag ON skill_tags(tag);
