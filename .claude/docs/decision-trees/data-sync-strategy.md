# 데이터 동기화 전략 (DB → 검색엔진)

## 언제 이 판단이 필요한가
- MySQL(SoT)과 Elasticsearch(검색용) 간 데이터를 맞춰야 할 때
- CQRS 구조에서 Command 저장소 → Query 저장소 동기화 방식을 결정할 때
- 동기화 지연, 데이터 불일치, 삭제 감지 누락 등의 문제가 발생할 때

## 판단 기준 (순서대로 체크)

```
MySQL → Elasticsearch 동기화가 필요하다
│
├─ [1] 허용 가능한 동기화 지연은?
│   │
│   ├─ 분 단위 OK (5~15분) + 삭제 거의 없음
│   │  └→ Logstash JDBC 폴링
│   │     - schedule: "*/5 * * * *"
│   │     - tracking_column: updated_at
│   │     - 가장 단순, Application 코드 수정 없음
│   │     - ⚠️ 삭제 감지 불가 → soft delete 필수
│   │     - ⚠️ SELECT가 원본 DB에 부하
│   │
│   ├─ 초 단위 필요 + 삭제 감지 필수
│   │  └→ CDC (Debezium) + Kafka → [2]번으로
│   │
│   └─ 즉시 반영 필요 (ms 단위)
│      └→ Application 이중 쓰기... 단, 비추천 → [3]번으로
│
├─ [2] CDC 파이프라인 설계
│   │
│   │  MySQL binlog → Debezium → Kafka → ES Sink Connector → ES
│   │
│   ├─ 장점:
│   │  - 삭제 이벤트 감지 (tombstone 레코드)
│   │  - 원본 DB 부하 거의 없음 (binlog 읽기)
│   │  - Kafka offset으로 장애 시 재처리 가능
│   │  - 다른 Consumer도 같은 이벤트 소비 가능
│   │
│   ├─ 주의:
│   │  - Kafka + Debezium + Connector 운영 필요 (인프라 복잡도 ↑)
│   │  - 스키마 변경 시 Connector 설정 갱신 필요
│   │  - 초기 Full Load 전략 필요 (snapshot.mode)
│   │
│   └─ 인덱스 분리 고려:
│      - 변경 빈도 높은 데이터 / 낮은 데이터 별도 인덱스
│      - 배민: 가게(변경 낮음) + 메뉴(변경 높음) 분리 → p99.9 개선
│
├─ [3] 이중 쓰기를 피해야 하는 이유
│   │
│   │  service.save(product) {
│   │    mysql.save(product);   // 1. DB 저장
│   │    es.index(product);     // 2. ES 인덱싱
│   │  }
│   │
│   ├─ 근본 문제: ES는 2PC 미지원
│   │  - DB 성공 + ES 실패 → DB에는 있는데 검색 안 됨
│   │  - DB 실패 + ES 성공 → 검색되는데 실제 데이터 없음
│   │  - 롤백 불가
│   │
│   ├─ 차선책 (정말 단순한 서비스에서만):
│   │  - ES 실패 시 재시도 큐에 넣기
│   │  - 주기적 전체 동기화 배치로 보정
│   │  - 그래도 일시적 불일치 발생
│   │
│   └─ 결론: 프로덕션에서는 CDC 또는 최소 Logstash 사용
│
└─ [4] 초기 데이터 적재 (Full Load)
    ├─ Debezium snapshot.mode = "initial" (첫 실행 시 전체 스냅샷)
    ├─ 또는 별도 배치로 MySQL → ES bulk indexing
    └─ 이후 CDC로 증분 동기화
```

## 선택지별 요약

| 선택지 | 동기화 지연 | 삭제 감지 | DB 부하 | 구현 난이도 | 적합 규모 |
|--------|-----------|----------|---------|-----------|----------|
| Logstash JDBC | 분 단위 | ❌ (soft delete) | 중간 | ★☆☆ | 소~중 |
| CDC (Debezium) | 초 단위 | ✅ | 최소 | ★★★ | 중~대 |
| Application 이중 쓰기 | 즉시 | ✅ | 없음 | ★★☆ | 소 (비추천) |
| Kafka Connect | 초 단위 | ✅ | 최소 | ★★☆ | 대 |

## 내가 겪은/학습한 케이스
- (2026-03-30) 검색 API 최적화: 이중 쓰기의 근본 문제(ES 2PC 미지원 → 불일치 불가피) 학습. CDC가 실무 표준인 이유: 삭제 감지 + DB 부하 최소 + 재처리 가능. 배민: 인덱스 분리로 인덱싱-검색 간섭 최소화 → p99.9 개선.

## 면접 답변 핵심
> "MySQL과 Elasticsearch 간 동기화는 CDC(Debezium)가 가장 안정적입니다. binlog를 읽어 Kafka로 발행하고 ES Sink Connector로 인덱싱하면, 삭제 감지가 되고 원본 DB 부하도 거의 없습니다. 이중 쓰기는 ES가 2PC를 지원하지 않아 불일치가 불가피합니다. 배민은 변경 빈도에 따라 인덱스를 분리해서 인덱싱과 검색의 간섭을 줄였습니다."
