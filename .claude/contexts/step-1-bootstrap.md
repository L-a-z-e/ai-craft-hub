# Context Notes
Plan: /Users/laze/Laze/Project/ai-craft-hub/.claude/plans/step-1-bootstrap.md

## 주요 결정사항

### 버전 호환성 (Step 1.0)
- Kotlin 2.2 → 2.3.20 (JVM 25 지원 필수)
- KSP 2.3.6 (독립 버전 체계, Kotlin 버전과 분리)
- Gradle 9.4.1 (Java 25 지원, SDKMAN 설치)
- Spring Boot 4.0.5 (최신 GA)

### 의존성 호환 이슈 (Step 1.2)
- detekt 1.23.8 → Kotlin 2.3 비호환, 비활성화 (2.0 stable 대기)
- JaCoCo 0.8.12 → Java 25 비호환, 0.8.14로 업그레이드
- springdoc 2.x → SB4 비호환, 3.0.1로 변경 (SB3=2.x, SB4=3.x)
- SB4 autoconfigure 패키지 이동 (jdbc, hibernate, oauth2 전부 새 패키지)
- adapter/in → inbound (Kotlin 예약어 + ktlint 백틱 거부)
- ErrorCode에서 HttpStatus 제거 (domain 프레임워크 독립성)

### 프론트엔드 (Step 1.5)
- Next.js 16에서 `next lint` 제거 → ESLint flat config 직접 설정
- FastAPI 0.135.2 (Python 3.13 공식 지원)

### Harness 재구조화 (Step 1.H)
- rules 86지침 → 18지침 (core+tech-preferences+code-quality → git+tech-stack+coding)
- harness-evolve 299줄 → 81줄 + bundles 9개, 7 Step 구조
- error-patterns.md 신설 (오류 5건 기록)
- docs 스킬 생성 (ADR/architecture/guide/api-spec 번들)
- ADR 4건 작성 후 삭제 (이미 구현된 결정에 ADR 불필요)

## 기술 스택 (검증 완료)

| 기술 | 버전 |
|------|------|
| Java | 25 |
| Kotlin | 2.3.20 |
| Spring Boot | 4.0.5 |
| Gradle | 9.4.1 |
| KSP | 2.3.6 |
| springdoc | 3.0.1 |
| JaCoCo | 0.8.14 |
| ktlint | 14.2.0 |
| ArchUnit | 1.4.1 |
| Node.js | 24 |
| Next.js | 16 |
| Expo SDK | 55 |
| FastAPI | 0.135.2 |
| Python | 3.13 |

## 제약사항
- detekt 사용 불가 (Kotlin 2.3 미지원)
- Expo mobile은 기본 셋업만 (MVP에서 최소 기능)
- Docker Compose는 인프라만, 서비스는 로컬 직접 실행
- 주석은 한국어로 작성
