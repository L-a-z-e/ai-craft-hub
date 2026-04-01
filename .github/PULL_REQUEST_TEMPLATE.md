## What
{변경사항 1-2줄 요약}

## Why
{이 변경이 필요한 이유. 관련 이슈: #xxx}

## How
{구현 접근 방식. 리뷰어가 알아야 할 핵심 결정.}

## Checklist
- [ ] 새 코드에 대한 테스트 추가/수정됨
- [ ] Hexagonal 의존성 방향 준수 (Domain에 프레임워크 어노테이션 없음)
- [ ] API 변경 시 하위 호환성 확인
- [ ] DB 변경 시 Flyway 마이그레이션 포함
- [ ] 새 에러 패턴 발견 시 `docs/troubleshooting/`에 항목 추가
