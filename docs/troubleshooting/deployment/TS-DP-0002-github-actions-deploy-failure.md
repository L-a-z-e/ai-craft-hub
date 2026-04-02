# TS-DP-0002 GitHub Actions 배포 실패

Tags: #deployment #github-actions #ci-cd

## Summary
GitHub Actions 배포 워크플로우가 실패하는 증상. 빌드, 이미지 푸시, ECS 배포 단계 중 하나에서 에러 발생.

## Triage & Severity
- **영향 범위**: 배포 파이프라인 전체 (서비스 자체는 이전 버전 유지)
- **심각도**: medium (배포 차단이지만 기존 서비스 영향 없음)
- **발생 빈도**: 배포 시

## Mitigation
1. GitHub Actions 로그에서 실패 단계 확인
2. 주요 원인별 대응:
   - **AWS 인증 실패**: `configure-aws-credentials` 단계 에러 → OIDC role trust policy 확인, GitHub Secrets의 `AWS_DEPLOY_ROLE_ARN` 확인
   - **ECR 로그인 실패**: `amazon-ecr-login` 단계 에러 → ECR 권한 확인
   - **Docker 빌드 실패**: Dockerfile 문법, 의존성 설치 에러 → 로컬에서 `docker build` 재현
   - **ECS 배포 타임아웃**: → [TS-DP-0001](TS-DP-0001-ecs-service-unstable.md) 참조
3. 미해결 시: 워크플로우 `Re-run failed jobs`로 재시도 (일시적 네트워크 문제일 수 있음)

## Validation
- [ ] 워크플로우 재실행 성공
- [ ] Smoke Test 단계 통과
- [ ] 서비스 헬스체크 정상

## Remediation
- **영구 수정**: 실패 원인에 따라 Dockerfile, IAM 정책, 또는 GitHub Secrets 수정
- **예방**: `concurrency` 설정으로 동시 배포 방지 (이미 설정됨), 배포 타임아웃 여유 확보
- **관련 문서**: `.github/workflows/deploy-staging.yml`, `.github/workflows/deploy-prod.yml`
