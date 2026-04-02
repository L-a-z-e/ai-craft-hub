-- 시드 리뷰 데이터 (스킬당 2~3개, 총 60+개)
-- 리뷰어: a0000000-...-000000000002 ~ 000000000005 (본인 스킬 제외)

-- Code Review Assistant 리뷰 (author: 001)
INSERT INTO skill_reviews (id, skill_id, reviewer_id, rating, comment, created_at, updated_at) VALUES
    (gen_random_uuid(), 'b0000000-0000-0000-0001-000000000001', 'a0000000-0000-0000-0000-000000000002', 5, '코드 리뷰 프로세스가 크게 개선되었습니다. 보안 이슈도 잘 잡아냅니다.', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0001-000000000001', 'a0000000-0000-0000-0000-000000000003', 4, '전반적으로 좋지만 TypeScript 특화 룰이 더 있으면 좋겠어요.', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0001-000000000001', 'a0000000-0000-0000-0000-000000000004', 5, '팀 코드 리뷰에 활용 중입니다. OWASP 체크가 특히 유용해요.', NOW() - INTERVAL '15 days', NOW() - INTERVAL '15 days');

-- Technical Writing Helper 리뷰 (author: 002)
INSERT INTO skill_reviews (id, skill_id, reviewer_id, rating, comment, created_at, updated_at) VALUES
    (gen_random_uuid(), 'b0000000-0000-0000-0001-000000000002', 'a0000000-0000-0000-0000-000000000001', 4, '문서 퀄리티가 확실히 올라갑니다.', NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0001-000000000002', 'a0000000-0000-0000-0000-000000000005', 5, 'README 작성 시간이 절반으로 줄었어요.', NOW() - INTERVAL '17 days', NOW() - INTERVAL '17 days');

-- Project Context Builder 리뷰 (author: 001)
INSERT INTO skill_reviews (id, skill_id, reviewer_id, rating, comment, created_at, updated_at) VALUES
    (gen_random_uuid(), 'b0000000-0000-0000-0002-000000000001', 'a0000000-0000-0000-0000-000000000003', 5, '새 프로젝트 온보딩에 필수! 컨텍스트 전달이 체계적이에요.', NOW() - INTERVAL '24 days', NOW() - INTERVAL '24 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0002-000000000001', 'a0000000-0000-0000-0000-000000000004', 5, 'AI 협업의 기본기를 잡아주는 스킬입니다.', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0002-000000000001', 'a0000000-0000-0000-0000-000000000005', 4, '모노레포 프로젝트에서 활용 중. 모듈별 컨텍스트 분리가 좋아요.', NOW() - INTERVAL '16 days', NOW() - INTERVAL '16 days');

-- Legal Document Analyzer 리뷰 (author: 004)
INSERT INTO skill_reviews (id, skill_id, reviewer_id, rating, comment, created_at, updated_at) VALUES
    (gen_random_uuid(), 'b0000000-0000-0000-0004-000000000001', 'a0000000-0000-0000-0000-000000000001', 5, 'NDA 검토 시간이 크게 단축되었습니다. 핵심 조항 하이라이팅이 정확해요.', NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0004-000000000001', 'a0000000-0000-0000-0000-000000000002', 4, '리스크 분석이 유용합니다. 한국 법률 특화 버전도 기대합니다.', NOW() - INTERVAL '18 days', NOW() - INTERVAL '18 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0004-000000000001', 'a0000000-0000-0000-0000-000000000005', 5, '스타트업에서 법률 검토 비용을 절약하는 데 큰 도움이 됩니다.', NOW() - INTERVAL '13 days', NOW() - INTERVAL '13 days');

-- Sprint Planning Assistant 리뷰 (author: 005)
INSERT INTO skill_reviews (id, skill_id, reviewer_id, rating, comment, created_at, updated_at) VALUES
    (gen_random_uuid(), 'b0000000-0000-0000-0005-000000000001', 'a0000000-0000-0000-0000-000000000001', 5, '스프린트 계획 회의 시간이 30% 줄었습니다.', NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0005-000000000001', 'a0000000-0000-0000-0000-000000000003', 4, '스토리 포인트 추정이 꽤 정확해요. 팀 벨로시티 데이터를 넣으면 더 좋아집니다.', NOW() - INTERVAL '16 days', NOW() - INTERVAL '16 days');

-- GitHub PR Reviewer 리뷰 (author: 003)
INSERT INTO skill_reviews (id, skill_id, reviewer_id, rating, comment, created_at, updated_at) VALUES
    (gen_random_uuid(), 'b0000000-0000-0000-0003-000000000001', 'a0000000-0000-0000-0000-000000000001', 5, 'PR 리뷰 품질이 확 올라갑니다. 라인별 코멘트가 정확해요.', NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0003-000000000001', 'a0000000-0000-0000-0000-000000000004', 4, '보안 취약점 탐지가 좋습니다. 커스텀 룰 추가 기능이 있으면 더 좋겠어요.', NOW() - INTERVAL '17 days', NOW() - INTERVAL '17 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0003-000000000001', 'a0000000-0000-0000-0000-000000000005', 4, '오픈소스 프로젝트에서 활용 중입니다.', NOW() - INTERVAL '12 days', NOW() - INTERVAL '12 days');

-- 나머지 스킬 리뷰 (각 2개씩)
INSERT INTO skill_reviews (id, skill_id, reviewer_id, rating, comment, created_at, updated_at) VALUES
    -- Data Analysis Prompt
    (gen_random_uuid(), 'b0000000-0000-0000-0001-000000000003', 'a0000000-0000-0000-0000-000000000004', 4, '데이터 분석 초보자에게 좋은 가이드입니다.', NOW() - INTERVAL '18 days', NOW() - INTERVAL '18 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0001-000000000003', 'a0000000-0000-0000-0000-000000000005', 4, '시각화 코드 제안이 실용적이에요.', NOW() - INTERVAL '14 days', NOW() - INTERVAL '14 days'),
    -- API Documentation Generator
    (gen_random_uuid(), 'b0000000-0000-0000-0001-000000000004', 'a0000000-0000-0000-0000-000000000001', 5, 'OpenAPI spec만 넣으면 바로 문서가 나와요.', NOW() - INTERVAL '15 days', NOW() - INTERVAL '15 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0001-000000000004', 'a0000000-0000-0000-0000-000000000003', 4, '예시 코드 품질이 높습니다.', NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days'),
    -- Meeting Notes Synthesizer
    (gen_random_uuid(), 'b0000000-0000-0000-0002-000000000002', 'a0000000-0000-0000-0000-000000000001', 4, '회의 후 정리 시간이 크게 줄었습니다.', NOW() - INTERVAL '19 days', NOW() - INTERVAL '19 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0002-000000000002', 'a0000000-0000-0000-0000-000000000004', 4, '액션 아이템 추출이 정확합니다.', NOW() - INTERVAL '14 days', NOW() - INTERVAL '14 days'),
    -- Codebase Navigator
    (gen_random_uuid(), 'b0000000-0000-0000-0002-000000000004', 'a0000000-0000-0000-0000-000000000001', 4, '레거시 코드 분석에 큰 도움이 됩니다.', NOW() - INTERVAL '13 days', NOW() - INTERVAL '13 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0002-000000000004', 'a0000000-0000-0000-0000-000000000003', 5, '대규모 모노레포 탐색에 최고입니다.', NOW() - INTERVAL '9 days', NOW() - INTERVAL '9 days'),
    -- Incident Response Guide
    (gen_random_uuid(), 'b0000000-0000-0000-0005-000000000003', 'a0000000-0000-0000-0000-000000000003', 4, 'SRE 팀에서 활용 중. 장애 대응 절차가 체계적이에요.', NOW() - INTERVAL '13 days', NOW() - INTERVAL '13 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0005-000000000003', 'a0000000-0000-0000-0000-000000000005', 5, '사후 분석 템플릿이 특히 좋습니다.', NOW() - INTERVAL '8 days', NOW() - INTERVAL '8 days'),
    -- Release Notes Generator
    (gen_random_uuid(), 'b0000000-0000-0000-0005-000000000002', 'a0000000-0000-0000-0000-000000000001', 4, '릴리즈 노트 작성 시간이 절반으로 줄었어요.', NOW() - INTERVAL '17 days', NOW() - INTERVAL '17 days'),
    (gen_random_uuid(), 'b0000000-0000-0000-0005-000000000002', 'a0000000-0000-0000-0000-000000000004', 4, 'Conventional Commits와 연동하면 더 좋습니다.', NOW() - INTERVAL '12 days', NOW() - INTERVAL '12 days');
