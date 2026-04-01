# {서비스/시나리오 이름}

**Trigger**: {이 runbook을 실행하는 조건 — 알림, 증상}

## Summary
{이 runbook이 다루는 상황. 대시보드/SLO 링크 포함.}

## Triage
- [ ] 영향 범위 확인: {명령어 또는 대시보드}
- [ ] 심각도 판단: {기준}

## Mitigation
### Step 1: {조치명}
```bash
{명령어}
```
- [ ] 확인: {기대 결과}

### Step 2: {조치명}
```bash
{명령어}
```
- [ ] 확인: {기대 결과}

## Validation
- [ ] {서비스 health check 통과}
- [ ] {5분간 로그에 에러 없음}
- [ ] {대시보드 메트릭 정상 복귀}

## Rollback
```bash
{롤백 명령어}
```

## Remediation
- {재발 방지를 위한 후속 조치}
- {생성할 티켓/이슈}
