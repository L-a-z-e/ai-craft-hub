CREATE TABLE skill_reports (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reporter_id UUID NOT NULL REFERENCES users(id),
    skill_id    UUID NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    reason      VARCHAR(30) NOT NULL,
    description TEXT,
    status      VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_report_reason CHECK (reason IN (
        'SPAM', 'INAPPROPRIATE', 'COPYRIGHT', 'MISLEADING', 'OTHER'
    )),
    CONSTRAINT ck_report_status CHECK (status IN (
        'PENDING', 'REVIEWING', 'RESOLVED', 'DISMISSED'
    ))
);

CREATE INDEX idx_skill_reports_skill ON skill_reports (skill_id);
CREATE INDEX idx_skill_reports_status ON skill_reports (status);
CREATE INDEX idx_skill_reports_reporter ON skill_reports (reporter_id);
