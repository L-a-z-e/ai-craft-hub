# Hexagonal Guide

새 모듈 생성, 패키지 구조 질문, 아키텍처 판단 시 참조하는 가이드.

## 판단 흐름

```
1. 어떤 작업인가?
   → 새 모듈 생성          → bundles/package-structure.md (패키지 구조 표준)
   → 기존 모듈에 파일 추가  → bundles/file-placement.md (파일 배치 규칙)
   → 의존성 방향 판단       → bundles/dependency-rules.md (의존 규칙 + 안티패턴)

2. 판단이 애매한 경우
   → bundles/decision-examples.md (실제 사례 기반 Q&A)
```

## 금지
- 빈 스캐폴딩 디렉토리 미리 생성
- domain 패키지에 Spring/JPA 의존
- adapter에서 비즈니스 로직 수행
- Kotlin 예약어(`in`, `out`, `is`)를 패키지명으로 사용
