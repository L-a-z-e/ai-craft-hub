# 모니터링 가이드

## Spring Boot Actuator

| 엔드포인트 | 용도 |
|-----------|------|
| `/actuator/health` | 서비스 상태 확인 |
| `/actuator/prometheus` | Prometheus 메트릭 |
| `/actuator/metrics` | Micrometer 메트릭 |
| `/actuator/info` | 애플리케이션 정보 |

## CloudWatch 대시보드

### 주요 메트릭
- **ECS**: CPU/Memory 사용률, 실행 중인 Task 수
- **ALB**: 요청 수, 응답 시간 (p50, p95, p99), 에러율 (4xx, 5xx)
- **RDS**: CPU, 연결 수, 쿼리 지연
- **ElastiCache**: 메모리 사용률, 캐시 히트율

### 알람 설정
| 알람 | 조건 | 심각도 |
|------|------|--------|
| CPU 높음 | ECS CPU > 80% 5분 | Warning |
| 에러율 높음 | ALB 5xx > 5% | Critical |
| Unhealthy targets | ALB unhealthy > 0 | Critical |
| DB CPU 높음 | RDS CPU > 90% 5분 | Warning |
| Redis 메모리 | ElastiCache > 85% | Warning |
