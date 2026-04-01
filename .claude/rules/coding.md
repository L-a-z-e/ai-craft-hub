# Coding Rules

- 주석은 한국어로 작성
- 매직 넘버 금지 → 상수 추출
- 미사용 import/변수 정리
- 메서드 50줄, 중첩 3단계 이내
- Boolean: is/has/can prefix
- 새 파일, 클래스, 함수, 변수 작성 시 → `/naming` 스킬 참조
- 인라인 style 금지 (Tailwind 사용)
- 에러 핸들링: 시스템 경계에서만 검증
- 에러 발생 시 → 에러 메시지 전체 읽기, root cause 먼저, 한 번에 하나만 변경
- 에러 해결 후 → 의존성 이슈면 해당 dependency-check bundle에 추가, 반복 패턴이면 harness/error-patterns.md에 기록
- 모듈 간 의존: common → 도메인 모듈 의존 금지. cross-cutting 설정(SecurityConfig 등)이 특정 모듈에 의존하면 해당 모듈 adapter로 이동
- 빈 스캐폴딩 디렉토리 금지: 미래 모듈용 빈 패키지를 미리 만들지 않는다. 해당 모듈 작업 시작 시 생성
- Hexagonal 패키지 구조 → `/hexagonal-guide` 스킬 참조
