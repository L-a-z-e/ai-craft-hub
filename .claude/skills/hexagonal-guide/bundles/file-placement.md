# 파일 배치 규칙

새 파일을 만들 때 "어디에 넣을 것인가?" 판단.

## 판단 플로우

```
Q1: 이 파일이 Spring/JPA/외부 라이브러리에 의존하는가?
    │
    ├─ No → domain/ 또는 application/
    │   │
    │   Q2: 비즈니스 객체인가, 유스케이스 로직인가?
    │       ├─ 객체/규칙 → domain/
    │       │   ├─ 엔터티, Value Object → domain/model/
    │       │   ├─ 비즈니스 예외 → domain/exception/
    │       │   └─ 복합 규칙 서비스 → domain/service/
    │       │
    │       └─ 유스케이스 조합 → application/
    │           ├─ UseCase 인터페이스 → application/port/inbound/
    │           ├─ 외부 의존 인터페이스 → application/port/outbound/
    │           ├─ Command/Result DTO → application/dto/
    │           └─ UseCase 구현체 → application/service/
    │
    └─ Yes → adapter/
        │
        Q3: 요청을 받는가, 보내는가?
            ├─ 받는다 (HTTP, gRPC, MQ) → adapter/inbound/{기술}/
            ├─ 보낸다 (DB, Redis, API) → adapter/outbound/{기술}/
            └─ 설정/Bean 등록 → adapter/config/
```

## 구체적 배치 예시

| 파일 유형 | 배치 위치 | 이유 |
|----------|----------|------|
| User 엔터티 | domain/model/ | 비즈니스 객체, 프레임워크 무관 |
| Email value class | domain/model/ | 검증 규칙 포함 Value Object |
| DuplicateEmailException | domain/exception/ | 비즈니스 규칙 위반 |
| UserDomainService | domain/service/ | 엔터티 혼자 못 하는 복합 규칙 |
| RegisterUseCase (interface) | application/port/inbound/ | 외부가 호출하는 기능 계약 |
| UserRepository (interface) | application/port/outbound/ | 내부가 필요로 하는 기능 계약 |
| RegisterCommand | application/dto/ | 유스케이스 입력 데이터 |
| RegisterService | application/service/ | 유스케이스 구현 (@Service) |
| AuthController | adapter/inbound/web/ | HTTP 요청 수신 |
| LoginRequest | adapter/inbound/web/dto/ | HTTP 요청/응답 형태 |
| UserJpaEntity | adapter/outbound/persistence/ | JPA 매핑 (DB 구조) |
| UserRepositoryAdapter | adapter/outbound/persistence/ | Port → JPA 구현 |
| JwtTokenProvider | adapter/outbound/security/ | Port → JWT 기술 구현 |
| SecurityConfig | adapter/config/ | Spring Security 설정 |

## DTO가 3곳에 있는 이유

```
adapter/inbound/web/dto/   ← HTTP 요청/응답 형태 (LoginRequest, TokenResponse)
application/dto/           ← 유스케이스 입출력 (RegisterCommand, AuthResult)
domain/model/              ← 비즈니스 객체 (User, Email) — DTO가 아니라 모델
```

각 레이어가 자기 경계의 데이터 형태를 가진다:
- Controller는 HTTP JSON 형태를 안다 (Request/Response)
- Service는 비즈니스 명령 형태를 안다 (Command/Result)
- Domain은 비즈니스 의미를 안다 (Entity/VO)

레이어 사이에서 변환이 일어난다:
```
LoginRequest → LoginCommand → Email/Password → User
(adapter)      (application)   (domain)
```
