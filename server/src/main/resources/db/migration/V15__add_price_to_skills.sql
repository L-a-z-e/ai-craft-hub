-- 스킬에 가격 및 미리보기 콘텐츠 컬럼 추가
ALTER TABLE skills ADD COLUMN price NUMERIC(12,2) DEFAULT NULL;
ALTER TABLE skills ADD COLUMN preview_content TEXT DEFAULT NULL;

-- 가격이 설정된 스킬 검색용 인덱스
CREATE INDEX idx_skills_price ON skills(price) WHERE price IS NOT NULL;

COMMENT ON COLUMN skills.price IS '스킬 가격 (NULL = 무료)';
COMMENT ON COLUMN skills.preview_content IS '미구매 사용자에게 보여줄 미리보기 콘텐츠';
