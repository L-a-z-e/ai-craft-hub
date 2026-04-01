---
name: dependency-check
description: >
  새 의존성/플러그인 추가 전에 현재 스택과의 호환성을 검증하는 스킬.
  "의존성 추가", "라이브러리 추가", "플러그인 추가", "dependency-check",
  "버전 확인", "호환성 확인" 등의 요청에서 이 스킬을 사용한다.
---

# Dependency Check

새 의존성 추가 전에 호환성을 검증한다. **코드 작성 전에 실행.**

## 판단 흐름

```
1. 어떤 스택에 추가하는가?
   → Spring Boot (backend)  → bundles/spring.md 참조
   → FastAPI (ai-service)   → bundles/fastapi.md 참조
   → Next.js/Expo (frontend) → bundles/frontend.md 참조

2. 해당 번들의 체크리스트로 웹 검색 실행

3. 호환성 매트릭스 작성:
   | 항목 | 호환 | 근거(URL) |
   |------|------|----------|
   | {스택 버전} | ✅/❌ | {출처} |

4. 판정:
   - 모두 호환 → 추가 진행
   - 일부 비호환 → 대안 조사 후 context에 기록
   - 전부 비호환 → 사용자에게 보고, context에 보류 사유 기록

5. 결정 사항을 활성 context 파일에 즉시 기록
```

## 금지
- 웹 검색 없이 추측으로 버전 지정
- "아마 될 것이다"로 빌드부터 시도
- 호환성 표 없이 최신 버전 무조건 선택
