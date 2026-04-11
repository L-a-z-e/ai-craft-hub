-- discussions 테이블에 depth 컬럼 추가 (대댓글 중첩 레벨 추적)
-- depth 0 = 질문(root), depth 1 = 답변, depth 2+ = 대댓글
ALTER TABLE discussions
    ADD COLUMN IF NOT EXISTS depth SMALLINT NOT NULL DEFAULT 0;

-- 기존 답변(parent_id IS NOT NULL)의 depth를 1로 업데이트
UPDATE discussions SET depth = 1 WHERE parent_id IS NOT NULL;

COMMENT ON COLUMN discussions.depth IS '댓글 중첩 깊이: 0=질문, 1=답변, 2+=대댓글';
