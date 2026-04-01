# 커넥션 풀 사이징 전략

## 언제 이 판단이 필요한가
- 새 서비스의 HikariCP 설정을 잡을 때
- 기존 서비스에서 커넥션 부족/과다가 의심될 때
- MSA 인스턴스 스케일링 시 DB max_connections 관리

## 판단 기준 (순서대로 체크)

```
Pool Size를 정해야 한다
│
├─ [1] DB 서버의 물리 코어 수는?
│  └→ 공식: total = (core_count × 2) + effective_spindle_count
│     - core_count: 물리 코어 (HT 제외)
│     - spindle: SSD=0~1, HDD=디스크 수
│     - 예: 4코어+SSD → (4×2)+1 = 9~10
│     ⚠️ 이건 DB 전체 기준. 나누기 필요 → [2]번으로
│
├─ [2] 앱 인스턴스가 몇 개인가?
│  │
│  ├─ 단일 인스턴스
│  │  └→ Pool = total 그대로 (9~10)
│  │
│  ├─ 고정 N개 인스턴스
│  │  └→ Pool = total ÷ N (+ 약간 여유)
│  │     예: total=17, 인스턴스 4개 → 인스턴스당 4~5
│  │
│  └─ K8s HPA (가변 인스턴스)
│     └→ [3]번으로
│
├─ [3] 인스턴스가 동적으로 늘어나는가?
│  │
│  ├─ HPA max 인스턴스 기준으로 역산
│  │  └→ Pool = total ÷ max_instances
│  │     예: total=17, HPA max=6 → 인스턴스당 2~3
│  │
│  ├─ 그래도 부족 (인스턴스 많아야 하는데 Pool이 너무 작아짐)
│  │  └→ [4]번으로
│  │
│  └─ 여러 서비스가 같은 DB 공유
│     └→ DB max_connections를 서비스별 쿼터로 분배
│        예: max=500, 5개 서비스 → 서비스당 100
│        → 서비스 내에서 인스턴스 수 × pool ≤ 100
│
├─ [4] 커넥션 프록시 도입 검토
│  │
│  ├─ 앱 커넥션 > DB가 효율적으로 처리할 수 있는 수
│  │  └→ PgBouncer (PostgreSQL) / ProxySQL (MySQL)
│  │     앱→프록시: 많은 커넥션 OK
│  │     프록시→DB: 적은 커넥션으로 멀티플렉싱
│  │
│  └─ 아직 괜찮음
│     └→ 프록시 없이 직접 연결 (단순함 유지)
│
└─ [5] Nested Transaction 고려
   ├─ 1 트랜잭션 = 1 커넥션 → 위 공식 그대로
   └─ 1 트랜잭션 = N 커넥션 (REQUIRES_NEW, SequenceGenerator 등)
      └→ Pool ≥ Tn × (Cm - 1) + 1
         Tn=최대 동시 스레드, Cm=동시 커넥션 수
         위 공식과 비교하여 큰 쪽 채택
```

## 부가 설정 체크리스트

| 설정 | 권장값 | 이유 |
|------|--------|------|
| minimumIdle | = maximumPoolSize | 고정 풀 권장 (HikariCP 공식) |
| connectionTimeout | 2000~5000ms | 30초 기본값은 Tomcat 이중 고갈 유발 |
| maxLifetime | DB wait_timeout보다 짧게 | 만료된 커넥션 사용 방지 |
| leakDetectionThreshold | 2000ms | 누수 감시 반드시 활성화 |
| pool-name | 서비스명 | 메트릭에서 풀 구분 |

## 면접 핵심 문장
"Pool Size는 (core×2)+spindle로 시작하되, 인스턴스 수로 나누고, Nested Transaction이 있으면 데드락 공식도 확인합니다. MSA에서 인스턴스 스케일링 시 DB max_connections를 초과하면 PgBouncer 같은 커넥션 프록시를 도입합니다."

## 내가 겪은/학습한 케이스
- (2026-03-29) 커넥션 풀 고갈 학습: 우아한형제들 Pool 10→24 (Nested Tx 공식 적용), Yun Blog Pool 10→200 (부하 테스트), 넷마블 min=max 고정 풀 (게임 서버). PostgreSQL 공식의 "DB 전체 기준"을 인스턴스 수로 나누는 것이 핵심.
