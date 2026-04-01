# Step 5: Deploy + Stabilization

## Meta
- PRD 참조: Section 7, Step 5 (Week 11-12)
- 선행 조건: Step 4b 완료
- 담당 Agent: backend, frontend, infra
- Workflow: feature-dev + deploy

## 목표
성능 최적화, Staging/Production 배포, E2E 테스트, 시드 콘텐츠를 완성하여 MVP를 런칭한다.
알림 시스템(WebSocket/SSE)은 Phase 2로 이동한다.

## Tasks

### 5.0 사전 결정
- [ ] ADR-0012: deployment-strategy — Staging 환경 선택
  - Option A: Staging도 ECS Fargate로 통일 (운영 단순화)
  - Option B: K8s 유지 (Kustomize overlays)
  - 결정 기준: 운영 비용, 환경 일관성, 팀 역량

### 5.1 성능 최적화
- [ ] Redis 캐싱 적용
  - 인기 스킬 목록 (TTL 5분)
  - 카테고리 목록 (TTL 1시간)
  - 검색 결과 (TTL 3분, 쿼리 해시 기반 캐시 키)
- [ ] Next.js ISR 적용
  - 마켓 메인 페이지 (revalidate 60s)
  - 스킬 상세 페이지 (revalidate 300s)
  - 카테고리 페이지 (revalidate 120s)
- [ ] 이미지 최적화
  - Next.js Image 컴포넌트 적용
  - CDN 연동 (CloudFront)
- [ ] N+1 쿼리 해결
  - Fetch Join 적용 (스킬 + 카테고리 + 태그)
  - @EntityGraph 적용 (리뷰 목록 + 작성자)
  - 쿼리 로그 분석 + slow query 점검

### 5.2 배포 인프라
- [ ] Production: Terraform AWS 인프라 (ECS Fargate + RDS + ElastiCache + S3)
- [ ] Staging: ADR-0012 결정에 따라 구성
- [ ] CI/CD 확장: E2E 테스트 + staging 자동배포 + prod 수동승인
- [ ] 환경별 설정 분리 (ConfigMap/Parameter Store, Secrets Manager)
- [ ] 헬스체크 엔드포인트 (/actuator/health)
- [ ] CloudWatch 모니터링/로깅 설정

### 5.3 웹 완성
- [ ] 랜딩 페이지 (Next.js ISR 기반 정적 페이지)
  - 히어로 섹션, 주요 기능 소개, 인기 스킬 쇼케이스
- [ ] 반응형 웹 최적화 (모바일 웹)
- [ ] 온보딩 플로우

### 5.4 시드 콘텐츠
- [ ] Seeding 스크립트 작성 (Kotlin CLI 또는 REST API 호출)
  - AI로 초안 생성 + 수동 검수 파이프라인
  - 카테고리별 균등 분배 (최소 3개/카테고리)
- [ ] 시드 스킬 20-30개 생성 및 검수
- [ ] 샘플 리뷰 데이터 생성 (시드 스킬에 대한 리뷰 2-3개씩)

### 5.5 보안 점검
- [ ] OWASP Top 10 체크리스트 최종 확인
  - Injection (SQL, NoSQL, LDAP)
  - Broken Authentication
  - Sensitive Data Exposure
  - XXE, Broken Access Control
  - Security Misconfiguration
  - XSS, Insecure Deserialization
  - Known Vulnerabilities, Insufficient Logging
- [ ] 유료 스킬 접근 제어 침투 테스트
- [ ] CSRF 토큰 검증
- [ ] Rate Limiting 적용 확인

### 5.6 E2E + 성능 테스트
- [ ] Playwright E2E 전체 시나리오
  - 가입 -> 스킬 생성 -> 편집 -> 마켓 공유 -> 검색 -> 리뷰 -> 프로필 확인
- [ ] k6 부하 테스트
  - 검색 API p95 < 200ms
  - 스킬 상세 API p95 < 100ms
  - 동시 사용자 50명 기준
- [ ] 부하 테스트 결과 기반 병목 식별 및 개선

### 5.7 문서 정리
- [ ] 최종 API 문서 (OpenAPI spec 전체 확인)
- [ ] 배포 가이드 (Local/Staging/Prod)
- [ ] 운영 Runbook (service-restart, rollback, db-migration)
- [ ] Troubleshooting 색인 완성

## Harness 개선
- [ ] `workflows/deploy.md` 신규 (배포 워크플로우)
- [ ] `rules/deployment.md` 신규 (배포 전 체크리스트)
- [ ] `docs/guides/deployment.md` (Local/Staging/Prod 배포 절차)
- [ ] `docs/guides/monitoring.md` (CloudWatch 대시보드, 알림)
- [ ] `docs/runbooks/` — service-restart, rollback, db-migration
- [ ] `docs/troubleshooting/index.md` 종합 색인 완성

## Phase 2로 이동한 항목
- 알림 시스템 (WebSocket STOMP / SSE)
- 이메일 알림 (리뷰 알림, 스킬 업데이트)

## 검증
- [ ] E2E: 가입 -> 스킬 생성 -> 편집 -> 마켓 공유 -> 검색 -> 리뷰 -> 프로필 확인 (전체 사용자 플로우)
- [ ] 성능: k6 부하 테스트 통과 (검색 p95 < 200ms, 상세 p95 < 100ms)
- [ ] 보안: OWASP Top 10 체크리스트 완료, 유료 스킬 접근 제어 침투 테스트
- [ ] 인프라: Local -> Staging -> Production 파이프라인 E2E
- [ ] 문서: 모든 API에 OpenAPI spec 존재, troubleshooting 색인 완성
- [ ] 시드: 20-30개 스킬 게시 완료, 카테고리별 균등 분배 확인
- [ ] 캐싱: Redis 캐시 히트율 확인, ISR 동작 확인
