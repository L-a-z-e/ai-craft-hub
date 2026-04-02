# Runbook: 서비스 재시작

## Trigger
- 서비스 비정상 (unhealthy target, 높은 에러율)
- 메모리 누수 의심

## Steps

### 1. 상태 확인
```bash
aws ecs describe-services --cluster aicrafthub --services api ai-service web
```

### 2. ECS 서비스 강제 배포
```bash
aws ecs update-service --cluster aicrafthub --service api --force-new-deployment
```

### 3. 안정화 대기
```bash
aws ecs wait services-stable --cluster aicrafthub --services api
```

## Validation
- ALB health check 통과 확인
- `/actuator/health` 200 응답
- CloudWatch 에러율 정상 복귀

## Rollback
재시작으로 해결되지 않으면 → rollback.md 참조
