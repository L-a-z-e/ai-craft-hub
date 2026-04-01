# 패키지 구조 표준

## 모듈 패키지 구조

```
com.aicrafthub.{module}/
│
├── domain/                    # 순수 Kotlin. Spring/JPA 의존 절대 금지
│   ├── model/                 # 엔터티, Value Object
│   ├── exception/             # 비즈니스 예외 (BusinessException 상속)
│   └── service/               # 도메인 서비스 (엔터티 혼자 못 하는 복합 규칙)
│
├── application/               # 유스케이스 조합. Spring @Service 허용
│   ├── port/
│   │   ├── inbound/           # "이런 기능을 제공한다" (UseCase 인터페이스)
│   │   └── outbound/          # "이런 게 필요하다" (Repository, Provider 인터페이스)
│   ├── dto/                   # Command, Result (application 전용 데이터 전달)
│   └── service/               # UseCase 구현체
│
└── adapter/                   # 기술 구현. 모든 프레임워크 코드가 여기
    ├── config/                # @Configuration 클래스 (Bean 등록, Properties)
    ├── inbound/               # 외부 → 시스템 (요청을 받는 쪽)
    │   └── web/               # HTTP (Controller, Filter)
    │       └── dto/           # Request/Response DTO
    └── outbound/              # 시스템 → 외부 (요청을 보내는 쪽)
        └── persistence/       # DB 접근 (JPA Entity, Repository Adapter)
```

## 핵심 규칙

### 왜 이렇게 나누는가

| 레이어 | 역할 | 비유 |
|--------|------|------|
| domain | 비즈니스 규칙 정의 | "계약서 내용" (무엇이 옳고 그른가) |
| application | 규칙을 조합해서 유스케이스 실행 | "업무 처리자" (어떤 순서로 처리하는가) |
| adapter | 기술로 실현 | "도구 사용자" (어떤 도구로 처리하는가) |

### inbound vs outbound

```
[사용자] ──요청──→ [inbound adapter] ──→ [application] ──→ [outbound adapter] ──→ [DB/Redis/API]
                   "받는 쪽"              "판단하는 쪽"      "보내는 쪽"
```

- **inbound**: 밖 → 안. 누군가 우리를 호출한다 (HTTP, gRPC, Kafka Consumer)
- **outbound**: 안 → 밖. 우리가 무언가를 호출한다 (DB 저장, Redis 캐시, 외부 API)

### outbound 하위 패키지 — 기술별로 나눈다

모듈마다 필요한 outbound가 다르다. auth처럼 복잡하면 여러 개, CRUD면 하나:

```
# auth 모듈 (복잡) — outbound 4개
outbound/
├── persistence/    # JPA (DB 저장)
├── redis/          # Redis (토큰 캐시)
├── security/       # JWT, BCrypt (암호화 기술)
└── oauth2/         # 카카오/구글 (외부 API)

# craft 모듈 (단순 CRUD) — outbound 1개
outbound/
└── persistence/    # JPA만 있으면 됨
```

### port가 application에 있는 이유

Port는 "비즈니스 로직이 필요로 하는 능력"의 계약서이다.
기술(adapter)이 아닌 비즈니스(application)가 계약을 정의한다:

```
application/port/outbound/UserRepository.kt  ← "사용자 저장이 필요하다" (계약)
adapter/outbound/persistence/UserRepositoryAdapter.kt  ← "JPA로 저장하겠다" (이행)
```

### domain 하위 패키지 역할

| 패키지 | 역할 | 예시 |
|--------|------|------|
| model/ | 핵심 객체 + Value Object | User, Email, Password, Provider |
| exception/ | 비즈니스 규칙 위반 예외 | DuplicateEmailException |
| service/ | 엔터티 혼자 못 하는 규칙 | "5회 실패 시 계정 잠금" 판단 |

## common 모듈

```
common/
├── domain/
│   ├── model/      # BaseEntity, ErrorCode, BusinessException
│   └── event/      # DomainEvent
└── adapter/
    └── inbound/web/ # GlobalExceptionHandler, HealthController, CorrelationIdFilter, DTO
```

common은 모든 모듈이 공유하는 기반 코드. 특정 도메인 모듈에 의존하면 안 된다.

## Kotlin 주의사항

- `in`, `out`, `is` 등 Kotlin 예약어를 패키지명으로 사용 금지 → `inbound`, `outbound` 사용
- `@JvmInline value class`는 도메인 Value Object 구현에 적합 (타입 안전 + 런타임 비용 제로)
