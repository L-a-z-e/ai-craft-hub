---
name: feature-dev
description: "풀스택 기능 개발 워크플로우"
pattern: 팬아웃/팬인 + 생성-검증
agents: [backend, frontend, ai-service]
---

# Feature Development

## 언제 사용하나
새로운 기능을 개발할 때. 프론트엔드 + 백엔드 + (선택) AI 서비스 변경이 필요한 경우.

## 플로우

### Step 1: 설계
- 담당: 메인 에이전트
- 입력: 기능 요구사항
- 출력: API 스펙 초안 + 데이터 모델 + UI 와이어프레임
- API 엔드포인트 설계 시 `docs/api/response-standards.md` 준수 확인
- 기술 선택 필요 시 → `tech-decision` 워크플로우 참조

### Step 2: 병렬 구현 (팬아웃)
- Backend: Domain 모델 → Port → Adapter → API 엔드포인트
- Frontend: 페이지/컴포넌트 → API 연동
- AI Service: (필요 시) 분석/추천 로직

### Step 3: 통합 (팬인)
- 담당: 메인 에이전트
- 프론트-백 API 연동 테스트
- Docker Compose로 전체 스택 확인

### Step 4: 검증 (생성-검증)
- Lint + Test 통과 확인
- 수동 플로우 테스트
- 문서 업데이트 확인: API 변경 시 OpenAPI spec 반영, 새 에러 코드 시 messages.properties 추가
- 불합격 시 → 수정 → 재검증 (최대 3회)

## 완료 조건
- 모든 Lint/Test 통과
- API 스펙대로 동작 확인
- PR 준비 완료
