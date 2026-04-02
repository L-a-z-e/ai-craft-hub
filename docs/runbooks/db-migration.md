# Runbook: DB Migration

## Trigger
- 스키마 변경이 필요한 기능 배포

## Steps

### 1. Migration 파일 작성
```sql
-- V{N}__{description}.sql
ALTER TABLE ...;
```

### 2. 로컬 검증
```bash
cd server && ./gradlew test
```

### 3. Staging 적용
- develop 브랜치 merge → CI/CD → 자동 적용

### 4. Production 적용
- main 브랜치 merge → 수동 승인 → 적용

## Rollback
기존 migration 수정 금지. 보상 migration 작성:
```sql
-- V{N+1}__revert_{description}.sql
ALTER TABLE ... DROP COLUMN ...;
```

## Validation
- `./gradlew test` 통과
- 애플리케이션 정상 시작
- 데이터 무결성 확인
