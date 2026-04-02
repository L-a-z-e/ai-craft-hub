# TS-DP-0003 Terraform Plan Drift

Tags: #deployment #terraform #infrastructure

## Summary
`terraform plan`에서 예상치 못한 변경사항(drift)이 감지되는 증상. AWS Console에서 직접 수정했거나, 다른 프로세스가 리소스를 변경한 경우 발생.

## Triage & Severity
- **영향 범위**: 인프라 변경 작업 차단
- **심각도**: medium
- **발생 빈도**: 인프라 변경 시

## Mitigation
1. drift 내용 확인:
   ```bash
   cd infra/environments/{env}
   terraform plan -detailed-exitcode
   ```
2. 주요 원인별 대응:
   - **수동 변경**: AWS Console에서 직접 변경한 설정 → Terraform 코드에 반영하거나 state를 refresh
     ```bash
     terraform refresh
     terraform plan  # drift 해소 확인
     ```
   - **ECS task definition 자동 업데이트**: GitHub Actions 배포가 task definition을 업데이트 → lifecycle ignore_changes 설정 확인
   - **Auto Scaling 변경**: desired count가 auto scaling에 의해 변경 → Terraform에서 ignore 처리
3. state와 실제 인프라 동기화:
   ```bash
   # 특정 리소스만 import (주의해서 사용)
   terraform import {resource_address} {resource_id}
   ```

## Validation
- [ ] `terraform plan`에서 0 changes 확인
- [ ] 인프라 서비스 정상 동작
- [ ] 의도하지 않은 리소스 삭제/변경 없음

## Remediation
- **영구 수정**: AWS Console 직접 수정 금지 — 모든 변경은 Terraform으로
- **예방**: `terraform plan`을 정기 실행하여 drift 조기 감지, state lock 활성화 (S3 backend + DynamoDB)
- **관련 문서**: `infra/environments/{env}/main.tf`
