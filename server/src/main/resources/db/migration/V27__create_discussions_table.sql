-- 스킬별 Q&A 디스커션 테이블
CREATE TABLE discussions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    skill_id        UUID NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    author_id       UUID NOT NULL REFERENCES users(id),
    parent_id       UUID REFERENCES discussions(id) ON DELETE CASCADE,
    title           VARCHAR(200),
    content         TEXT NOT NULL,
    is_accepted     BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_discussions_skill ON discussions(skill_id);
CREATE INDEX idx_discussions_author ON discussions(author_id);
CREATE INDEX idx_discussions_parent ON discussions(parent_id);
CREATE INDEX idx_discussions_skill_root ON discussions(skill_id, created_at DESC)
    WHERE parent_id IS NULL;

COMMENT ON TABLE discussions IS '스킬별 Q&A 토론';
COMMENT ON COLUMN discussions.parent_id IS 'NULL이면 질문(root), NOT NULL이면 답변(reply)';
COMMENT ON COLUMN discussions.title IS 'root 토론만 필수, 답변은 NULL';
COMMENT ON COLUMN discussions.is_accepted IS '스킬 작성자가 답변을 채택했는지 여부';
