# Step 3: Craft Builder Core

## Meta
- PRD 참조: Section 7, Step 3 (Week 5-7)
- 선행 조건: Step 2 완료 (Auth + User Profile, Flyway V1~V3)
- 담당 Agent: backend, frontend
- Workflow: feature-dev

## 목표
Skill 도메인 모델, CRUD API, 버전 관리, SKILL.md import/export, 코드 에디터 기반 편집기 UI를 구현한다. Harness 도메인은 Phase 2로 이동하며, 이 단계에서는 **Skill에만 집중**한다.

## 범위 결정사항

### 포함 (In Scope)
- SKILL.md 포맷 ADR 및 파서
- Skill 도메인 모델 + CRUD + 버전 관리
- 코드 에디터(Monaco/CodeMirror) + 실시간 미리보기
- 컴포넌트 관리 (탭 + 텍스트 에디터)
- Presigned URL 기반 파일 업로드
- MVP 템플릿 3개

### 제외 (Out of Scope → Phase 2)
- Harness 도메인 (엔터티, API, UI 전체)
- 블록 기반 에디터 / 리치 텍스트 에디터
- 고급 템플릿 (4개 이상)
- embedding 생성 (Step 4b에서 ai-service가 처리)

---

## ADR (Architecture Decision Records)

### ADR-0006: skill-md-format
- **Task 3.0에서 최우선 작성**
- SKILL.md 포맷 명세: 지원 섹션 목록 (필수/선택)
- 파싱 방식: YAML frontmatter + Markdown body
- Anthropic/OpenAI SKILL.md 스탠다드와의 호환성 범위
- FileParserPort를 Application Layer에 정의, SkillMdParserAdapter를 Adapter Layer에 구현

### ADR-0007: version-control-strategy
- Semantic Versioning (major.minor.patch) 채택 근거
- 버전 생성 규칙: 자동 vs 수동
- 변경 이력(changelog) 관리 방식

---

## Tasks

### 3.0 ADR: SKILL.md Format (최우선)
- [ ] ADR-0006 작성: `docs/architecture/adr/ADR-0006-skill-md-format.md`
- [ ] SKILL.md 필수 섹션 정의
  - `title` (필수): 스킬 이름
  - `description` (필수): 스킬 설명
  - `version` (필수): 시맨틱 버전
  - `author` (필수): 작성자
  - `license` (필수): 라이선스 유형
  - `category` (필수): 도메인 카테고리
  - `tags` (선택): 태그 목록
  - `model_compatibility` (선택): 호환 모델 목록
  - `components` (필수): Prompt/Context/Tool/Output 블록
- [ ] SKILL.md 선택 섹션 정의
  - `examples` (선택): 사용 예시
  - `test_cases` (선택): 검증 케이스
  - `dependencies` (선택): 의존 스킬
  - `changelog` (선택): 변경 이력
- [ ] 파싱 구조 결정: YAML frontmatter (메타데이터) + Markdown body (컴포넌트)
- [ ] Anthropic/OpenAI SKILL.md 스탠다드와 호환성 매핑 테이블
- [ ] ADR-0007 작성: `docs/architecture/adr/ADR-0007-version-control-strategy.md`

### 3.1 Domain Layer
- [ ] Skill 엔터티
  - id, authorId, title, description, categoryId, tags, version, status
  - skillMd (원본 SKILL.md 텍스트)
  - license, qualityScore, avgRating
  - embedding: `List<Float>?` (nullable, Step 3에서는 null 저장, Step 4b에서 ai-service가 생성)
  - thumbnailUrl
  - createdAt, updatedAt
- [ ] SkillVersion 엔터티 (id, skillId, version, content, changelog, createdAt)
- [ ] SkillComponent 엔터티 (id, skillId, type[PROMPT/CONTEXT/TOOL/OUTPUT], content, orderIndex)
- [ ] QualityScore Value Object (score: Double, breakdown: Map)
- [ ] SkillLicense enum
  - FREE_OPEN, FREE_NO_MODIFY, FREE_NON_COMMERCIAL
  - PAID_PERSONAL, PAID_COMMERCIAL, CUSTOM
- [ ] SkillStatus enum (DRAFT, PUBLISHED, ARCHIVED)
- [ ] ComponentType enum (PROMPT, CONTEXT, TOOL, OUTPUT)
- [ ] SkillDomainService
  - 버전 관리 규칙 (시맨틱 버전 증가, 변경 유형별 bump 전략)
  - 상태 전이 로직 (DRAFT → PUBLISHED → ARCHIVED, PUBLISHED → DRAFT 허용 여부)
  - 게시 전 필수 조건 검증 (필수 컴포넌트 존재 여부)
- [ ] QualityValidationService (기본 품질 검증: 필수 필드, 최소 길이, 포맷)
- [ ] Domain Exceptions
  - SkillNotFoundException
  - InvalidSkillStateException
  - VersionConflictException
  - InvalidComponentException

### 3.2 Application Layer
- [ ] **Use Cases**
  - CreateSkillUseCase (템플릿 기반 생성 포함)
  - UpdateSkillUseCase
  - GetSkillUseCase / ListMySkillsUseCase
  - PublishSkillUseCase (DRAFT → PUBLISHED 상태 전이)
  - ArchiveSkillUseCase
  - CreateVersionUseCase (새 버전 스냅샷 생성)
  - ImportSkillMdUseCase (SKILL.md 파일 → Skill 도메인 변환)
  - ExportSkillMdUseCase (Skill 도메인 → SKILL.md 파일 생성)
  - ManageComponentUseCase (컴포넌트 CRUD)
  - GenerateUploadUrlUseCase (presigned URL 발급)
- [ ] **Output Ports (Adapter가 구현할 인터페이스)**
  - SkillRepository: Skill CRUD, 버전 조회
  - SkillVersionRepository: 버전 이력 관리
  - FileStoragePort: presigned URL 생성, 파일 삭제
  - FileParserPort: SKILL.md 파싱/생성 (Hexagonal 원칙: Domain/Application은 파싱 결과만 수신)

### 3.3 Adapter Layer
- [ ] **Web Adapter (Input)**
  - SkillController (`/api/v1/skills/*`)
    - POST /api/v1/skills (생성)
    - GET /api/v1/skills/my (내 스킬 목록)
    - GET /api/v1/skills/{id} (상세 조회)
    - PUT /api/v1/skills/{id} (수정)
    - POST /api/v1/skills/{id}/publish (게시)
    - POST /api/v1/skills/{id}/archive (보관)
    - POST /api/v1/skills/{id}/versions (새 버전)
    - GET /api/v1/skills/{id}/versions (버전 이력)
    - POST /api/v1/skills/import (SKILL.md 가져오기)
    - GET /api/v1/skills/{id}/export (SKILL.md 내보내기)
  - SkillComponentController (`/api/v1/skills/{skillId}/components/*`)
    - POST, GET, PUT, DELETE
  - FileUploadController (`/api/v1/files/upload-url`)
    - POST (presigned URL 발급)
  - Request/Response DTO + Validation
- [ ] **Persistence Adapter (Output)**
  - SkillJpaEntity + SkillVersionJpaEntity + SkillComponentJpaEntity
  - JPA Entity <-> Domain Model 매퍼 (양방향)
  - SkillJpaRepository (Spring Data JPA)
  - SkillRepositoryAdapter (SkillRepository Port 구현)
  - SkillVersionRepositoryAdapter
- [ ] **File Parser Adapter (Output)**
  - SkillMdParserAdapter (FileParserPort 구현)
    - YAML frontmatter 파싱 (SnakeYAML 또는 kotlinx-serialization)
    - Markdown body 파싱 (섹션별 컴포넌트 추출)
    - Domain Model -> SKILL.md 텍스트 생성
- [ ] **File Storage Adapter (Output)**
  - S3StorageAdapter (FileStoragePort 구현)
    - Presigned URL 생성 (PUT: 업로드, GET: 다운로드)
    - 파일 크기 제한 검증 (config 기반, 기본 10MB)
    - 허용 확장자 검증 (이미지: jpg, png, webp / 문서: md, txt)
    - 로컬 개발: MinIO 사용

### 3.4 Database (Flyway Migrations)
- [ ] **V4**: `V4__create_pgvector_extension.sql`
  - `CREATE EXTENSION IF NOT EXISTS vector;`
  - PGVector 선행 설치 (embedding 컬럼 사용 준비)
- [ ] **V5**: `V5__create_categories_table.sql`
  - categories 테이블 (id, name, slug, description, parentId, orderIndex)
  - 시드 데이터 INSERT (Prompt Engineering, Context Building, Tool Integration, Domain Specific, Workflow Automation 등)
- [ ] **V6**: `V6__create_skills_table.sql`
  - skills 테이블
  - embedding 컬럼: `vector(1536)` nullable (Step 4b에서 채움)
  - author_id FK → users
  - category_id FK → categories
  - status enum, license enum
  - quality_score JSONB nullable
  - created_at, updated_at 타임스탬프
  - 인덱스: author_id, category_id, status, created_at
- [ ] **V7**: `V7__create_skill_versions_table.sql`
  - skill_versions 테이블 (id, skill_id FK, version, content, changelog, created_at)
  - UNIQUE(skill_id, version)
  - 인덱스: skill_id + created_at DESC
- [ ] **V8**: `V8__create_skill_components_and_tags.sql`
  - skill_components 테이블 (id, skill_id FK, type, content, order_index)
  - skill_tags 조인 테이블 (skill_id, tag)
  - 인덱스: skill_id (components), skill_id + tag (tags)

### 3.5 Frontend
- [ ] **스킬 목록 페이지** (`/dashboard/skills`)
  - 내 스킬 목록 (카드형, 상태 뱃지)
  - 필터: 상태별 (DRAFT/PUBLISHED/ARCHIVED)
  - 정렬: 최신순, 이름순
  - 새 스킬 만들기 버튼 → 템플릿 선택 모달
- [ ] **템플릿 선택** (MVP 3개)
  - Prompt Engineering: 단일 프롬프트 스킬 템플릿
  - Context Builder: 컨텍스트 설정 중심 스킬 템플릿
  - Tool Integration: 외부 도구 연동 스킬 템플릿
  - 빈 스킬(Blank)도 선택 가능
- [ ] **스킬 편집기** (`/dashboard/skills/[id]/edit`)
  - 코드 에디터 (Monaco Editor 또는 CodeMirror 6)
    - SKILL.md 직접 편집
    - 구문 하이라이팅 (YAML + Markdown)
  - 실시간 미리보기 패널 (split view)
    - SKILL.md 렌더링 결과 표시
    - 오류/경고 표시 (필수 필드 누락 등)
  - 컴포넌트 관리 탭 (Prompt / Context / Tool / Output)
    - 각 탭에서 텍스트 에디터로 컴포넌트 편집
    - 탭 추가/삭제
  - 메타데이터 사이드패널
    - 제목, 설명, 카테고리, 태그
    - 라이선스 선택 드롭다운
    - 썸네일 업로드 (presigned URL)
- [ ] **버전 이력 UI** (`/dashboard/skills/[id]/versions`)
  - 버전 목록 (타임라인 형태)
  - 버전별 changelog 표시
  - 특정 버전 내용 보기
- [ ] **SKILL.md Import/Export UI**
  - Import: 파일 업로드 또는 텍스트 붙여넣기
  - Export: .md 파일 다운로드

### 3.6 ErrorCode + i18n
- [ ] CraftErrorCode enum (CR0001~)
  - CR0001: SKILL_NOT_FOUND
  - CR0002: INVALID_SKILL_STATE
  - CR0003: VERSION_CONFLICT
  - CR0004: INVALID_COMPONENT
  - CR0005: SKILL_MD_PARSE_ERROR
  - CR0006: FILE_UPLOAD_ERROR
  - CR0007: FILE_SIZE_EXCEEDED
  - CR0008: FILE_TYPE_NOT_ALLOWED
  - CR0009: REQUIRED_FIELD_MISSING
  - CR0010: PUBLISH_REQUIREMENT_NOT_MET
- [ ] messages.properties / messages_ko.properties (craft 관련)

---

## Harness 개선
- [ ] `docs/architecture/containers.md` 업데이트 (craft 모듈)
- [ ] ADR-0006: skill-md-format (Task 3.0에서 작성)
- [ ] ADR-0007: version-control-strategy (Task 3.0에서 작성)
- [ ] `docs/api/guides/errors.md` (에러 코드 목록 추가)
- [ ] `docs/api/guides/skill-api.md` (Skill API 사용 가이드)
- [ ] `docs/troubleshooting/` skill 관련 문서 추가

---

## 검증
- [ ] **Unit Tests**
  - SkillDomainService: 버전 관리 규칙, 상태 전이 로직
  - QualityValidationService: 필수 필드, 포맷 검증
  - SkillLicense/SkillStatus: enum 동작
  - Domain Model: 불변 조건 검증
- [ ] **Integration Tests (Testcontainers)**
  - Skill CRUD API (생성 → 조회 → 수정 → 게시 → 보관)
  - SKILL.md 파싱/생성 (SkillMdParserAdapter)
  - 버전 생성 + 이력 조회
  - 컴포넌트 CRUD
  - 파일 스토리지 (MinIO Testcontainer)
  - Flyway 마이그레이션 정상 실행
- [ ] **수동 검증**
  - 로그인 → 템플릿 선택 → 스킬 생성 → 편집기에서 편집 → 컴포넌트 추가 → 버전 저장 → SKILL.md 내보내기 → 다시 가져오기
  - 모든 API가 `/api/v1/skills/*` 경로 + ApiResponse 포맷 준수
- [ ] **Dogfooding (UX 검증)**
  - Step 3 완료 후 직접 스킬 5개 생성
    1. 코드 리뷰 스킬 (Prompt Engineering 템플릿)
    2. 프로젝트 컨텍스트 스킬 (Context Builder 템플릿)
    3. API 테스트 자동화 스킬 (Tool Integration 템플릿)
    4. 빈 템플릿에서 자유 작성 스킬
    5. SKILL.md import로 생성한 스킬
  - 발견된 UX 문제 정리 → Step 5 또는 Phase 2 백로그에 추가

---

## 의존성 및 설정 변경 예상

### Backend 신규 의존성
- `org.flywaydb:flyway-core` (이미 Step 1에서 추가 예상)
- `com.pgvector:pgvector` (PGVector JDBC 지원)
- `org.yaml:snakeyaml` (SKILL.md YAML frontmatter 파싱, Spring Boot 내장 여부 확인)
- `software.amazon.awssdk:s3` (Presigned URL, 또는 Spring Cloud AWS)

### Frontend 신규 의존성
- `@monaco-editor/react` 또는 `@codemirror/view` + 관련 확장 (코드 에디터)
- `react-markdown` + `remark-gfm` (SKILL.md 미리보기 렌더링)

### 설정 파일
- `application.yml`: S3/MinIO 설정, 파일 업로드 제한값
- Docker Compose: MinIO 서비스 추가 (로컬 개발용)

---

## 실행 순서 가이드
1. **Task 3.0**: ADR 작성 (SKILL.md 포맷 + 버전 전략 확정)
2. **Task 3.4**: DB 마이그레이션 (테이블 선행 생성)
3. **Task 3.1**: Domain Layer (순수 Kotlin 모델)
4. **Task 3.2**: Application Layer (Use Case + Port)
5. **Task 3.3**: Adapter Layer (JPA, Parser, Storage, Controller)
6. **Task 3.6**: ErrorCode + i18n
7. **Task 3.5**: Frontend (API 완성 후)
8. **검증**: Unit → Integration → 수동 → Dogfooding
