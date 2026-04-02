# API Getting Started

## Base URL
- Local: `http://localhost:8080`
- Staging: `https://staging-api.aicrafthub.com`
- Production: `https://api.aicrafthub.com`

## 인증
httpOnly cookie 기반. 로그인 후 자동으로 쿠키가 설정됩니다.

```bash
# 로그인
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password123"}' \
  -c cookies.txt

# 인증된 요청
curl http://localhost:8080/api/v1/users/me -b cookies.txt
```

## 응답 형식
모든 응답은 `ApiResponse<T>` 래퍼:
```json
{
  "success": true,
  "data": { ... },
  "error": null
}
```

## 주요 공개 API

| Method | Path | 설명 |
|--------|------|------|
| GET | `/api/v1/market/skills` | 마켓 스킬 검색 |
| GET | `/api/v1/market/skills/{id}` | 스킬 상세 |
| GET | `/api/v1/categories` | 카테고리 목록 |
| GET | `/api/v1/skills/{id}/reviews` | 리뷰 목록 |

## API 문서
Swagger UI: `http://localhost:8080/swagger-ui.html`
OpenAPI spec: `http://localhost:8080/v3/api-docs`
