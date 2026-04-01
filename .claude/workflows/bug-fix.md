---
name: bug-fix
description: "버그 수정 워크플로우"
pattern: 전문가 풀 + 생성-검증
agents: [backend, frontend, ai-service, infra]
---

# Bug Fix

## 언제 사용하나
버그 리포트 또는 에러 발생 시.

## 플로우

### Step 1: 진단 (전문가 풀)
- 에러 메시지 / 재현 단계 분석
- 영향 범위 판별 → 적절한 에이전트 라우팅
  - API/DB 문제 → backend
  - UI/UX 문제 → frontend
  - AI 관련 → ai-service
  - 인프라/배포 → infra

### Step 2: 원인 분석
- 담당: 라우팅된 에이전트
- Root cause 특정
- 재현 테스트 작성
- 구조적 원인인 경우 → `tech-decision` 워크플로우로 재설계 판단

### Step 3: 수정 (생성-검증)
- 최소 범위 수정
- 기존 테스트 + 재현 테스트 통과 확인
- 불합격 → 되돌리고 → 다른 접근 (최대 3회)

## 완료 조건
- Root cause 특정 + 문서화
- 재현 테스트 추가
- 모든 기존 테스트 통과
- 새 에러 패턴인 경우 `docs/troubleshooting/` 해당 가이드에 항목 추가
