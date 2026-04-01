# Frontend 의존성 추가 체크리스트

## 확인 파일
- `apps/web/package.json` — Next.js 웹 의존성
- `apps/mobile/package.json` — Expo 모바일 의존성
- `packages/shared/package.json` — 공유 패키지
- `.claude/rules/tech-stack.md` — 현재 스택 버전

## 호환성 체크리스트

### 필수 확인 항목
1. **React 19 호환**
   - React 18 전용 라이브러리는 React 19에서 깨질 수 있음
   - RSC (React Server Components) 지원 여부 확인
2. **Next.js 16 App Router 호환**
   - Pages Router 전용 API 사용하는 라이브러리 주의
   - `'use client'` directive 필요 여부 확인
3. **Expo SDK 55 호환**
   - React Native 호환 여부 (web-only 라이브러리 주의)
   - native module 필요 여부 (Expo managed workflow 제한)
4. **Tailwind CSS 4 호환**
   - Tailwind 3 전용 플러그인은 4에서 설정 방식 변경

### 검색 쿼리 패턴
```
{라이브러리명} React 19 compatibility
{라이브러리명} Next.js 16 App Router
{라이브러리명} Expo SDK 55
```

### 확인 소스
1. npm 페이지 → `peerDependencies` 확인
2. GitHub issues → "{라이브러리} + React 19" 또는 "Next.js 16"
3. Expo 호환 패키지 목록: https://reactnative.directory/

## 알려진 주의사항

### pnpm workspace
- 모노레포에서 의존성 추가 시 올바른 workspace에 추가할 것
- `pnpm add {pkg} --filter {workspace}`
- 공유 타입은 `packages/shared`에 추가

### 이미 검증된 호환 버전
(frontend 구현 진행 시 기록 추가 예정)
