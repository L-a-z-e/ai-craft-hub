# k6 부하 테스트

## 설치

```bash
# macOS
brew install k6

# 또는 Docker
docker pull grafana/k6
```

## 실행

```bash
# 검색 API 테스트
k6 run tests/load/search-api.js

# 스킬 상세 API 테스트
k6 run tests/load/skill-detail.js

# 인증 플로우 테스트
k6 run tests/load/auth-flow.js

# 복합 시나리오
k6 run tests/load/mixed-scenario.js
```

## 환경변수

```bash
# 커스텀 서버 URL
k6 run -e BASE_URL=http://staging.aicrafthub.com tests/load/search-api.js
```

## 성능 목표

| API | p95 목표 | VUs |
|-----|---------|-----|
| 검색 | < 200ms | 50 |
| 스킬 상세 | < 100ms | 50 |
| 인증 | < 300ms | 20 |
| 복합 | < 300ms | 50 |
