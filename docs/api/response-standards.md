# API 응답 표준

## 응답 Envelope

모든 서비스(Spring Boot, FastAPI, Next.js, Expo)에서 동일한 응답 구조를 사용한다.

### 성공 — 단건 리소스

```json
{
  "success": true,
  "data": {
    "id": "skill_abc",
    "title": "GPT Prompt Kit",
    "license": "FREE_OPEN",
    "creator": { "id": "user_xyz", "name": "Expert Kim" },
    "createdAt": "2026-03-31T09:00:00+09:00"
  }
}
```

### 성공 — 페이지네이션 리스트

```json
{
  "success": true,
  "data": {
    "items": [
      { "id": "skill_abc", "title": "GPT Prompt Kit" },
      { "id": "skill_def", "title": "Claude Harness" }
    ],
    "page": 1,
    "size": 20,
    "totalElements": 150,
    "totalPages": 8
  }
}
```

- `page`는 **1-based** (Spring의 0-based에서 내부 변환)
- 빈 결과: `"items": []` (null 금지)

### 성공 — No Content (DELETE)

```json
{
  "success": true,
  "data": null
}
```

ApiResponse wrapper 일관성을 위해 HTTP 204 대신 200을 사용한다.

### 에러

```json
{
  "success": false,
  "error": {
    "code": "CR0001",
    "message": "Skill with id abc not found",
    "timestamp": "2026-03-31T09:00:00+09:00",
    "path": "/api/v1/skills/abc",
    "details": [
      { "field": "title", "message": "must not be blank", "rejectedValue": "" }
    ]
  }
}
```

- `message`는 `Accept-Language` 헤더에 따라 다국어 반환
- `code` 포맷: `{2문자 prefix}{4자리 숫자}`
- `details`는 유효성 검증 에러에서만 포함
- `@JsonInclude(NON_NULL)`: null 필드는 JSON에서 제외

---

## 에러 코드 체계

### 코드 포맷

`{XX}{NNNN}` — 2문자 모듈 prefix + 4자리 일련번호.

| Prefix | 모듈 | 범위 |
|--------|------|------|
| CM | 공통 | CM0001 ~ CM9999 |
| AU | 인증 | AU0001 ~ AU9999 |
| CR | Craft | CR0001 ~ CR9999 |
| MK | Market | MK0001 ~ MK9999 |
| RV | Review | RV0001 ~ RV9999 |
| AI | AI Service | AI0001 ~ AI9999 |

### 다국어 (i18n)

ErrorCode enum에는 **코드와 HTTP status만** 정의한다. 메시지는 외부화:

- `messages.properties` (기본, 영어)
- `messages_ko.properties` (한국어)

메시지 키 패턴: `error.{code}` (예: `error.CR0001=Skill not found`)

언어 결정: `Accept-Language` 헤더.

### HTTP Status Code 매핑

| Status | 사용 상황 |
|--------|----------|
| 200 | 조회, 수정, 삭제 성공 |
| 201 | 생성 성공 |
| 400 | 유효성 검증 에러, 잘못된 요청 |
| 401 | 미인증 |
| 403 | 미인가 (인증됐지만 권한 없음) |
| 404 | 리소스 없음 |
| 409 | 충돌 (중복, 상태 충돌) |
| 422 | 비즈니스 규칙 위반 |
| 500 | 서버 내부 에러 |

---

## API 버전 관리

### URI

```
/api/v1/{resource}
```

모든 서비스에서 `/api/v1/` prefix를 통일 사용한다. Breaking change 시 `/api/v2/`를 새로 만들고 구버전과 병행 운영한다.

### URL 설계 규칙

- 영소문자 + dash(`-`) + 숫자만 사용
- 명사만 사용 (동사 금지): `/skills` (O), `/get-skills` (X)
- 컬렉션: 복수형 (`/skills`), 단일 리소스: ID로 (`/skills/{id}`)
- HTTP 메서드: GET / POST / PUT / DELETE (PATCH 미사용)

---

## 데이터 타입 규칙

| 타입 | 포맷 | 예시 | 금지 |
|------|------|------|------|
| Boolean | `true` / `false` | `{ "isActive": true }` | `"Y"`, `"N"`, `1`, `0` |
| 정수 | JSON number | `{ "count": 100 }` | `"100"` |
| 실수 | JSON number | `{ "score": 4.5 }` | `"4.5"` |
| 통화 | 최소 단위 (정수) | `{ "amount": 1500 }` | `"1,500"`, `"1500원"` |
| 날짜/시간 | ISO-8601 + 타임존 | `"2026-03-31T09:00:00+09:00"` | `"2026-03-31"`, 타임존 없음 |
| 빈 리스트 | `[]` | `{ "tags": [] }` | `null` |
| 값 없음 | `null` (NON_NULL로 제외) | JSON에 필드 미포함 | `""`, `{}` |

---

## 서비스별 구현

| 서비스 | 언어 | 클래스 |
|--------|------|--------|
| Spring Boot (Kotlin) | Kotlin | `ApiResponse<T>`, `ErrorResponse`, `PageResponse<T>`, `ErrorCode` 인터페이스, `GlobalExceptionHandler` |
| FastAPI (Python) | Python | `ApiResponse[T]` (Pydantic Generic), `ErrorResponse`, `PageResponse[T]` |
| Next.js / Expo (TypeScript) | TypeScript | `ApiResponse<T>`, `ErrorResponse`, `PageResponse<T>` 타입을 `packages/shared`에 정의 |

참고: portal-universe `services/common-library/src/main/java/.../response/`
