CREATE TABLE skills (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    author_id       UUID NOT NULL REFERENCES users(id),
    title           VARCHAR(200) NOT NULL,
    description     TEXT NOT NULL,
    category_id     UUID REFERENCES categories(id),
    version         VARCHAR(20) NOT NULL DEFAULT '0.1.0',
    status          VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    license         VARCHAR(30) NOT NULL DEFAULT 'FREE_OPEN',
    skill_md        TEXT,
    quality_score   JSONB,
    avg_rating      NUMERIC(3,2) NOT NULL DEFAULT 0.00,
    review_count    INTEGER NOT NULL DEFAULT 0,
    download_count  INTEGER NOT NULL DEFAULT 0,
    thumbnail_url   VARCHAR(500),
    embedding       vector(1536),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_skills_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
    CONSTRAINT ck_skills_license CHECK (license IN (
        'FREE_OPEN', 'FREE_NO_MODIFY', 'FREE_NON_COMMERCIAL',
        'PAID_PERSONAL', 'PAID_COMMERCIAL', 'CUSTOM'
    ))
);

CREATE INDEX idx_skills_author ON skills(author_id);
CREATE INDEX idx_skills_category ON skills(category_id);
CREATE INDEX idx_skills_status ON skills(status);
CREATE INDEX idx_skills_created_at ON skills(created_at DESC);
CREATE INDEX idx_skills_status_created ON skills(status, created_at DESC);
