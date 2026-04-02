# Runbook: 배포 롤백

## Trigger
- 배포 후 에러율 급증
- 기능 장애 발견

## Steps

### 1. 이전 Task Definition 확인
```bash
aws ecs describe-task-definition --task-definition aicrafthub-api --query 'taskDefinition.revision'
```

### 2. 이전 버전으로 롤백
```bash
aws ecs update-service --cluster aicrafthub --service api \
  --task-definition aicrafthub-api:<이전_revision>
```

### 3. 안정화 대기
```bash
aws ecs wait services-stable --cluster aicrafthub --services api
```

## Validation
- 서비스 정상 응답 확인
- CloudWatch 메트릭 정상

## Post-mortem
- 장애 원인 분석
- 수정 후 재배포
