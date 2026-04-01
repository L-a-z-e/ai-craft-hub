# Tech Stack

## Versions
Java 25 | Kotlin 2.3.20 | Spring Boot 4.0.5 | Gradle 9.4.1 | KSP 2.3.6
Node.js 24 | Next.js 16 | Expo SDK 55
PostgreSQL 18 | Redis 8 | Python 3.13+

## Architecture
- Backend: Hexagonal (Domain → Port → Adapter), KSP 사용 (kapt 금지)
- 패키지 구조, 파일 배치, 의존 규칙 → `/hexagonal-guide` 스킬 참조
- Frontend: App Router + RSC 우선 (Pages Router 금지), TypeScript strict mode
- AI Service: FastAPI async, Pydantic v2
- DB 스키마 변경 시 Flyway 필수, API 변경 시 하위 호환성 확인

## Dependencies
- 새 의존성 추가 시 → `/dependency-check` 실행
