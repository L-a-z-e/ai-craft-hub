# ADR-0008: 배포 전략 — Docker Compose + ECS Fargate

- **상태**: Accepted
- **일자**: 2026-04-02
- **결정자**: L-a-z-e

## Context

Step 4b까지 핵심 기능이 완성되어 MVP 런칭을 위한 배포 인프라 결정이 필요하다. 현재 로컬 개발은 Docker Compose로 구성되어 있으며(PostgreSQL 18 + pgvector, Redis 8, MinIO, MailHog), Terraform은 AWS provider 설정만 존재하는 상태이다.

요구사항:
1. 로컬 개발환경은 Docker Compose로 즉시 실행 가능
2. Staging/Production은 클라우드 배포 (AWS)
3. IaC로 환경 재현성 보장
4. 1인 개발 운영에 적합한 복잡도
5. 컨테이너 3개: api (Spring Boot), ai-service (FastAPI), web (Next.js)

## Decision

### 1. 환경 구조

| 환경 | 인프라 | 용도 |
|------|--------|------|
| **dev** | Docker Compose (로컬) | 개발, 디버깅 |
| **staging** | AWS ECS Fargate | 통합 테스트, QA |
| **prod** | AWS ECS Fargate | 운영 |

### 2. AWS 인프라 구성 (Terraform)

| 서비스 | AWS 리소스 | 역할 |
|--------|-----------|------|
| 컴퓨팅 | ECS Fargate | 컨테이너 실행 (서버리스, 클러스터 관리 불필요) |
| 데이터베이스 | RDS PostgreSQL 18 | pgvector 확장 포함 |
| 캐시 | ElastiCache Redis 8 | 세션, 토큰, 데이터 캐싱 |
| 스토리지 | S3 + CloudFront | 파일 저장 + CDN (MinIO 대체) |
| 로드밸런서 | ALB | HTTPS 종료, 경로 기반 라우팅 |
| 컨테이너 레지스트리 | ECR | Docker 이미지 저장 |
| 시크릿 관리 | Secrets Manager | JWT 키, DB 인증, API 키 |
| 모니터링 | CloudWatch | 로그, 메트릭, 알람 |
| 네트워크 | VPC | 2 public + 2 private 서브넷 (ap-northeast-2) |

### 3. ALB 라우팅

```
HTTPS → ALB
  /api/v1/*          → api (ECS, port 8080)
  /actuator/*         → api (ECS, port 8080)
  /ai/api/v1/*        → ai-service (ECS, port 8000)
  /*                  → web (ECS, port 3000)
```

### 4. CI/CD 파이프라인

```
Push to develop → CI (build + test) → Docker build → ECR push → ECS 자동 배포 (staging)
Push to main    → CI (build + test) → Docker build → ECR push → 수동 승인 → ECS 배포 (prod)
```

### 5. 환경별 사이징

| 리소스 | Staging | Production |
|--------|---------|------------|
| ECS Task (api) | 0.5 vCPU / 1GB | 1 vCPU / 2GB, min 2 tasks |
| ECS Task (ai-service) | 0.5 vCPU / 1GB | 1 vCPU / 2GB, min 2 tasks |
| ECS Task (web) | 0.25 vCPU / 0.5GB | 0.5 vCPU / 1GB, min 2 tasks |
| RDS | db.t4g.micro, Single-AZ | db.t4g.small, Multi-AZ |
| ElastiCache | cache.t4g.micro | cache.t4g.small |
| NAT Gateway | 1개 | 2개 (HA) |

### 6. Terraform 모듈 구조

```
infra/
├── modules/
│   ├── vpc/          # VPC, 서브넷, NAT GW, IGW
│   ├── ecs/          # ECS Cluster, Services, Tasks, Auto Scaling
│   ├── rds/          # RDS PostgreSQL + pgvector
│   ├── elasticache/  # Redis cluster
│   ├── s3/           # S3 bucket + CloudFront
│   ├── alb/          # ALB, Target Groups, Listeners
│   ├── ecr/          # 컨테이너 레지스트리
│   ├── secrets/      # Secrets Manager
│   └── monitoring/   # CloudWatch 대시보드, 알람
└── environments/
    ├── staging/      # 스테이징 환경 구성
    └── prod/         # 프로덕션 환경 구성
```

## Alternatives

| 옵션 | 장점 | 단점 |
|------|------|------|
| **ECS Fargate (선택)** | 서버리스 컨테이너, 클러스터 관리 불필요, Terraform 모듈 재사용, 자동 스케일링 | AWS 종속, Fargate 비용이 EC2보다 높음 |
| K8s (EKS/Kustomize) | 클라우드 이식성, 풍부한 에코시스템 | 1인 운영에 과도한 복잡도, EKS 고정 비용 |
| Docker Compose on EC2 | 단순, 저비용 | 수동 관리, 스케일링 불가, 장애 복구 수동 |
| AWS App Runner | 최소 설정, 소스 기반 배포 | pgvector RDS 연동 제한, 커스텀 설정 어려움 |

## Rationale

1. **운영 복잡도**: 1인 개발에서 K8s 클러스터 관리는 과도. Fargate는 컨테이너만 정의하면 인프라가 추상화됨
2. **환경 일관성**: staging과 prod가 동일한 Terraform 모듈을 변수만 바꿔 사용 → 환경 차이 최소화
3. **비용 효율**: Fargate는 EC2보다 단가가 높지만, 유휴 시간에 비용이 0이 될 수 있어 MVP 단계에서 유리
4. **Docker Compose 재활용**: 로컬 개발 환경이 이미 Docker Compose로 검증되어 있어, 컨테이너 이미지 기반 배포가 자연스러움

## Trade-offs

- OK: 클러스터 관리 불필요 — Fargate가 인프라 추상화
- OK: 환경 간 일관성 — Terraform 모듈 재사용
- OK: 자동 스케일링 — ECS Service Auto Scaling
- OK: 시크릿 관리 — Secrets Manager → ECS Task 환경변수 주입
- Risk: AWS 종속 — 완화: Docker 이미지 기반이므로 컨테이너 이식성 유지
- Risk: Fargate cold start 지연 — 완화: prod에서 min tasks 2로 항상 warm 유지
- Risk: CloudFront 캐시 무효화 지연 — 완화: versioned S3 key 사용

## References

- [AWS ECS Fargate](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/AWS_Fargate.html)
- [Terraform AWS ECS Module](https://registry.terraform.io/modules/terraform-aws-modules/ecs)
- ADR-0005 (JWT/OAuth2) — 시크릿 관리 연계
- docker-compose.yml — 기존 로컬 환경 구성
