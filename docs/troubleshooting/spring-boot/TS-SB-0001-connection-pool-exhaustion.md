# TS-SB-0001: Connection Pool Exhaustion

**Severity:** high | **Frequency:** medium | **Component:** HikariCP / DataSource

---

## 1. Summary

HikariCP connection pool이 소진되어 새로운 DB connection을 획득하지 못하는 문제.
애플리케이션이 응답 불가 상태에 빠지며, 모든 DB 의존 요청이 타임아웃된다.

### Symptoms

- `HikariPool-1 - Connection is not available, request timed out after 30000ms`
- `java.sql.SQLTransientConnectionException: HikariPool-1 - Connection is not available`
- API 응답 시간이 갑자기 30초 이상으로 증가
- 특정 시간대에 집중적으로 발생 (트래픽 피크)

### Common Causes

- **Transaction 내부에서 외부 API 호출**: connection을 점유한 채로 HTTP 요청 대기
- **Connection leak**: connection을 반환하지 않는 코드 경로 (예외 발생 시 close 누락)
- **Long-running query**: 느린 쿼리가 connection을 장시간 점유
- **Pool size 부족**: 동시 요청 대비 pool size가 너무 작음
- **Deadlock**: 서로 다른 transaction이 상대방의 lock을 대기

---

## 2. Triage & Severity

### Metric Check

```bash
# Actuator endpoint로 HikariCP 메트릭 확인
curl -s http://localhost:8080/actuator/metrics/hikaricp.connections.active | jq
curl -s http://localhost:8080/actuator/metrics/hikaricp.connections.pending | jq
curl -s http://localhost:8080/actuator/metrics/hikaricp.connections.idle | jq
curl -s http://localhost:8080/actuator/metrics/hikaricp.connections.timeout | jq
```

### Severity Matrix

| Active Connections | Pending Threads | Severity | Action |
|--------------------|----------------|----------|--------|
| < 50% of max pool | 0 | info | Monitor |
| 50-80% of max pool | 1-5 | warning | Investigate |
| > 80% of max pool | > 5 | high | Immediate action |
| = max pool | increasing | critical | Emergency mitigation |

### Log Patterns

```bash
# connection timeout 로그 검색
grep -E "Connection is not available|request timed out" application.log | tail -20

# leak detection 로그
grep "Connection leak detection" application.log | tail -20

# slow query 로그
grep "SlowQuery" application.log | tail -20
```

---

## 3. Mitigation

### Immediate: Pool Size Adjustment

```yaml
# application.yml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20          # default 10, core count * 2 + disk spindle count
      minimum-idle: 5
      connection-timeout: 30000       # 30s (default)
      idle-timeout: 600000            # 10min
      max-lifetime: 1800000           # 30min
      leak-detection-threshold: 60000 # 60s - connection leak 감지
```

### Immediate: Leak Detection 활성화

```yaml
spring:
  datasource:
    hikari:
      leak-detection-threshold: 30000  # 30초 이상 반환되지 않으면 경고 로그
```

이 설정을 켜면 connection을 오래 점유하는 코드의 stack trace가 로그에 출력된다.

### Immediate: Thread Dump 분석

```bash
# connection을 기다리는 thread 확인
jstack <PID> | grep -A 20 "HikariPool"

# 또는 actuator threaddump
curl -s http://localhost:8080/actuator/threaddump | jq '.threads[] | select(.stackTrace[].className | contains("Hikari"))'
```

---

## 4. Validation

```bash
# 1. pool 메트릭이 정상 범위인지 확인
curl -s http://localhost:8080/actuator/metrics/hikaricp.connections.active | jq '.measurements[0].value'

# 2. timeout 카운트가 증가하지 않는지 확인
curl -s http://localhost:8080/actuator/metrics/hikaricp.connections.timeout | jq '.measurements[0].value'

# 3. pending thread가 0인지 확인
curl -s http://localhost:8080/actuator/metrics/hikaricp.connections.pending | jq '.measurements[0].value'

# 4. 부하 테스트로 검증
hey -n 1000 -c 50 http://localhost:8080/api/health
```

---

## 5. Remediation

### Root Cause Fix: Transaction 내 외부 API 호출 분리

```kotlin
// BAD: transaction 내에서 외부 API 호출
@Transactional
fun processOrder(orderId: Long) {
    val order = orderRepository.findById(orderId)
    val result = externalPaymentApi.charge(order.amount) // connection 점유 상태로 대기
    order.status = result.status
    orderRepository.save(order)
}

// GOOD: 외부 호출을 transaction 밖으로 분리
fun processOrder(orderId: Long) {
    val order = orderRepository.findById(orderId).orElseThrow()
    val result = externalPaymentApi.charge(order.amount) // connection 미점유

    updateOrderStatus(orderId, result.status)
}

@Transactional
fun updateOrderStatus(orderId: Long, status: String) {
    val order = orderRepository.findById(orderId).orElseThrow()
    order.status = status
}
```

### Root Cause Fix: Connection Leak 방지

```kotlin
// BAD: 수동으로 connection을 얻고 예외 시 close 누락
val conn = dataSource.connection
val stmt = conn.prepareStatement("SELECT ...")
val rs = stmt.executeQuery()
// 여기서 예외 발생하면 connection leak

// GOOD: use (try-with-resources) 사용
dataSource.connection.use { conn ->
    conn.prepareStatement("SELECT ...").use { stmt ->
        stmt.executeQuery().use { rs ->
            // process result
        }
    }
}
```

### Pool Size 산정 공식

```
# PostgreSQL 권장 공식
connections = (core_count * 2) + effective_spindle_count

# 예: 4-core CPU, SSD(spindle=1)
max-pool-size = (4 * 2) + 1 = 9 ~ 10

# 주의: pool size를 무작정 늘리면 DB 쪽 connection 한계 도달
# PostgreSQL default max_connections = 100
# 모든 서비스 인스턴스의 pool size 합 < DB max_connections
```

### Monitoring 구성

```yaml
# Prometheus + Grafana를 위한 메트릭 노출
management:
  endpoints:
    web:
      exposure:
        include: health,metrics,prometheus
  metrics:
    tags:
      application: ${spring.application.name}
```

주요 알람 기준:
- `hikaricp_connections_pending > 0` 지속 1분 이상
- `hikaricp_connections_active / hikaricp_connections_max > 0.8` 지속 5분 이상
- `hikaricp_connections_timeout_total` 증가 감지
