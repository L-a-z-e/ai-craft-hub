# Error Patterns

harness-evolve가 관리하는 오류 패턴 추적 파일.
오류 발생 → 해결 → 패턴 기록 → 인코딩 검토 흐름으로 축적된다.

## 해결된 패턴 (인코딩 완료)

| 패턴 | 인코딩 위치 | 적용일 | 효과 |
|------|-----------|--------|------|
| 의존성 호환성 미확인 후 빌드 실패 | skill: dependency-check + bundles/spring.md | 2026-03-31 | 미측정 (적용 직후) |
| 빌드 실패 후 분석 없이 즉시 재시도 | hook: build-fail-guard.sh | 2026-03-31 | 미측정 |
| MockK any() + @JvmInline value class init 충돌 | contexts/step-2-auth.md 특이사항 | 2026-04-01 | 미측정 |

## 해결된 패턴 상세 (이번 대화 2026-03-31)

### EP-001: detekt 1.23.8 + Kotlin 2.3.20 비호환
- **증상**: `detekt was compiled with Kotlin 2.0.21 but is currently running with 2.3.20`
- **AI 판단**: plan에 detekt가 있으니 최신 stable(1.23.8) 추가 → 호환성 미확인
- **판단 오류**: detekt의 Kotlin 호환성 표를 사전 검색하지 않음
- **해결**: detekt 비활성화 (2.0.0-alpha.2만 Kotlin 2.3 지원, alpha라 보류)
- **인코딩**: dependency-check/bundles/spring.md "검증된 호환 버전" 테이블에 기록

### EP-002: JaCoCo 0.8.12 + Java 25 (class file v69) 비호환
- **증상**: `Unsupported class file major version 69`
- **AI 판단**: JaCoCo 최신이면 당연히 지원하겠지 → 미확인
- **판단 오류**: Java 25 = class file v69, bytecode 도구는 새 Java 지원이 늦다는 점 미인지
- **해결**: JaCoCo 0.8.14로 업그레이드
- **인코딩**: dependency-check/bundles/spring.md에 기록

### EP-003: springdoc-openapi 2.x + Spring Boot 4 비호환
- **증상**: `NoClassDefFoundError: WebMvcProperties`
- **AI 판단**: springdoc 2.x가 최신이니 SB4도 지원하겠지 → 미확인
- **판단 오류**: springdoc 2.x = SB3 전용, 3.x = SB4 전용이라는 메이저 버전 분기를 모름
- **해결**: springdoc 3.0.1로 변경
- **인코딩**: dependency-check/bundles/spring.md에 기록

### EP-004: Spring Boot 4 autoconfigure 패키지 이동
- **증상**: `Unresolved reference 'jdbc'`, Hibernate dialect 오류
- **AI 판단**: SB3 패키지명으로 exclude 작성 → SB4에서 패키지 구조 변경된 줄 모름
- **판단 오류**: SB4 jar 내부를 직접 확인하기 전까지 3회 실패
- **해결**: jar 내부 확인 후 새 패키지명으로 수정
- **인코딩**: dependency-check/bundles/spring.md autoconfigure 패키지 매핑 테이블

### EP-005: adapter/in — Kotlin 예약어 패키지명
- **증상**: `Package name contains a disallowed character`
- **AI 판단**: Hexagonal 표준 구조대로 in/out 디렉토리 생성 → Kotlin 예약어 고려 안 함
- **판단 오류**: `in`이 Kotlin 예약어라는 것은 알았지만 ktlint가 백틱 거부하는 것은 미확인
- **해결**: inbound/outbound로 변경
- **인코딩**: dependency-check/bundles/spring.md "Kotlin 예약어 패키지명 문제"

### EP-006: MockK any() + @JvmInline value class init 검증 충돌
- **증상**: `IllegalArgumentException` — MockK가 value class에 빈 문자열로 인스턴스 생성 → init 검증 실패
- **AI 판단**: `any()` 매처를 value class 파라미터에 그대로 사용 → 7개 테스트 실패
- **판단 오류**: value class는 런타임에 unbox되어 MockK가 유효한 값을 제공하지 못한다는 점 미인지
- **해결**: 테스트에서 `any()` 대신 명시적 값 사용 (`Email.of("test@example.com")` 등)
- **인코딩**: contexts/step-2-auth.md 특이사항에 기록

## 미해결 패턴 (인코딩 검토 대기)

| 패턴 | 발생 횟수 | 최근 발생일 | 영향도 | 후보 유형 |
|------|----------|-----------|--------|----------|
| context 기록을 결정 시점에 안 하고 몰아서 기록 | 4회+ | 2026-03-31 | 높음 | — (강제 메커니즘 한계) |
| 말한 변경 범위와 실제 변경 범위 불일치 | 2회 | 2026-03-31 | 보통 | Rule 후보 |
