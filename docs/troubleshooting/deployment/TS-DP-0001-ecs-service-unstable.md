# TS-DP-0001 ECS 서비스 안정화 실패

Tags: #deployment #ecs #aws

## Summary
ECS 서비스 배포 후 `services-stable` 대기 중 타임아웃이 발생하거나, 태스크가 반복적으로 시작/중지되는 증상.
에러 메시지 예: `Service aicrafthub-{env}-api has not stabilized within 10 minutes`

## Triage & Severity
- **영향 범위**: 해당 서비스 전체 (배포 실패 시 이전 버전 유지)
- **심각도**: high
- **발생 빈도**: 배포 시

## Mitigation
1. 태스크 정지 사유 확인:
   ```bash
   aws ecs describe-tasks \
     --cluster aicrafthub-{env} \
     --tasks $(aws ecs list-tasks --cluster aicrafthub-{env} --service-name aicrafthub-{env}-{service} --desired-status STOPPED --query 'taskArns[0]' --output text)
   ```
2. 주요 원인 확인:
   - `Essential container in task exited`: 컨테이너 크래시 → CloudWatch Logs 확인
   - `CannotPullContainerError`: ECR 이미지 없음 → 이미지 태그 확인
   - `ResourceInitializationError`: Secrets Manager 접근 실패 → IAM 권한 확인
   - 헬스체크 실패: ALB 타겟 그룹 헬스체크 설정 확인
3. 미해결 시: 이전 task definition으로 롤백 → [Rollback Runbook](../../runbooks/rollback.md)

## Validation
- [ ] `aws ecs describe-services`에서 `runningCount == desiredCount`
- [ ] 헬스체크 엔드포인트 정상 응답
- [ ] CloudWatch Logs에 반복 크래시 로그 없음

## Remediation
- **영구 수정**: 크래시 원인에 따라 코드 수정 또는 리소스 증설
- **예방**: 태스크 메모리/CPU 여유 확보, 헬스체크 startPeriod 충분히 설정 (Java 앱은 60초+)
- **관련 문서**: [Service Restart Runbook](../../runbooks/service-restart.md)
