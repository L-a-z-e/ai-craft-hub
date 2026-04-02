-- HNSW 인덱스: cosine similarity 기반 유사 스킬 검색
-- HNSW는 IVFFlat 대비 데이터 의존성 없음 (사전 학습 불필요)
-- <100K 스킬 규모에서 빌드 비용 무시 가능, recall 우수
CREATE INDEX idx_skills_embedding_hnsw ON skills
    USING hnsw (embedding vector_cosine_ops)
    WITH (m = 16, ef_construction = 64);
