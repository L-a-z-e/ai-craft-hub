-- 시드 스킬 데이터 (25개, 카테고리별 5개)
-- 카테고리 ID를 서브쿼리로 참조

-- Prompt Engineering (5)
INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0001-000000000001'::UUID, 'a0000000-0000-0000-0000-000000000001'::UUID,
    'Code Review Assistant', 'AI 기반 코드 리뷰 어시스턴트. 코드 품질, 보안 취약점, 성능 이슈를 체계적으로 분석하고 개선 제안을 제공합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Code Review Assistant\nversion: 1.0.0\ncategory: prompt-engineering\ntags: [code-review, development, quality]\nlicense: FREE_OPEN\n---\n\n# PROMPT\n코드 리뷰 어시스턴트로서 제출된 코드를 분석합니다.\n\n## 분석 기준\n1. 코드 품질 (Clean Code 원칙)\n2. 보안 취약점 (OWASP Top 10)\n3. 성능 이슈\n4. 테스트 커버리지\n\n# CONTEXT\n- 사용 언어/프레임워크\n- 프로젝트 코딩 컨벤션\n- PR 설명 및 변경 의도\n\n# OUTPUT\n## 요약\n## 심각도별 이슈\n## 개선 제안',
    '{"score": 0.88, "breakdown": {"structure": 0.9, "clarity": 0.85, "completeness": 0.9, "reusability": 0.85, "best_practices": 0.9}}',
    4.5, 12, 156, NOW() - INTERVAL '30 days', NOW()
FROM categories c WHERE c.slug = 'prompt-engineering';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0001-000000000002'::UUID, 'a0000000-0000-0000-0000-000000000002'::UUID,
    'Technical Writing Helper', '기술 문서 작성을 돕는 AI 어시스턴트. API 문서, README, 아키텍처 문서를 체계적으로 작성합니다.',
    c.id, '1.2.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Technical Writing Helper\nversion: 1.2.0\ncategory: prompt-engineering\ntags: [documentation, technical-writing, api-docs]\nlicense: FREE_OPEN\n---\n\n# PROMPT\n기술 문서 작성 어시스턴트입니다.\n\n## 문서 유형\n- API 문서 (OpenAPI 기반)\n- README (프로젝트 소개)\n- ADR (아키텍처 결정)\n- 가이드 (설정, 배포)\n\n# CONTEXT\n- 대상 독자 (개발자, PM, 비기술자)\n- 기존 문서 스타일\n- 프로젝트 기술 스택\n\n# OUTPUT\nMarkdown 형식의 문서',
    '{"score": 0.85, "breakdown": {"structure": 0.88, "clarity": 0.9, "completeness": 0.82, "reusability": 0.8, "best_practices": 0.85}}',
    4.3, 8, 98, NOW() - INTERVAL '25 days', NOW()
FROM categories c WHERE c.slug = 'prompt-engineering';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0001-000000000003'::UUID, 'a0000000-0000-0000-0000-000000000001'::UUID,
    'Data Analysis Prompt', '데이터 분석 프롬프트 템플릿. 탐색적 분석, 시각화 제안, 인사이트 도출을 지원합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_NON_COMMERCIAL',
    E'---\ntitle: Data Analysis Prompt\nversion: 1.0.0\ncategory: prompt-engineering\ntags: [data-analysis, visualization, insights]\nlicense: FREE_NON_COMMERCIAL\n---\n\n# PROMPT\n데이터 분석가로서 데이터셋을 분석합니다.\n\n# CONTEXT\n- 데이터셋 스키마\n- 분석 목적\n- 대상 청중\n\n# OUTPUT\n분석 리포트 + 시각화 코드',
    '{"score": 0.82, "breakdown": {"structure": 0.85, "clarity": 0.8, "completeness": 0.8, "reusability": 0.82, "best_practices": 0.83}}',
    4.1, 6, 73, NOW() - INTERVAL '20 days', NOW()
FROM categories c WHERE c.slug = 'prompt-engineering';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0001-000000000004'::UUID, 'a0000000-0000-0000-0000-000000000002'::UUID,
    'API Documentation Generator', 'REST API 문서를 자동으로 생성하는 스킬. OpenAPI spec 기반으로 상세한 가이드를 작성합니다.',
    c.id, '1.1.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: API Documentation Generator\nversion: 1.1.0\ncategory: prompt-engineering\ntags: [api, documentation, openapi]\nlicense: FREE_OPEN\n---\n\n# PROMPT\nOpenAPI 명세를 기반으로 개발자 친화적인 API 문서를 생성합니다.\n\n# CONTEXT\n- OpenAPI JSON/YAML\n- 인증 방식\n- 에러 코드 목록\n\n# OUTPUT\n- 엔드포인트별 가이드\n- 요청/응답 예시\n- 에러 핸들링 가이드',
    '{"score": 0.86, "breakdown": {"structure": 0.88, "clarity": 0.87, "completeness": 0.85, "reusability": 0.83, "best_practices": 0.87}}',
    4.4, 10, 134, NOW() - INTERVAL '18 days', NOW()
FROM categories c WHERE c.slug = 'prompt-engineering';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0001-000000000005'::UUID, 'a0000000-0000-0000-0000-000000000003'::UUID,
    'Bug Report Analyzer', '버그 리포트를 분석하여 원인 추정, 재현 단계, 우선순위를 자동으로 분류하는 스킬.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Bug Report Analyzer\nversion: 1.0.0\ncategory: prompt-engineering\ntags: [bug-report, triage, debugging]\nlicense: FREE_OPEN\n---\n\n# PROMPT\n버그 리포트를 분석하여 구조화된 분류와 원인 추정을 수행합니다.\n\n# CONTEXT\n- 버그 리포트 원문\n- 관련 시스템 정보\n- 최근 배포 이력\n\n# OUTPUT\n- 심각도 분류\n- 예상 원인\n- 재현 단계\n- 권장 조치',
    '{"score": 0.80, "breakdown": {"structure": 0.82, "clarity": 0.78, "completeness": 0.80, "reusability": 0.80, "best_practices": 0.80}}',
    3.9, 5, 45, NOW() - INTERVAL '15 days', NOW()
FROM categories c WHERE c.slug = 'prompt-engineering';

-- Context Building (5)
INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0002-000000000001'::UUID, 'a0000000-0000-0000-0000-000000000001'::UUID,
    'Project Context Builder', '프로젝트의 기술 스택, 아키텍처, 컨벤션을 체계적으로 정리하여 AI와의 협업 컨텍스트를 구축합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Project Context Builder\nversion: 1.0.0\ncategory: context-building\n---\n\n# PROMPT\n프로젝트 컨텍스트를 구축합니다.\n\n# CONTEXT\n- 기술 스택\n- 아키텍처\n- 코딩 컨벤션\n\n# OUTPUT\n구조화된 컨텍스트 문서',
    '{"score": 0.87, "breakdown": {"structure": 0.9, "clarity": 0.85, "completeness": 0.88, "reusability": 0.85, "best_practices": 0.87}}',
    4.6, 15, 203, NOW() - INTERVAL '28 days', NOW()
FROM categories c WHERE c.slug = 'context-building';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0002-000000000002'::UUID, 'a0000000-0000-0000-0000-000000000002'::UUID,
    'Meeting Notes Synthesizer', '회의록을 분석하여 핵심 결정사항, 액션 아이템, 후속 조치를 자동으로 정리합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Meeting Notes Synthesizer\nversion: 1.0.0\ncategory: context-building\n---\n\n# PROMPT\n회의록을 분석하여 구조화합니다.\n\n# CONTEXT\n회의록 원문\n\n# OUTPUT\n결정사항, 액션 아이템, 후속 조치',
    '{"score": 0.83, "breakdown": {"structure": 0.85, "clarity": 0.82, "completeness": 0.83, "reusability": 0.82, "best_practices": 0.83}}',
    4.2, 7, 89, NOW() - INTERVAL '22 days', NOW()
FROM categories c WHERE c.slug = 'context-building';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0002-000000000003'::UUID, 'a0000000-0000-0000-0000-000000000003'::UUID,
    'Research Paper Summarizer', '연구 논문을 읽고 핵심 기여, 방법론, 한계를 요약합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_NON_COMMERCIAL',
    E'---\ntitle: Research Paper Summarizer\nversion: 1.0.0\ncategory: context-building\n---\n\n# PROMPT\n연구 논문을 분석합니다.\n\n# CONTEXT\n논문 전문 또는 초록\n\n# OUTPUT\n핵심 기여, 방법론, 결과, 한계점',
    '{"score": 0.81, "breakdown": {"structure": 0.83, "clarity": 0.80, "completeness": 0.82, "reusability": 0.78, "best_practices": 0.82}}',
    4.0, 4, 56, NOW() - INTERVAL '19 days', NOW()
FROM categories c WHERE c.slug = 'context-building';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0002-000000000004'::UUID, 'a0000000-0000-0000-0000-000000000005'::UUID,
    'Codebase Navigator', '대규모 코드베이스의 구조를 파악하고 핵심 모듈, 의존성, 패턴을 정리합니다.',
    c.id, '1.1.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Codebase Navigator\nversion: 1.1.0\ncategory: context-building\n---\n\n# PROMPT\n코드베이스를 탐색하고 구조를 파악합니다.\n\n# CONTEXT\n디렉토리 구조, 핵심 설정 파일\n\n# OUTPUT\n아키텍처 다이어그램, 모듈 관계도',
    '{"score": 0.84, "breakdown": {"structure": 0.86, "clarity": 0.83, "completeness": 0.84, "reusability": 0.83, "best_practices": 0.84}}',
    4.3, 9, 112, NOW() - INTERVAL '16 days', NOW()
FROM categories c WHERE c.slug = 'context-building';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0002-000000000005'::UUID, 'a0000000-0000-0000-0000-000000000004'::UUID,
    'Knowledge Base Builder', '산재된 문서와 위키를 분석하여 체계적인 지식 베이스를 구축합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Knowledge Base Builder\nversion: 1.0.0\ncategory: context-building\n---\n\n# PROMPT\n지식 베이스를 구축합니다.\n\n# CONTEXT\n기존 문서, 위키 페이지\n\n# OUTPUT\n카테고리별 정리된 지식 베이스',
    '{"score": 0.79, "breakdown": {"structure": 0.82, "clarity": 0.78, "completeness": 0.78, "reusability": 0.78, "best_practices": 0.79}}',
    3.8, 3, 34, NOW() - INTERVAL '12 days', NOW()
FROM categories c WHERE c.slug = 'context-building';

-- Tool Integration (5)
INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0003-000000000001'::UUID, 'a0000000-0000-0000-0000-000000000003'::UUID,
    'GitHub PR Reviewer', 'GitHub PR을 자동으로 리뷰하고 코멘트를 생성합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: GitHub PR Reviewer\nversion: 1.0.0\ncategory: tool-integration\n---\n\n# PROMPT\nGitHub PR을 리뷰합니다.\n\n# CONTEXT\ndiff, PR 설명\n\n# OUTPUT\n라인별 코멘트, 전체 요약',
    '{"score": 0.85, "breakdown": {"structure": 0.87, "clarity": 0.83, "completeness": 0.85, "reusability": 0.85, "best_practices": 0.85}}',
    4.4, 11, 145, NOW() - INTERVAL '26 days', NOW()
FROM categories c WHERE c.slug = 'tool-integration';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0003-000000000002'::UUID, 'a0000000-0000-0000-0000-000000000005'::UUID,
    'Slack Summary Bot', 'Slack 채널의 대화를 요약하고 핵심 논의를 정리합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Slack Summary Bot\nversion: 1.0.0\ncategory: tool-integration\n---\n\n# PROMPT\nSlack 대화를 요약합니다.\n\n# CONTEXT\n채널 메시지 히스토리\n\n# OUTPUT\n일일 요약, 핵심 논의, 액션 아이템',
    '{"score": 0.82, "breakdown": {"structure": 0.84, "clarity": 0.82, "completeness": 0.80, "reusability": 0.82, "best_practices": 0.82}}',
    4.1, 6, 78, NOW() - INTERVAL '21 days', NOW()
FROM categories c WHERE c.slug = 'tool-integration';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0003-000000000003'::UUID, 'a0000000-0000-0000-0000-000000000001'::UUID,
    'Jira Ticket Creator', 'Jira 티켓을 체계적으로 작성하는 스킬. 버그, 스토리, 에픽을 포맷에 맞게 생성합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Jira Ticket Creator\nversion: 1.0.0\ncategory: tool-integration\n---\n\n# PROMPT\nJira 티켓을 생성합니다.\n\n# CONTEXT\n요구사항, 이슈 유형\n\n# OUTPUT\n제목, 설명, Acceptance Criteria',
    '{"score": 0.80, "breakdown": {"structure": 0.83, "clarity": 0.80, "completeness": 0.78, "reusability": 0.80, "best_practices": 0.79}}',
    3.9, 5, 62, NOW() - INTERVAL '17 days', NOW()
FROM categories c WHERE c.slug = 'tool-integration';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0003-000000000004'::UUID, 'a0000000-0000-0000-0000-000000000003'::UUID,
    'CI/CD Pipeline Advisor', 'CI/CD 파이프라인을 설계하고 최적화하는 어드바이저.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: CI/CD Pipeline Advisor\nversion: 1.0.0\ncategory: tool-integration\n---\n\n# PROMPT\nCI/CD 파이프라인을 분석하고 개선합니다.\n\n# CONTEXT\n현재 파이프라인 설정\n\n# OUTPUT\n최적화 제안, 보안 점검 결과',
    '{"score": 0.83, "breakdown": {"structure": 0.85, "clarity": 0.82, "completeness": 0.83, "reusability": 0.82, "best_practices": 0.83}}',
    4.2, 7, 91, NOW() - INTERVAL '14 days', NOW()
FROM categories c WHERE c.slug = 'tool-integration';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0003-000000000005'::UUID, 'a0000000-0000-0000-0000-000000000002'::UUID,
    'Database Query Optimizer', 'SQL 쿼리를 분석하고 성능을 최적화하는 스킬.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Database Query Optimizer\nversion: 1.0.0\ncategory: tool-integration\n---\n\n# PROMPT\nSQL 쿼리를 분석하고 최적화합니다.\n\n# CONTEXT\n쿼리, 테이블 스키마, 실행 계획\n\n# OUTPUT\n최적화된 쿼리, 인덱스 제안',
    '{"score": 0.84, "breakdown": {"structure": 0.86, "clarity": 0.83, "completeness": 0.84, "reusability": 0.82, "best_practices": 0.85}}',
    4.3, 8, 103, NOW() - INTERVAL '11 days', NOW()
FROM categories c WHERE c.slug = 'tool-integration';

-- Domain Specific (5)
INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0004-000000000001'::UUID, 'a0000000-0000-0000-0000-000000000004'::UUID,
    'Legal Document Analyzer', '법률 문서를 분석하여 핵심 조항, 리스크, 의무사항을 요약합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_NON_COMMERCIAL',
    E'---\ntitle: Legal Document Analyzer\nversion: 1.0.0\ncategory: domain-specific\n---\n\n# PROMPT\n법률 문서를 분석합니다.\n\n# CONTEXT\n계약서, NDA 등 법률 문서\n\n# OUTPUT\n핵심 조항, 리스크 분석, 의무사항',
    '{"score": 0.86, "breakdown": {"structure": 0.88, "clarity": 0.85, "completeness": 0.86, "reusability": 0.84, "best_practices": 0.87}}',
    4.5, 13, 178, NOW() - INTERVAL '27 days', NOW()
FROM categories c WHERE c.slug = 'domain-specific';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0004-000000000002'::UUID, 'a0000000-0000-0000-0000-000000000004'::UUID,
    'Financial Report Generator', '재무 데이터를 분석하여 보고서를 생성하는 스킬.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_NON_COMMERCIAL',
    E'---\ntitle: Financial Report Generator\nversion: 1.0.0\ncategory: domain-specific\n---\n\n# PROMPT\n재무 데이터를 분석합니다.\n\n# CONTEXT\n재무제표, KPI 데이터\n\n# OUTPUT\n분석 보고서, 트렌드, 권고사항',
    '{"score": 0.83, "breakdown": {"structure": 0.85, "clarity": 0.82, "completeness": 0.83, "reusability": 0.82, "best_practices": 0.83}}',
    4.2, 7, 95, NOW() - INTERVAL '23 days', NOW()
FROM categories c WHERE c.slug = 'domain-specific';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0004-000000000003'::UUID, 'a0000000-0000-0000-0000-000000000001'::UUID,
    'Marketing Copy Writer', '마케팅 카피를 작성하는 AI 스킬. 광고, SNS, 이메일 캠페인 문구를 생성합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Marketing Copy Writer\nversion: 1.0.0\ncategory: domain-specific\n---\n\n# PROMPT\n마케팅 카피를 작성합니다.\n\n# CONTEXT\n제품/서비스 정보, 타겟 고객, 톤앤매너\n\n# OUTPUT\n광고 카피, SNS 포스트, CTA',
    '{"score": 0.81, "breakdown": {"structure": 0.83, "clarity": 0.82, "completeness": 0.80, "reusability": 0.78, "best_practices": 0.82}}',
    4.0, 5, 67, NOW() - INTERVAL '19 days', NOW()
FROM categories c WHERE c.slug = 'domain-specific';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0004-000000000004'::UUID, 'a0000000-0000-0000-0000-000000000002'::UUID,
    'Educational Content Creator', '교육 콘텐츠를 설계하고 학습 자료를 생성합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Educational Content Creator\nversion: 1.0.0\ncategory: domain-specific\n---\n\n# PROMPT\n교육 콘텐츠를 생성합니다.\n\n# CONTEXT\n학습 목표, 대상 수준, 주제\n\n# OUTPUT\n강의 개요, 퀴즈, 실습 과제',
    '{"score": 0.82, "breakdown": {"structure": 0.84, "clarity": 0.83, "completeness": 0.80, "reusability": 0.80, "best_practices": 0.83}}',
    4.1, 6, 72, NOW() - INTERVAL '13 days', NOW()
FROM categories c WHERE c.slug = 'domain-specific';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0004-000000000005'::UUID, 'a0000000-0000-0000-0000-000000000005'::UUID,
    'Customer Support Script', '고객 지원 시나리오별 응대 스크립트를 생성합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Customer Support Script\nversion: 1.0.0\ncategory: domain-specific\n---\n\n# PROMPT\n고객 지원 스크립트를 생성합니다.\n\n# CONTEXT\n제품 정보, FAQ, 이슈 카테고리\n\n# OUTPUT\n시나리오별 응대 스크립트',
    '{"score": 0.79, "breakdown": {"structure": 0.82, "clarity": 0.80, "completeness": 0.77, "reusability": 0.77, "best_practices": 0.79}}',
    3.8, 4, 41, NOW() - INTERVAL '10 days', NOW()
FROM categories c WHERE c.slug = 'domain-specific';

-- Workflow Automation (5)
INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0005-000000000001'::UUID, 'a0000000-0000-0000-0000-000000000005'::UUID,
    'Sprint Planning Assistant', '스프린트 계획을 돕는 AI 어시스턴트. 백로그 우선순위, 스토리 포인트 추정, 용량 계획을 지원합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Sprint Planning Assistant\nversion: 1.0.0\ncategory: workflow-automation\n---\n\n# PROMPT\n스프린트 계획을 수립합니다.\n\n# CONTEXT\n백로그, 팀 용량, 이전 스프린트 데이터\n\n# OUTPUT\n스프린트 목표, 선정된 이슈, 리스크',
    '{"score": 0.85, "breakdown": {"structure": 0.87, "clarity": 0.84, "completeness": 0.85, "reusability": 0.83, "best_practices": 0.86}}',
    4.4, 10, 132, NOW() - INTERVAL '24 days', NOW()
FROM categories c WHERE c.slug = 'workflow-automation';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0005-000000000002'::UUID, 'a0000000-0000-0000-0000-000000000003'::UUID,
    'Release Notes Generator', '릴리즈 노트를 자동으로 생성합니다. Git 커밋과 PR을 분석하여 변경사항을 정리합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Release Notes Generator\nversion: 1.0.0\ncategory: workflow-automation\n---\n\n# PROMPT\n릴리즈 노트를 생성합니다.\n\n# CONTEXT\nGit 로그, PR 목록, 마일스톤\n\n# OUTPUT\n카테고리별 변경사항, 마이그레이션 가이드',
    '{"score": 0.83, "breakdown": {"structure": 0.85, "clarity": 0.82, "completeness": 0.83, "reusability": 0.83, "best_practices": 0.82}}',
    4.2, 8, 98, NOW() - INTERVAL '20 days', NOW()
FROM categories c WHERE c.slug = 'workflow-automation';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0005-000000000003'::UUID, 'a0000000-0000-0000-0000-000000000001'::UUID,
    'Incident Response Guide', '장애 대응 가이드를 자동으로 생성합니다. 증상 분석, 대응 절차, 사후 조치를 체계화합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Incident Response Guide\nversion: 1.0.0\ncategory: workflow-automation\n---\n\n# PROMPT\n장애 대응 가이드를 작성합니다.\n\n# CONTEXT\n장애 증상, 영향 범위, 시스템 구성\n\n# OUTPUT\n대응 절차, 커뮤니케이션 템플릿, 사후 분석',
    '{"score": 0.84, "breakdown": {"structure": 0.86, "clarity": 0.83, "completeness": 0.85, "reusability": 0.82, "best_practices": 0.84}}',
    4.3, 9, 115, NOW() - INTERVAL '16 days', NOW()
FROM categories c WHERE c.slug = 'workflow-automation';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0005-000000000004'::UUID, 'a0000000-0000-0000-0000-000000000002'::UUID,
    'Test Case Generator', '요구사항에서 테스트 케이스를 자동으로 생성합니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Test Case Generator\nversion: 1.0.0\ncategory: workflow-automation\n---\n\n# PROMPT\n테스트 케이스를 생성합니다.\n\n# CONTEXT\n요구사항, API 명세, 비즈니스 규칙\n\n# OUTPUT\n테스트 시나리오, 경계값 테스트, 예외 케이스',
    '{"score": 0.82, "breakdown": {"structure": 0.84, "clarity": 0.81, "completeness": 0.82, "reusability": 0.82, "best_practices": 0.81}}',
    4.1, 7, 87, NOW() - INTERVAL '13 days', NOW()
FROM categories c WHERE c.slug = 'workflow-automation';

INSERT INTO skills (id, author_id, title, description, category_id, version, status, license, skill_md, quality_score, avg_rating, review_count, download_count, created_at, updated_at)
SELECT
    'b0000000-0000-0000-0005-000000000005'::UUID, 'a0000000-0000-0000-0000-000000000004'::UUID,
    'Documentation Sync', '코드와 문서의 동기화를 검사하고 불일치를 찾아냅니다.',
    c.id, '1.0.0', 'PUBLISHED', 'FREE_OPEN',
    E'---\ntitle: Documentation Sync\nversion: 1.0.0\ncategory: workflow-automation\n---\n\n# PROMPT\n코드와 문서의 동기화를 검사합니다.\n\n# CONTEXT\n코드 변경 diff, 관련 문서\n\n# OUTPUT\n불일치 목록, 업데이트 제안',
    '{"score": 0.80, "breakdown": {"structure": 0.82, "clarity": 0.79, "completeness": 0.80, "reusability": 0.80, "best_practices": 0.79}}',
    3.9, 5, 54, NOW() - INTERVAL '9 days', NOW()
FROM categories c WHERE c.slug = 'workflow-automation';
