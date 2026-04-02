CREATE TABLE categories (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(100) NOT NULL,
    slug        VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    parent_id   UUID REFERENCES categories(id),
    order_index INTEGER NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_categories_parent ON categories(parent_id);
CREATE INDEX idx_categories_slug ON categories(slug);

-- 시드 데이터
INSERT INTO categories (name, slug, description, order_index) VALUES
    ('Prompt Engineering', 'prompt-engineering', '프롬프트 설계 및 최적화 스킬', 1),
    ('Context Building', 'context-building', '컨텍스트 구성 및 관리 스킬', 2),
    ('Tool Integration', 'tool-integration', '외부 도구 및 API 연동 스킬', 3),
    ('Domain Specific', 'domain-specific', '산업/직무별 특화 스킬', 4),
    ('Workflow Automation', 'workflow-automation', '프로세스 자동화 및 오케스트레이션 스킬', 5);
