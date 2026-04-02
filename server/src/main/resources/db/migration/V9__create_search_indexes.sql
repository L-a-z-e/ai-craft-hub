-- 마켓 검색용 GIN trigram 인덱스
CREATE INDEX idx_skills_title_trgm ON skills USING GIN (title gin_trgm_ops);
CREATE INDEX idx_skills_description_trgm ON skills USING GIN (description gin_trgm_ops);

-- PUBLISHED 상태 partial 인덱스 (정렬 최적화)
CREATE INDEX idx_skills_published_rating ON skills (avg_rating DESC, review_count DESC)
    WHERE status = 'PUBLISHED';
CREATE INDEX idx_skills_published_downloads ON skills (download_count DESC)
    WHERE status = 'PUBLISHED';
CREATE INDEX idx_skills_published_created ON skills (created_at DESC)
    WHERE status = 'PUBLISHED';
