# C4 Container Diagram

## 시스템 구성

```mermaid
C4Container
  title AI Craft Hub - Container Diagram

  Person(user, "사용자", "도메인 전문가 / 스킬 소비자")

  System_Boundary(aicrafthub, "AI Craft Hub") {
    Container(web, "Web App", "Next.js 16", "마켓플레이스 웹 (App Router)")
    Container(api, "API Server", "Spring Boot 4 + Kotlin", "Hexagonal Architecture")
    Container(ai, "AI Service", "FastAPI + Python", "품질 분석, 추천, LLM 통합")

    ContainerDb(db, "PostgreSQL 18", "pgvector", "사용자, 스킬, 버전, 리뷰")
    ContainerDb(redis, "Redis 8", "", "세션, 토큰, 캐시")
    ContainerDb(s3, "MinIO / S3", "", "파일 스토리지 (썸네일, SKILL.md)")
  }

  Rel(user, web, "HTTPS")
  Rel(web, api, "REST API", "/api/v1/*")
  Rel(api, db, "JDBC", "PostgreSQL")
  Rel(api, redis, "Redis Protocol")
  Rel(api, s3, "S3 API", "Presigned URL")
  Rel(api, ai, "REST API", "/api/v1/analyze")
  Rel(web, s3, "Direct Upload", "Presigned URL PUT")
```

## 모듈 구성 (API Server)

```
com.aicrafthub/
├── common/          공유 인프라 (BaseEntity, ErrorCode, ApiResponse, GlobalExceptionHandler)
├── auth/            인증 모듈 (JWT, OAuth2, User Profile)
│   ├── domain/      User, Email, Password, UserId, UserDomainService
│   ├── application/ RegisterUseCase, LoginUseCase, ProfileUseCase ...
│   └── adapter/     JPA, JWT, Redis, OAuth2, Web Controller
└── craft/           스킬 빌더 모듈 (Step 3)
    ├── domain/      Skill, SkillVersion, SkillComponent, Category, SemanticVersion
    ├── application/ CreateSkill, PublishSkill, ImportExport, ManageComponent ...
    └── adapter/     JPA, S3 Storage, SKILL.md Parser, Web Controller
```

## 모듈 간 의존성

- `craft` → `common` (ErrorCode, BaseEntity, ApiResponse)
- `craft` ↛ `auth` (직접 의존 금지, authorId는 UUID로 전달)
- `auth` → `common`
