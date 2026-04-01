# 비동기 작업 큐 설계

## 언제 이 판단이 필요한가
- 동기 HTTP 요청으로 처리할 수 없는 장시간 작업을 오프로드할 때
- 트랜스코딩, 이메일 발송, 보고서 생성 등 비동기 처리가 필요할 때
- SQS vs Kafka vs RabbitMQ 선택 시
- 면접에서 "왜 SQS를 썼나요? Kafka는?" 질문 시

---

## 판단 기준 (순서대로 체크)

```
비동기 작업 처리가 필요하다 → 어떤 큐?
│
├─ [1] 작업의 성격은?
│   ├─ 단순 작업 큐 (작업 → 처리 → 완료 → 메시지 삭제)
│   │  └→ SQS 또는 RabbitMQ → [2]번으로
│   │
│   └─ 이벤트 스트림 (이벤트 기록 보존, 재처리, 여러 컨슈머가 같은 이벤트 소비)
│      └→ Kafka
│         - 메시지 보존 (일/주/영구)
│         - 여러 Consumer Group이 독립적으로 소비
│         - 이벤트 소싱, CQRS에 적합
│         - 순서 보장 (파티션 내)
│
├─ [2] SQS vs RabbitMQ?
│   ├─ AWS 인프라 + 관리형 선호
│   │  └→ SQS
│   │     - 서버리스, 관리 불필요
│   │     - 무제한 스케일링 (파티션 개념 없음)
│   │     - ApproximateNumberOfMessagesVisible로 Auto-Scaling
│   │     - DLQ 내장
│   │     - 메시지 크기 256KB (S3 포인터 패턴으로 우회)
│   │
│   └─ 복잡한 라우팅 + 자체 인프라
│      └→ RabbitMQ
│         - Exchange/Binding으로 유연한 라우팅
│         - Priority Queue 지원
│         - LINE 리코더가 RabbitMQ 사용
│         - 직접 운영 필요 (클러스터, 모니터링)
│
├─ [3] Kafka일 때 Auto-Scaling 주의
│   ├─ 컨슈머 수 <= 파티션 수 (이 이상 늘려도 의미 없음)
│   ├─ 사전에 충분한 파티션 수 설정 필요 (나중에 늘리기 까다로움)
│   └─ KEDA: Consumer Lag 기반 Pod Auto-Scaling
│      (CPU/메모리 기반 HPA보다 적절한 메트릭)
│
├─ [4] 스케일링 메트릭 선택
│   ├─ SQS → Queue Depth (ApproximateNumberOfMessagesVisible)
│   ├─ Kafka → Consumer Lag (처리 안 된 오프셋 수)
│   └─ RabbitMQ → Queue Length (Ready 메시지 수)
│
│   공통: CPU/메모리가 아닌 "밀린 작업 수"로 스케일링해야
│         실제 처리 능력과 연동됨
│
└─ [5] 장애 처리 패턴 (공통)
    ├─ Visibility Timeout: Worker가 작업 중 죽으면 timeout 후 메시지 재노출
    ├─ DLQ (Dead-Letter Queue): N번 실패 → 별도 큐로 이동 → 운영 알림
    ├─ 멱등성: 동일 메시지 재처리해도 동일 결과 보장
    └─ Backoff: 재시도 간격을 지수적으로 증가 (1초, 2초, 4초, 8초...)
```

## 선택지별 요약

| 선택지 | 쓰는 조건 | 장점 | 단점 | 실무 예시 |
|--------|-----------|------|------|-----------|
| SQS | 단순 작업 큐, AWS | 서버리스, 무제한 스케일링 | 메시지 보존 안 됨, 순서 제한적 | 트랜스코딩 작업 큐 |
| RabbitMQ | 복잡한 라우팅, 자체 인프라 | 유연한 Exchange, Priority | 직접 운영, 스케일링 제한 | LINE 리코더 |
| Kafka | 이벤트 스트림, 재처리, 다중 컨슈머 | 메시지 보존, 높은 처리량 | 파티션 설계, 운영 복잡 | 모니터링 파이프라인, CQRS |

## 면접 핵심 문장
> "작업의 성격에 따라 선택합니다. 처리 후 메시지를 버려도 되면 SQS(단순 작업 큐), 이벤트를 보존하고 여러 컨슈머가 재처리해야 하면 Kafka(이벤트 스트림)입니다. Auto-Scaling 메트릭은 CPU가 아니라 '밀린 작업 수'를 써야 실제 처리 능력과 연동됩니다."

## 내가 겪은/학습한 케이스
- (2026-03-28) 실시간 스트리밍 파이프라인: 트랜스코딩 = 단순 작업 큐 성격 → SQS 적합. Queue Depth 기반 ASG Scale-Out. DLQ로 반복 실패 격리. LINE은 RabbitMQ 선택 (복잡한 워커 라우팅: Scene/Encoding/Notify/Probe 4개 클러스터).
- (2026-03-27) 거래 로그 모니터링: Kafka 선택 — 이벤트 스트림 성격 (다중 컨슈머, 재처리, 순서 보장). Consumer Lag 기반 스케일링.
