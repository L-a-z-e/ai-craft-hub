# Step 4b: AI Quality + PGVector

## Meta
- PRD 참조: Section 7, Step 4 (Week 10) — 후반부
- 선행 조건: Step 4a 완료
- 담당 Agent: backend, ai-service, frontend
- Workflow: feature-dev

## 목표
ai-service(FastAPI)와 Spring Boot를 연동하여 AI 품질 분석과 PGVector 유사 스킬 추천을 구현한다.

## Tasks

### 4b.0 사전 결정
- [ ] ADR-0009: ai-service-communication — Spring Boot <-> FastAPI 통신 방식
  - 비동기 WebClient + 코루틴 (LLM 호출 2-10초 지연 대응)
  - 타임아웃: 10초
  - Resilience4j Circuit Breaker (ai-service 장애 격리)
  - Fallback: AI 불가 시 qualityScore = null로 게시 허용 (graceful degradation)
- [ ] ADR-0010: quality-scoring — 품질 점수 산출 기준
- [ ] ADR-0011: caching-strategy — 캐시 키/TTL/무효화

### 4b.1 Spring Boot 측 (AIAnalyzerPort)
- [ ] AIAnalyzerPort (Output Port) — 품질 분석 추상화
- [ ] AIAnalyzerAdapter — WebClient 비동기 호출 + Circuit Breaker
- [ ] EmbeddingPort (Output Port) — 임베딩 생성/조회 추상화
- [ ] PgVectorAdapter — PGVector 유사도 검색
- [ ] Flyway V13: embeddings 관련 인덱스 (ivfflat or hnsw)

### 4b.2 FastAPI 측 (ai-service)
- [ ] POST /ai/analyze — 스킬 품질 분석 (Claude API 호출)
- [ ] POST /ai/embed — 텍스트 임베딩 생성
- [ ] 품질 점수 산출 로직 (구조, 명확성, 재사용성 등 기준)
- [ ] 임베딩 생성: 로컬 모델 또는 Claude API
- [ ] 결과 캐싱: Redis (캐시 키 `skill:quality:{skillId}`, TTL 1시간)
- [ ] Fallback: Claude API 장애 시 고정 점수 반환

### 4b.3 PGVector 유사 추천
- [ ] 스킬 게시 시 임베딩 자동 생성 (이벤트 트리거)
- [ ] 유사 스킬 추천 API: GET /api/v1/skills/{id}/similar
- [ ] 임베딩 갱신 조건: 스킬 content 수정 시 재생성

### 4b.4 Frontend
- [ ] 스킬 상세 페이지에 품질 점수 표시
- [ ] 유사 스킬 추천 영역 (상세 페이지 하단)

### 4b.5 ErrorCode + i18n
- [ ] AIErrorCode (AI0001~)
- [ ] messages.properties / messages_ko.properties 확장

### 4b.6 성능 테스트
- [ ] 마켓 검색 API p95 < 200ms (k6)
- [ ] 유사 추천 API p95 < 300ms (k6)

## 검증
- [ ] Unit: 품질 점수 계산 로직, Circuit Breaker 동작
- [ ] Integration: PGVector 유사 검색 (Testcontainers), ai-service mock 연동
- [ ] 성능: k6 부하 테스트 (검색 p95 < 200ms, 추천 p95 < 300ms)
- [ ] Graceful degradation: ai-service 중단 시 스킬 게시 정상 동작 확인
