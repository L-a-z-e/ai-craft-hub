## 환불 정합성 보장 전략

### 언제 이 판단이 필요한가
- 환불/취소 기능을 설계할 때
- 결제 시스템에서 역방향 거래의 정합성을 보장해야 할 때
- PG사와의 환불 상태 불일치를 처리해야 할 때

### 판단 기준 (순서대로 체크)

```
환불 요청이 들어왔다 — 어떻게 안전하게 처리하나?
│
├─ [1] 원거래 검증은?
│   │
│   ├─ 상태 검증 (State Guard)
│   │  ├─ CAPTURED or PARTIALLY_REFUNDED → 환불 가능
│   │  ├─ PENDING/FAILED/VOIDED → 400 "환불 불가 상태"
│   │  └─ REFUNDED → 400 "이미 전액 환불됨"
│   │
│   └─ 금액 검증
│      ├─ refundableAmount = originalAmount - sum(SUCCEEDED) - sum(PENDING)
│      │                                                       ↑ Pre-RPC 선차감분
│      ├─ 요청 금액 ≤ refundableAmount → 통과
│      └─ 초과 → 400 "환불 가능 금액 초과"
│
├─ [2] 동시성 제어는?
│   │
│   ├─ 동시 환불 빈도 낮음 (일반적)
│   │  └→ Pre-RPC 분리: 비관적 락 → 선차감 → 락 해제 → PG 호출
│   │     - 핵심: 락 안에서 외부 호출하지 않는다
│   │     - PG 실패 시 Post-RPC에서 refundableAmount 복원
│   │
│   ├─ 동시 환불 빈도 높음 (CS 대량 환불 등)
│   │  └→ 분산 락 (Redis) + Pre-RPC 분리
│   │     - TTL = PG 타임아웃 + 여유 (5초+5초=10초)
│   │
│   └─ 이중 환불 방지
│      ├─ Entity-level 멱등키: "payment-{id}-refund-{seq}"
│      ├─ DB UNIQUE 제약: idempotency_key
│      └─ PG측 멱등키: Idempotency-Key 헤더 (토스페이먼츠 15일 유효)
│
├─ [3] 부분 환불 금액 계산은?
│   │
│   ├─ 단순 (쿠폰/포인트 없음)
│   │  └→ 환불 금액 = 상품 금액. 끝.
│   │
│   ├─ 쿠폰 할인 적용됨
│   │  └→ 비례 배분: itemRefund = itemPrice - (coupon × itemPrice / totalPrice)
│   │     - 1차+2차 환불 합계 = PG 결제 총액과 정확히 일치해야 함
│   │
│   ├─ 포인트 복합 결제
│   │  └→ PG 환불 + 포인트 환불 분리
│   │     - PG에는 PG 결제분만, 포인트는 내부 시스템으로
│   │     - 두 시스템 정합성 주의 (부분 실패 가능)
│   │
│   └─ 배송비 조건부 무료
│      └→ 환불 후 잔여 주문 금액이 무료배송 기준 미달?
│         ├─ YES → 배송비 차감 후 환불
│         └─ NO  → 그대로 환불
│
├─ [4] PG 환불 실패 시?
│   │
│   ├─ PG 명확한 실패 (400/500 + 에러코드)
│   │  └→ Refund → FAILED + refundableAmount 복원
│   │     고객에게 재시도 안내
│   │
│   ├─ PG 타임아웃 (응답 없음)
│   │  └→ Refund → UNKNOWN (절대 FAILED로 처리하지 않는다!)
│   │     - 이유: PG에서 실제 환불 완료했을 수 있음
│   │     - FAILED 처리 → 재환불 → 이중 환불 위험
│   │     → Reconciler에게 위임
│   │
│   └─ PG 부분 성공 (드문 케이스)
│      └→ 응답의 balanceAmount 기준으로 상태 갱신
│
├─ [5] 불확실성 해소는? (3단계 방어)
│   │
│   ├─ 1단계: Pre-RPC 검증 (즉시)
│   │  └→ 잘못된 환불을 PG 호출 전에 차단
│   │
│   ├─ 2단계: 개별 Reconciler (10분 주기)
│   │  ├─ UNKNOWN 건 조회 (5분 이상 경과)
│   │  ├─ PG 상태 조회 API 호출
│   │  ├─ 환불 완료 확인 → SUCCEEDED (선차감 유지)
│   │  ├─ 환불 미처리 확인 → FAILED + refundableAmount 복원
│   │  └─ PG 조회도 실패 → UNKNOWN 유지 + 재시도 카운터 (3회 초과 → 수동)
│   │
│   └─ 3단계: 일별 대사 (D+1 배치)
│      ├─ 가맹점 전체 환불 내역 vs PG 전체 환불 내역 전수 비교
│      ├─ 4상태: 일치 / 불일치 / 대사불능 / 수집전
│      └─ 1,2단계를 빠져나간 불일치 최종 포착
│
└─ [6] 데이터 모델은?
    │
    ├─ 단일 테이블 (refunded_amount 컬럼만)
    │  └→ 전체 환불 1회만 지원하는 소규모 시스템
    │
    └─ Payment + Refund 분리 (권장)
       ├─ Payment: 원거래 + refundableAmount
       ├─ Refund: 각 환불 이벤트 (PENDING/SUCCEEDED/FAILED/UNKNOWN)
       ├─ 멱등키 UNIQUE, PG 응답 JSONB 저장
       └─ UNKNOWN 건만 조회해서 Reconciler 처리 가능
```

### 선택지별 요약

| 선택지 | 쓰는 조건 | 장점 | 단점 | 실무 예시 |
|--------|-----------|------|------|-----------|
| 비관적 락 + 직접 PG 호출 | 소규모, 단순 | 구현 단순 | 락 점유 시간 김, 커넥션 고갈 | 소규모 쇼핑몰 |
| Pre-RPC 분리 (Orpheus) | 중규모 이상 | 락 최소화, 확장성 | 보상 트랜잭션 구현 필요 | Airbnb (Five Nines) |
| 분산 락 + Pre-RPC | 다중 인스턴스 | 분산 환경 안전 | Redis 의존 | 대형 커머스 |
| 상태 머신 + 이벤트 소싱 | 복잡한 환불 플로우 | 전체 이력 추적 | 구현 복잡도 높음 | 금융 시스템 |

### 면접 답변 핵심 문장

> "환불 정합성의 핵심은 3단계 방어입니다. Pre-RPC 검증으로 잘못된 환불을 차단하고, PG 타임아웃 시 UNKNOWN 상태로 두고 Reconciler가 확인하며, 일별 대사로 전수 검증합니다. 특히 타임아웃을 FAILED로 처리하면 이중 환불 위험이 있으므로, '모르면 모른다고 기록하고 확인 후 결정'하는 것이 원칙입니다."

### 내가 겪은/학습한 케이스
- (3/27) 환불 시 원거래 불일치 학습: Pre-RPC/RPC/Post-RPC 분리 패턴, 쿠폰 비례 배분 계산, UNKNOWN Reconciler, 일별 대사. 참고 사례: 배민(대사 D+1→1시간), 올리브영(Async→Sync 미매칭 0건), Airbnb Orpheus(Five Nines), 티메프 사태(PG 환불 거부). flash-sale에서 이미 구현한 3계층 방어(즉시 보상+실패 추적+Reconciler)가 환불에서도 동일하게 적용됨을 확인.

### Portal Universe Gap 분석
- flash-sale에 환불 로직 없음 → Step 5에서 RefundService + Refund 테이블 + UNKNOWN Reconciler 구현 예정
- Mock PG에 환불 API 미구현 → cancel 엔드포인트 추가 필요
- 쿠폰/포인트 복합 결제 미지원 → 단일 결제수단 환불만 우선 구현
