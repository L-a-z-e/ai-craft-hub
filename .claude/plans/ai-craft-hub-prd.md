# AI Craft Hub - PRD (Product Requirements Document)

## Context

AI 시대에 직업 불안(FOBO)을 느끼는 사람들이 급증하는 가운데(근로자 51% 우려), 2026년은 Prompt → Context → **Harness Engineering**으로 진화한 해이다. 동일 모델도 harness에 따라 42%→78% 성능 차이를 보이며, SKILL.md 오픈 스탠다드가 Anthropic·OpenAI 양사에서 채택되었다.

기존 SkillsMP(35만+ 스킬)는 GitHub 크롤러 수준으로 품질 관리가 없고, 개발자 전용이며, 스킬을 발전시키는 도구가 없다. 기존 업스킬링 플랫폼(Coursera 등)은 수동적 강의 수강 모델이다.

**AI Craft Hub**는 이 갭을 메운다: 다양한 도메인 전문가들이 본인만의 AI 활용 체계(harness/skill)를 **구축·검증·공유·거래·발전**시키는 플랫폼.

---

## 1. 서비스 비전

### 4대 핵심 기능

| 기능 | 설명 | Phase |
|------|------|:-----:|
| **Craft Builder** | 템플릿 기반 스킬/하네스 생성 에디터, 버전관리, SKILL.md 호환 | MVP |
| **Craft Market** | 검증된 스킬 검색·공유·거래, 도메인별 카테고리 | MVP (무료), Phase 2 (유료) |
| **Craft Lab** | AI 스킬 조합/최적화 제안, A/B 테스트 | Phase 2 |
| **Craft Community** | 도메인 전문가 네트워크, 협업 스킬 개발 | Phase 2 |

### 핵심 차별점 (vs SkillsMP, 기존 업스킬링)
1. **Quality Gate** — AI 자동 검증 + 커뮤니티 리뷰 (SkillsMP에 없음)
2. **Harness-first** — 개별 프롬프트가 아닌 체계(Harness) 구축, SKILL.md 호환
3. **한국어 도메인 전문성** — 한국 산업/직무 맥락 특화 스킬
4. **저작권 보호** — 워터마크, 라이선스 관리, 불법 공유 방지 체계

---

## 2. 기술 스택 (최신 LTS 기준, 2026.03)

### 버전 정책
모든 기술은 **최신 LTS(Long-Term Support)** 또는 **최신 Stable** 버전을 사용한다.

| 기술 | 버전 | 유형 | 비고 |
|------|------|------|------|
| **Java** | 25 | LTS | 2025.09 릴리스, 최신 LTS |
| **Kotlin** | 2.2+ | Stable | Spring Boot 4 baseline |
| **Spring Boot** | 4.0.x | GA | 2025.11 릴리스, Spring Framework 7 |
| **Node.js** | 24.x | LTS (Krypton) | 2026.02 LTS 승격 |
| **Next.js** | 16.x | LTS | 2026.03 최신 |
| **React** | 19.x | Stable | Next.js 16 기본 포함 |
| **PostgreSQL** | 18.x | Stable | 18.3 (2026.02 릴리스) |
| **Redis** | 8.x | Stable | 최신 안정 버전 |
| **Python** | 3.13+ | Stable | AI 서비스용 |

### Frontend

| 구분 | 기술 | 이유 |
|------|------|------|
| Web | **Next.js 16 (App Router)** | SEO 필수 (마켓플레이스), RSC, SSR/ISR |
| Styling | **Tailwind CSS 4** | 기존 경험 활용, 성능 개선된 v4 |
| State | **Zustand + TanStack Query v5** | 경험 활용, 서버/클라이언트 상태 분리 |
| 모노레포 | **Turborepo** | web·mobile 간 타입·로직·API 클라이언트 공유 |
| Mobile | *아래 별도 비교표 참조* | |

### Mobile 크로스플랫폼 프레임워크 비교

| 항목 | React Native (Expo SDK 55) | Flutter 3.x | Kotlin Multiplatform (KMP) |
|------|---------------------------|-------------|---------------------------|
| **시장점유율** | 35~42% | 46% (1위) | 7→23% (급성장) |
| **언어** | TypeScript (웹과 동일) | Dart (별도 학습) | Kotlin (백엔드와 동일) |
| **코드 공유** | 웹과 60~70% 공유 가능 | 웹과 공유 불가 (별도 코드베이스) | 백엔드와 비즈니스 로직 공유 |
| **성능 (Cold Start)** | ~350ms (Hermes) | ~250ms (AOT + Impeller) | 네이티브 수준 |
| **UI 일관성** | 플랫폼 네이티브 UI | 자체 렌더링 (픽셀 퍼펙트) | 네이티브 UI |
| **생태계** | npm 생태계 활용 | pub.dev (성숙) | Maven/Gradle (성숙) |
| **SEO (웹)** | Expo Router 웹 지원 (제한적) | Flutter Web (SEO 약함) | N/A (네이티브 전용) |
| **학습 비용** | 낮음 (React 경험 재사용) | 중간 (Dart 학습 필요) | 중간 (Kotlin은 있지만 KMP 패턴 학습) |
| **고용/협업** | 쉬움 (JS 생태계 최대) | 보통 | 어려움 (아직 니치) |
| **대표 사례** | Shopify, Discord, Meta | Google Pay, BMW, Nubank | Netflix, Cash App, Duolingo |
| **마켓플레이스 적합성** | 높음 (SEO+앱 동시) | 중간 (SEO 약점) | 낮음 (웹 지원 미약) |

**추천: React Native (Expo SDK 55)**
- **이유**: 마켓플레이스는 SEO가 핵심 → Next.js 16 웹이 메인, 모바일은 보조. TS 단일 언어로 웹·앱·공유 패키지 통합. Flutter는 Dart 학습 + 웹 SEO 약점이 치명적. KMP는 웹 지원이 미약.
- **Trade-off**: 네이티브 성능·UI 일관성은 Flutter/KMP 대비 약간 열위. 하지만 마켓플레이스 특성상 복잡한 네이티브 인터랙션보다 콘텐츠 표시가 주요 기능이므로 큰 문제 아님.

### Backend

| 구분 | 기술 | 이유 |
|------|------|------|
| 주 서버 | **Spring Boot 4.0.x + Kotlin 2.2** (Java 25 LTS) | 숙련 스택 + 최신 LTS |
| AI 서비스 | **FastAPI + Python 3.13** | AI/ML 생태계 필수 |
| API | **REST + WebSocket (STOMP)** | 실시간 알림 |
| 인증 | **Spring Security 7 + JWT + OAuth2** | 카카오·구글 소셜 로그인 |

### Data

| 구분 | 기술 | 이유 |
|------|------|------|
| 주 DB | **PostgreSQL 18 + PGVector** | 최신 LTS, 벡터 검색 통합 |
| 캐시 | **Redis 8** | 세션, 캐시, 실시간 랭킹 |
| 검색 | PostgreSQL FTS → Phase 2에서 **OpenSearch** | AWS 호환, 한국어 nori |
| 파일 | **AWS S3** (로컬: MinIO) | AWS 배포 기준 |
| 메시지큐 | Phase 2에서 **Amazon SQS** → Phase 3에서 **Kafka** | 단계별 복잡도 관리 |

---

## 3. 아키텍처: Hexagonal (Ports & Adapters)

### 왜 Hexagonal인가?
- **비즈니스 로직 보호**: 도메인 로직이 인프라(DB, 외부 API)에 의존하지 않음
- **테스트 용이성**: Port 인터페이스로 mock 교체 쉬움
- **기술 교체 유연성**: DB 변경, 외부 서비스 교체 시 Adapter만 수정
- **마켓플레이스 특성**: 결제 PG, AI API, 소셜 로그인 등 외부 의존성이 많아 Adapter 분리 필수

### 모듈별 Hexagonal 구조

```
server/src/main/kotlin/com/crafthub/
├── craft/                          # 📦 Craft 도메인 모듈
│   ├── domain/                     # 🔵 Core Domain (순수 Kotlin, 프레임워크 의존 없음)
│   │   ├── model/                  # Entity, Value Object
│   │   │   ├── Skill.kt
│   │   │   ├── Harness.kt
│   │   │   ├── SkillVersion.kt
│   │   │   └── QualityScore.kt
│   │   ├── service/                # Domain Service (비즈니스 규칙)
│   │   │   ├── SkillDomainService.kt
│   │   │   └── QualityValidationService.kt
│   │   └── exception/              # Domain Exception
│   │
│   ├── application/                # 🟢 Application Layer (Use Cases)
│   │   ├── port/
│   │   │   ├── input/              # Primary Ports (Driving)
│   │   │   │   ├── CreateSkillUseCase.kt
│   │   │   │   ├── PublishSkillUseCase.kt
│   │   │   │   └── SearchSkillUseCase.kt
│   │   │   └── output/             # Secondary Ports (Driven)
│   │   │       ├── SkillRepository.kt
│   │   │       ├── SkillSearchPort.kt
│   │   │       ├── AIAnalyzerPort.kt
│   │   │       └── FileStoragePort.kt
│   │   └── service/                # Use Case 구현
│   │       ├── SkillCommandService.kt
│   │       └── SkillQueryService.kt
│   │
│   └── adapter/                    # 🟠 Adapters (Infrastructure)
│       ├── input/                  # Primary Adapters (Driving)
│       │   ├── web/                # REST Controller
│       │   │   ├── SkillController.kt
│       │   │   ├── dto/request/
│       │   │   └── dto/response/
│       │   └── websocket/          # WebSocket Handler
│       └── output/                 # Secondary Adapters (Driven)
│           ├── persistence/        # DB Adapter
│           │   ├── SkillJpaRepository.kt
│           │   ├── SkillRepositoryAdapter.kt
│           │   └── entity/         # JPA Entity (DB 매핑용)
│           ├── ai/                 # AI Service Adapter
│           │   └── AIAnalyzerAdapter.kt
│           ├── storage/            # S3 Adapter
│           │   └── S3StorageAdapter.kt
│           └── search/             # 검색 Adapter
│               └── PgSearchAdapter.kt
│
├── auth/                           # 📦 Auth 도메인 모듈 (동일 구조)
├── market/                         # 📦 Market 도메인 모듈
├── review/                         # 📦 Review 도메인 모듈
└── common/                         # 공통 (config, security, exception handler)
```

### 의존성 방향 (Hexagonal 핵심 규칙)

```
  Adapter(Input)  →  Application(UseCase)  →  Domain
       ↑                    ↓
       └──── Adapter(Output) ←──── Port(Output)

  * Domain은 아무것에도 의존하지 않음
  * Application은 Domain에만 의존
  * Adapter는 Application의 Port를 구현
```

---

## 4. 배포 환경: Local → Staging → Production

### 3-Tier 환경 전략

| 환경 | 인프라 | 목적 | 비용 |
|------|--------|------|------|
| **Local** | Docker Compose | 개발/디버깅 | 무료 |
| **Staging** | K8s (k3s or minikube → EKS) | 통합 테스트, QA | 저비용 |
| **Production** | AWS (ECS Fargate + 관리형 서비스) | 실 서비스 | 운영 비용 |

### Local 환경

```yaml
# docker-compose.yml
services:
  api:          # Spring Boot 4 (Kotlin)
  ai-service:   # FastAPI (Python)
  web:          # Next.js 16 (dev server)
  postgres:     # PostgreSQL 18 + PGVector
  redis:        # Redis 8
  minio:        # S3 호환 로컬 스토리지
  mailhog:      # 로컬 이메일 테스트
```

### Staging 환경 (Kubernetes)

```
K8s Cluster (k3s 또는 EKS)
├── Namespace: staging
│   ├── Deployment: api (Spring Boot) × 1 replica
│   ├── Deployment: ai-service (FastAPI) × 1 replica
│   ├── Deployment: web (Next.js) × 1 replica
│   ├── StatefulSet: postgres (또는 RDS)
│   ├── StatefulSet: redis (또는 ElastiCache)
│   ├── Ingress: Nginx Ingress Controller
│   └── ConfigMap/Secret: 환경별 설정
├── Helm Charts: 환경별 values 파일로 관리
└── ArgoCD 또는 GitHub Actions: GitOps 배포
```

### Production 환경 (AWS)

```
┌─────────────────────────────────────────────────────────────┐
│  AWS Cloud                                                   │
│                                                              │
│  ┌─────────────┐    ┌───────────────────────────────────┐   │
│  │ Route 53    │───→│ CloudFront (CDN)                   │   │
│  │ (DNS)       │    │ ├── Next.js (Vercel 또는 Amplify)  │   │
│  └─────────────┘    │ └── Static Assets (S3)             │   │
│                     └───────────────┬───────────────────┘   │
│                                     │                        │
│  ┌──────────────────────────────────┴────────────────────┐  │
│  │ ALB (Application Load Balancer)                        │  │
│  │ ├── /api/* → ECS Fargate (Spring Boot)                │  │
│  │ └── /ai/*  → ECS Fargate (FastAPI)                    │  │
│  └──────────────────────────────────┬────────────────────┘  │
│                                     │                        │
│  ┌──────────────────────────────────┴────────────────────┐  │
│  │ ECS Fargate Cluster                                    │  │
│  │ ├── Service: api (Spring Boot) - Auto Scaling          │  │
│  │ │   └── Task: 2 vCPU, 4GB RAM × 2~4 tasks            │  │
│  │ └── Service: ai-service (FastAPI) - Auto Scaling       │  │
│  │     └── Task: 1 vCPU, 2GB RAM × 1~2 tasks            │  │
│  └───────────────────────────────────────────────────────┘  │
│                                                              │
│  ┌──────────────┐ ┌──────────────┐ ┌──────────────────┐    │
│  │ RDS          │ │ ElastiCache  │ │ S3               │    │
│  │ PostgreSQL 18│ │ Redis 8      │ │ (파일 저장)       │    │
│  │ + PGVector   │ │              │ │                   │    │
│  │ Multi-AZ     │ │              │ │                   │    │
│  └──────────────┘ └──────────────┘ └──────────────────┘    │
│                                                              │
│  ┌──────────────┐ ┌──────────────┐ ┌──────────────────┐    │
│  │ ECR          │ │ Secrets Mgr  │ │ CloudWatch       │    │
│  │ (컨테이너    │ │ (시크릿)      │ │ (모니터링/로그)   │    │
│  │  레지스트리)  │ │              │ │                   │    │
│  └──────────────┘ └──────────────┘ └──────────────────┘    │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ VPC                                                    │  │
│  │ ├── Public Subnet: ALB, NAT Gateway                   │  │
│  │ ├── Private Subnet: ECS Tasks, RDS, ElastiCache       │  │
│  │ └── Security Groups: 최소 권한 원칙                    │  │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

### IaC (Infrastructure as Code)
- **Terraform** (또는 AWS CDK): 인프라 프로비저닝
- **GitHub Actions**: CI/CD 파이프라인
  - PR → Build → Test → Staging 자동 배포
  - main merge → Production 배포 (수동 승인)

---

## 5. 저작권 보호 및 불법 공유 방지

### 문제 정의
스킬/하네스는 텍스트 기반 디지털 콘텐츠로 복사·공유가 매우 쉬움. 유료 스킬의 불법 공유를 방지해야 함.

### 다층 보호 전략

| 계층 | 방법 | 설명 |
|------|------|------|
| **1. 라이선스 체계** | Creative Commons + 커스텀 라이선스 | 작성자가 라이선스 선택 (무료 공유, 비상업적, 유료 전용 등) |
| **2. 접근 제어** | 서버사이드 렌더링 + API 게이트 | 유료 스킬은 전체 내용을 클라이언트에 전송하지 않음. 프리뷰(20%)만 공개, 구매 후 전체 접근 |
| **3. 디지털 워터마크** | PromptCARE 기반 비가시 워터마크 | 스킬 텍스트에 구매자 ID를 인코딩한 비가시 워터마크 삽입. 유출 시 출처 추적 가능 |
| **4. 사용 추적** | API 기반 스킬 호출 | 스킬을 직접 다운로드 대신 API로 호출하는 옵션 제공 (Phase 2). 사용량 모니터링 |
| **5. 신고/제재** | 커뮤니티 신고 + 자동 탐지 | 중복 스킬 자동 탐지 (벡터 유사도), 신고 시스템, 위반 시 계정 제재 |
| **6. 법적 보호** | 이용약관 + DMCA 절차 | 서비스 이용약관에 저작권 조항 명시, DMCA takedown 절차 마련 |

### MVP 적용 범위
- Phase 1: 라이선스 체계 + 접근 제어 + 기본 신고 시스템
- Phase 2: 디지털 워터마크 + 중복 탐지 + API 호출 방식
- Phase 3: 고급 포렌식 + 법적 절차 자동화

### 기술적 구현 (Phase 1)

```kotlin
// 라이선스 enum
enum class SkillLicense {
    FREE_OPEN,           // 무료, 수정/재배포 허용
    FREE_NO_MODIFY,      // 무료, 수정 불가
    FREE_NON_COMMERCIAL, // 무료, 비상업적 사용만
    PAID_PERSONAL,       // 유료, 개인 사용
    PAID_COMMERCIAL,     // 유료, 상업적 사용 포함
    CUSTOM               // 커스텀 라이선스 (별도 텍스트)
}

// 접근 제어: 유료 스킬은 프리뷰만 제공
// GET /api/skills/{id} → 프리뷰 (제목, 설명, 구조 개요, 평점)
// GET /api/skills/{id}/full → 구매자만 접근 가능 (JWT 검증)
```

---

## 6. 데이터 모델 (핵심 엔터티)

| 엔터티 | 핵심 필드 | 비고 |
|--------|----------|------|
| **User** | id, email, nickname, provider(KAKAO/GOOGLE), domains[], reputation_score | 소셜 로그인 |
| **Skill** | id, author_id, title, content(JSONB), skill_md, category_id, tags[], version, status, quality_score, license, embedding(VECTOR), avg_rating | PGVector 유사검색 |
| **SkillVersion** | id, skill_id, version, content, changelog | 버전 이력 |
| **SkillReview** | id, skill_id, reviewer_id, rating(1~5), comment | 커뮤니티 검증 |
| **SkillComponent** | id, skill_id, type(PROMPT/CONTEXT/TOOL/OUTPUT), content | 스킬 구성요소 |
| **Harness** | id, author_id, title, domain, skills(JSONB), workflow(JSONB) | 스킬 조합 체계 |
| **Category** | id, name, slug, parent_id (2단계) | 도메인 카테고리 |
| **SkillUsageLog** | id, user_id, skill_id, action(VIEW/DOWNLOAD/FORK) | 사용 추적 |
| **SkillReport** | id, reporter_id, skill_id, reason, status | 불법 공유 신고 |
| **Transaction** | *(Phase 2)* buyer_id, seller_id, amount, platform_fee | 유료 거래 |

---

## 7. 개발 로드맵

### Phase 1: MVP (12주)

#### Step 0. Foundation (코드 작성 전 기반 수립)
- **계획 상세**: `.claude/plans/step-0-foundation.md`
- **진행 추적**: `.claude/sessions/step-0-foundation.md`
- **결정 기록**: `.claude/contexts/step-0-foundation.md`

#### Step 1. 프로젝트 부트스트래핑 (Week 1-2)
- **계획 상세**: `.claude/plans/step-1-bootstrap.md`
- **진행 추적**: `.claude/sessions/step-1-bootstrap.md`
- **결정 기록**: `.claude/contexts/step-1-bootstrap.md`
- [ ] GitHub 레포 생성, Turborepo 모노레포 초기화
- [ ] Spring Boot 4.0.x + Kotlin 2.2 + Java 25 프로젝트 (Hexagonal 구조)
- [ ] Next.js 16 프로젝트 (apps/web)
- [ ] Expo SDK 55 프로젝트 (apps/mobile) — 기본 셋업만
- [ ] Docker Compose (PostgreSQL 18 + PGVector + Redis 8 + MinIO)
- [ ] CI/CD (GitHub Actions)
- [ ] CLAUDE.md 하네스 구성
- [ ] Terraform 기본 구조 (AWS 인프라 코드)

#### Step 2. 인증 + 사용자 프로필 (Week 3-4)
- **계획 상세**: `.claude/plans/step-2-auth.md`
- **진행 추적**: `.claude/sessions/step-2-auth.md`
- **결정 기록**: `.claude/contexts/step-2-auth.md`
- [ ] 카카오 OAuth2 + 구글 OAuth2 + 이메일 회원가입
- [ ] JWT 발급/갱신 (Spring Security 7)
- [ ] 사용자 프로필 (전문 분야, 바이오, 아바타)
- [ ] 로그인/회원가입/프로필 웹 페이지 (Next.js 16)

#### Step 3. Craft Builder - 핵심 (Week 5-7)
- **계획 상세**: `.claude/plans/step-3-craft-builder.md`
- **진행 추적**: `.claude/sessions/step-3-craft-builder.md`
- **결정 기록**: `.claude/contexts/step-3-craft-builder.md`
- [ ] Skill 도메인 모델 (Hexagonal: Domain → Port → Adapter)
- [ ] 스킬 CRUD API + 버전 관리
- [ ] 도메인별 템플릿 시스템 (5~10개)
- [ ] 구조화된 프롬프트 편집기 (웹 에디터 UI)
- [ ] SKILL.md 포맷 가져오기/내보내기
- [ ] 스킬 컴포넌트 관리 (Prompt, Context, Tool, Output)
- [ ] 라이선스 선택 시스템

#### Step 4. Craft Market + 품질 검증 (Week 8-10)
- **계획 상세**: `.claude/plans/step-4-craft-market.md`
- **진행 추적**: `.claude/sessions/step-4-craft-market.md`
- **결정 기록**: `.claude/contexts/step-4-craft-market.md`
- [ ] 스킬 게시/검색/필터링 API
- [ ] AI 자동 품질 점수 (FastAPI + Claude API)
- [ ] PGVector 유사 스킬 추천 + 중복 탐지
- [ ] 커뮤니티 리뷰/평점 시스템
- [ ] 마켓 메인, 카테고리 브라우징, 검색 UI
- [ ] 유료 스킬 접근 제어 (프리뷰 vs 전체)
- [ ] 불법 공유 신고 시스템

#### Step 5. 통합 + 배포 (Week 11-12)
- **계획 상세**: `.claude/plans/step-5-integration.md`
- **진행 추적**: `.claude/sessions/step-5-integration.md`
- **결정 기록**: `.claude/contexts/step-5-integration.md`
- [ ] 알림 시스템 (이메일, 인앱)
- [ ] 반응형 웹 최적화
- [ ] 성능 최적화 (Redis 캐싱, 이미지)
- [ ] Staging 환경 배포 (K8s)
- [ ] Production 환경 배포 (AWS ECS Fargate)
- [ ] 랜딩 페이지 + 온보딩 플로우
- [ ] 시드 스킬 20~30개 생성

### Phase 2: Growth (+12주)
- 유료 거래 (토스페이먼츠 PG), 정산 시스템
- 디지털 워터마크 (PromptCARE 기반)
- Craft Lab (AI 스킬 조합, 기본 A/B)
- Craft Community (디스커션, 팔로우)
- Expo 모바일 앱 출시 (iOS + Android)
- OpenSearch + 한국어 nori 검색
- Pro 구독 (월 9,900원)
- 창작자 대시보드 (수익/통계)

### Phase 3: Scale (+12주)
- Craft Lab 고도화 (자동 최적화, 벤치마크)
- Enterprise 요금제 (팀, SSO, 프라이빗 마켓)
- API 마켓플레이스 (스킬 호출 API)
- 글로벌화 (영어 지원)
- Kafka 도입 (이벤트 드리븐)
- Harness Engineer 인증 프로그램

---

## 8. 수익 모델

| Phase | 수익원 | 설명 |
|-------|--------|------|
| MVP | 없음 | 사용자 확보 (목표: 1,000명, 500스킬) |
| Growth | **Pro 구독** (40%) | 월 9,900원. Lab, 고급 분석, 무제한 다운로드 |
| Growth | **거래 수수료** (30%) | 유료 스킬 15% 수수료 (창작자 85%) |
| Growth | **프로모션** (15%) | 스킬 상위 노출 입찰 |
| Growth | **전문가 인증** (15%) | 도메인 전문가 배지 심사비 |
| Scale | Enterprise | 팀당 월 49,000원~, SSO, SLA |
| Scale | API 이용료 | 외부 서비스 스킬 호출 시 과금 |

---

## 9. 프로젝트 구조

```
ai-craft-hub/
├── apps/
│   ├── web/                        # Next.js 16 (App Router)
│   │   ├── app/
│   │   │   ├── (auth)/
│   │   │   ├── (market)/
│   │   │   ├── (builder)/
│   │   │   └── (profile)/
│   │   ├── components/
│   │   └── lib/
│   └── mobile/                     # Expo SDK 55 (React Native)
│       ├── app/
│       ├── components/
│       └── lib/
│
├── packages/
│   ├── shared/                     # 공유 타입, API 클라이언트
│   ├── ui/                         # 공유 UI (NativeWind)
│   └── config/                     # ESLint, TS 설정
│
├── server/                         # Spring Boot 4 + Kotlin (Hexagonal)
│   └── src/main/kotlin/com/crafthub/
│       ├── craft/
│       │   ├── domain/             # 🔵 Core Domain
│       │   │   ├── model/
│       │   │   ├── service/
│       │   │   └── exception/
│       │   ├── application/        # 🟢 Use Cases + Ports
│       │   │   ├── port/input/
│       │   │   ├── port/output/
│       │   │   └── service/
│       │   └── adapter/            # 🟠 Adapters
│       │       ├── input/web/
│       │       └── output/persistence/
│       ├── auth/                   # (동일 구조)
│       ├── market/
│       ├── review/
│       └── common/
│
├── ai-service/                     # FastAPI (Python 3.13)
│   └── app/
│       ├── analyzer/
│       ├── recommender/
│       └── llm/
│
├── infra/                          # IaC
│   ├── terraform/                  # AWS 인프라
│   ├── k8s/                        # Kubernetes manifests
│   │   ├── base/                   # 공통
│   │   ├── overlays/staging/       # Staging 오버레이
│   │   └── overlays/production/    # Prod 오버레이
│   └── docker/                     # Dockerfile들
│
├── docker-compose.yml              # Local 환경
├── turbo.json
└── .github/
    └── workflows/                  # CI/CD
```

---

## 10. 리스크 대응

| 리스크 | 영향 | 대응 |
|--------|------|------|
| 1인 개발 번아웃 | 높음 | MVP 범위 철저 제한, 2주 스프린트, AI 코딩 도구 최대 활용 |
| 콜드 스타트 | 높음 | 직접 20~30개 시드 스킬 생성, 베타 테스터 50명 모집 |
| LLM API 비용 | 중간 | 분석 결과 캐싱, 임베딩은 로컬 모델, Claude API 제한 사용 |
| 불법 공유 | 중간 | 다층 보호 (라이선스 + 접근제어 + 워터마크 + 신고) |
| SKILL.md 스탠다드 변경 | 중간 | Port 추상화로 포맷 변환 분리 (Hexagonal 장점) |
| AWS 비용 초과 | 중간 | Fargate Spot, RDS 예약 인스턴스, 비용 알람 설정 |

---

## 11. 검증 방법

1. **기술 검증**: Docker Compose로 전체 스택 로컬 구동 + E2E 테스트
2. **사용자 플로우**: 가입 → 스킬 생성 → 마켓 공유 → 검색/적용 → 리뷰
3. **성능 검증**: k6 부하 테스트 (마켓 검색 API p95 < 200ms)
4. **품질 검증**: AI 품질 점수 ↔ 커뮤니티 평점 상관관계
5. **보안 검증**: 유료 스킬 접근 제어, 워터마크 무결성 테스트
6. **배포 검증**: Local → Staging(K8s) → Production(AWS) 파이프라인 E2E

---

## 12. 참고 리서치 소스

- [AI Job Anxiety 2026](https://feenanoor.com/ai-job-anxiety-2026/)
- [Harness Engineering - Martin Fowler](https://martinfowler.com/articles/exploring-gen-ai/harness-engineering.html)
- [SkillsMP Review 2026](https://smartscope.blog/en/blog/skillsmp-marketplace-guide/)
- [Agent Skills Are the New npm](https://www.buildmvpfast.com/blog/agent-skills-npm-ai-package-manager-2026)
- [KMP vs Flutter vs RN 2026](https://www.javacodegeeks.com/2026/02/kotlin-multiplatform-vs-flutter-vs-react-native-the-2026-cross-platform-reality.html)
- [PromptCARE: Prompt Copyright Protection](https://arxiv.org/abs/2308.02816)
- [Hexagonal Architecture Spring Boot + Kotlin](https://medium.com/@hieunv/understanding-hexagonal-architecture-through-a-practical-application-2f2d28f604d9)
- [AWS ECS Best Practices](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/ecs-best-practices.html)
