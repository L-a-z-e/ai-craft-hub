-- ============================================================
-- V39: skills 테이블 분리 + reviews/reports 보강
-- Phase R1 (F12, F14)
--
-- skills에서 통계/AI분석/벡터를 분리하고
-- skill_reviews/reports를 보강한다.
-- ============================================================

-- ────────────────────────────────────────────────
-- 1. skill_stats 생성 + 데이터 마이그레이션
-- ────────────────────────────────────────────────
CREATE TABLE skill_stats (
    skill_id                BIGINT PRIMARY KEY,
    avg_rating              NUMERIC(3,2) NOT NULL DEFAULT 0.00,
    review_count            INTEGER NOT NULL DEFAULT 0,
    download_count          INTEGER NOT NULL DEFAULT 0,
    view_count              INTEGER NOT NULL DEFAULT 0,
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO skill_stats (skill_id, avg_rating, review_count, download_count, updated_at)
SELECT id, avg_rating, review_count, download_count, updated_at
FROM skills;

CREATE INDEX idx_skill_stats_rating ON skill_stats(avg_rating DESC, review_count DESC);
CREATE INDEX idx_skill_stats_downloads ON skill_stats(download_count DESC);

-- ────────────────────────────────────────────────
-- 2. skill_quality_scores 생성 + 데이터 마이그레이션
-- ────────────────────────────────────────────────
CREATE TABLE skill_quality_scores (
    skill_id                BIGINT PRIMARY KEY,
    overall_score           NUMERIC(5,2),
    completeness            NUMERIC(5,2),
    structure               NUMERIC(5,2),
    clarity                 NUMERIC(5,2),
    analyzed_at             TIMESTAMPTZ,
    model_version           VARCHAR(50)
);

-- quality_score JSONB → 정규 컬럼 마이그레이션
INSERT INTO skill_quality_scores (skill_id, overall_score, analyzed_at)
SELECT id,
       (quality_score::jsonb ->> 'score')::NUMERIC(5,2),
       NOW()
FROM skills
WHERE quality_score IS NOT NULL;

-- ────────────────────────────────────────────────
-- 3. skill_embeddings 생성 + 데이터 마이그레이션
-- ────────────────────────────────────────────────
CREATE TABLE skill_embeddings (
    skill_id                BIGINT PRIMARY KEY,
    embedding               vector(1536) NOT NULL,
    model                   VARCHAR(50) NOT NULL DEFAULT 'text-embedding-3-small',
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 기존 skills.embedding에서 이동
INSERT INTO skill_embeddings (skill_id, embedding, created_at)
SELECT id, embedding, created_at
FROM skills
WHERE embedding IS NOT NULL;

-- HNSW 인덱스 재생성 (새 테이블에)
CREATE INDEX idx_skill_embeddings_hnsw ON skill_embeddings
    USING hnsw (embedding vector_cosine_ops)
    WITH (m = 16, ef_construction = 64);

-- ────────────────────────────────────────────────
-- 4. skills에서 분리된 컬럼 제거
-- ────────────────────────────────────────────────
-- 기존 embedding 인덱스 제거
DROP INDEX IF EXISTS idx_skills_embedding_hnsw;

ALTER TABLE skills DROP COLUMN avg_rating;
ALTER TABLE skills DROP COLUMN review_count;
ALTER TABLE skills DROP COLUMN download_count;
ALTER TABLE skills DROP COLUMN quality_score;
ALTER TABLE skills DROP COLUMN embedding;

-- price 타입 변경: NUMERIC(12,2) → NUMERIC(10,0) 원화 정수
ALTER TABLE skills ALTER COLUMN price TYPE NUMERIC(10,0);

-- 기존 partial index 업데이트 (avg_rating 관련 제거)
DROP INDEX IF EXISTS idx_skills_published_rating;
DROP INDEX IF EXISTS idx_skills_published_downloads;

-- ────────────────────────────────────────────────
-- 5. skill_reviews 보강
-- ────────────────────────────────────────────────
ALTER TABLE skill_reviews ALTER COLUMN comment TYPE VARCHAR(5000);

-- ────────────────────────────────────────────────
-- 6. skill_reports 보강
-- ────────────────────────────────────────────────
-- 중복 신고 방지
ALTER TABLE skill_reports ADD CONSTRAINT uq_skill_reports_reporter_skill UNIQUE (reporter_id, skill_id);

-- 처리 기록
ALTER TABLE skill_reports ADD COLUMN reason_detail VARCHAR(1000);
ALTER TABLE skill_reports ADD COLUMN resolved_by BIGINT;
ALTER TABLE skill_reports ADD COLUMN resolution VARCHAR(1000);
ALTER TABLE skill_reports ADD COLUMN resolved_at TIMESTAMPTZ;
