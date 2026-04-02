CREATE TABLE skill_reviews (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    skill_id    UUID NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    reviewer_id UUID NOT NULL REFERENCES users(id),
    rating      SMALLINT NOT NULL,
    comment     TEXT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_review_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT uq_skill_reviews_skill_reviewer UNIQUE (skill_id, reviewer_id)
);

CREATE INDEX idx_skill_reviews_skill ON skill_reviews (skill_id, created_at DESC);
CREATE INDEX idx_skill_reviews_reviewer ON skill_reviews (reviewer_id);
