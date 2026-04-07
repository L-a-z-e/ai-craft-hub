-- A/B 테스트 실험
CREATE TABLE experiments (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    creator_id         UUID NOT NULL REFERENCES users(id),
    name               VARCHAR(200) NOT NULL,
    description        TEXT,
    status             VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    winner_variant_id  UUID,
    started_at         TIMESTAMPTZ,
    ended_at           TIMESTAMPTZ,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_experiments_status CHECK (status IN ('DRAFT', 'RUNNING', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX idx_experiments_creator ON experiments(creator_id);
CREATE INDEX idx_experiments_status ON experiments(status);

-- 실험 변형 (A/B)
CREATE TABLE experiment_variants (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    experiment_id       UUID NOT NULL REFERENCES experiments(id) ON DELETE CASCADE,
    skill_id            UUID NOT NULL REFERENCES skills(id),
    variant_label       VARCHAR(1) NOT NULL,
    traffic_percentage  INT NOT NULL DEFAULT 50,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_experiment_variants_label UNIQUE (experiment_id, variant_label),
    CONSTRAINT uq_experiment_variants_skill UNIQUE (experiment_id, skill_id),
    CONSTRAINT ck_experiment_variants_label CHECK (variant_label IN ('A', 'B')),
    CONSTRAINT ck_experiment_variants_traffic CHECK (traffic_percentage BETWEEN 0 AND 100)
);

CREATE INDEX idx_experiment_variants_experiment ON experiment_variants(experiment_id);

-- 실험 노출 기록 (사용자별 변형 배정)
CREATE TABLE experiment_impressions (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    experiment_id UUID NOT NULL REFERENCES experiments(id) ON DELETE CASCADE,
    variant_id    UUID NOT NULL REFERENCES experiment_variants(id),
    user_id       UUID NOT NULL REFERENCES users(id),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_experiment_impressions_user UNIQUE (experiment_id, user_id)
);

CREATE INDEX idx_experiment_impressions_variant ON experiment_impressions(variant_id);
