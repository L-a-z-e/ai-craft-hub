# 트랜잭션 범위 설계

## 언제 이 판단이 필요한가
- @Transactional 메서드를 작성할 때
- 커넥션 점유 시간이 긴 것으로 의심될 때
- 외부 API 호출이 포함된 비즈니스 로직 설계 시

## 판단 기준 (순서대로 체크)

```
이 메서드에 @Transactional이 필요한가?
│
├─ [1] DB 쓰기가 있는가?
│  ├─ NO → @Transactional 불필요 (읽기만이면 readOnly=true 또는 없어도 됨)
│  └─ YES → [2]번으로
│
├─ [2] 외부 호출(API, 메시지 발행 등)이 포함되어 있는가?
│  │
│  ├─ YES → 트랜잭션 밖으로 분리!
│  │  │
│  │  ├─ 패턴: Pre-RPC / RPC / Post-RPC
│  │  │  ┌─ Tx1: DB 조회 (Pre-RPC) ─── 커넥션 반납
│  │  │  ├─ 외부 호출 (RPC) ────────── 커넥션 없음
│  │  │  └─ Tx2: DB 저장 (Post-RPC) ── 커넥션 반납
│  │  │
│  │  ├─ 외부 호출 결과로 DB를 업데이트해야 하면?
│  │  │  └→ 두 개의 짧은 트랜잭션으로 분리
│  │  │     실패 시 보상 로직 또는 상태 머신으로 관리
│  │  │
│  │  └─ 외부 호출이 트랜잭션 결과에 의존하면?
│  │     └→ @TransactionalEventListener(AFTER_COMMIT)
│  │        트랜잭션 커밋 후 비동기로 외부 호출
│  │
│  └─ NO → [3]번으로
│
├─ [3] 트랜잭션 안에서 여러 커넥션이 필요한가?
│  │
│  ├─ REQUIRES_NEW 사용
│  │  └→ 데드락 위험! 대안 검토:
│  │     ├─ 이벤트 기반 비동기 처리 (커넥션 분리)
│  │     ├─ 별도 서비스로 분리 (다른 트랜잭션 경계)
│  │     └─ 불가피하면 Pool = Tn×(Cm-1)+1 확보
│  │
│  ├─ @GeneratedValue(AUTO) → 별도 커넥션
│  │  └→ IDENTITY로 변경 또는 PooledLoOptimizer 적용
│  │
│  └─ 1 트랜잭션 = 1 커넥션 → 안전
│
├─ [4] OSIV 설정은?
│  │
│  ├─ spring.jpa.open-in-view = true (기본값)
│  │  └→ 요청 전체 동안 커넥션 점유
│  │     ├─ 프로덕션 → false로 변경 권장
│  │     ├─ false 시 Lazy Loading 불가 → fetch 전략 필요
│  │     │  ├─ 읽기 전용 + 일부 필드 → DTO 프로젝션
│  │     │  ├─ Entity 수정 필요 + 단순 → @EntityGraph
│  │     │  └─ Entity 수정 필요 + 복잡 조건 → fetch join
│  │     └─ 관리자/내부 도구 → true 유지 가능
│  │
│  └─ false → 커넥션 빨리 반납. 정상.
│
└─ [5] 트랜잭션 격리 수준은?
   ├─ 대부분 → READ_COMMITTED (MySQL 기본값, 충분)
   ├─ 정합성 필수 (금융) → REPEATABLE_READ
   └─ SERIALIZABLE → 거의 안 씀 (성능 극심한 저하)
```

## 핵심 규칙

```
1. @Transactional 범위는 최소화 — DB 작업만 포함
2. 외부 호출은 절대 트랜잭션 안에 넣지 않는다
3. REQUIRES_NEW는 데드락 위험 — 이벤트 기반 대안 우선
4. OSIV=false가 프로덕션 기본 — fetch 전략으로 해결
5. readOnly=true는 습관 — 읽기 전용이면 반드시 명시
```

## 면접 핵심 문장
"트랜잭션 범위를 최소화하여 커넥션 점유 시간을 줄입니다. 외부 호출은 Pre-RPC/RPC/Post-RPC로 분리하고, OSIV는 false로 설정하여 Service 안에서 필요한 데이터를 fetch join이나 DTO로 가져옵니다."

## 내가 겪은/학습한 케이스
- (2026-03-27) 환불 시나리오: Pre-RPC/RPC/Post-RPC 패턴 학습. 커넥션 풀 고갈 방지가 분리 이유 중 하나.
- (2026-03-29) 커넥션 풀 고갈: 외부 PG API 호출(1.5초)이 @Transactional 안에 있으면 커넥션 2초 점유. 분리하면 2ms. OSIV=true 기본값 함정도 학습. Entity는 항상 LAZY, 쿼리 레벨에서 fetch join/EntityGraph/DTO 선택.
