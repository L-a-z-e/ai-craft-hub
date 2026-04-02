# 배포 가이드

## Local Development

### 사전 요구사항
- Docker & Docker Compose
- Java 25, Node.js 24, Python 3.13+
- pnpm 10

### 인프라 서비스 시작
```bash
docker compose up -d
```
PostgreSQL(5432), Redis(6379), MinIO(9000/9001), MailHog(1025/8025)

### 애플리케이션 시작
```bash
# 서버 (Spring Boot) — port 8080
cd server && ./gradlew bootRun

# 웹 (Next.js) — port 3100
pnpm dev:web

# AI 서비스 (FastAPI) — port 8000
cd ai-service && source .venv/bin/activate && uvicorn app.main:app --reload --port 8000
```

### Full Stack (Docker)
```bash
docker compose --profile full up --build
```

## Staging (AWS)

### Terraform
```bash
cd infra/environments/staging
terraform init
terraform plan
terraform apply
```

### CI/CD
- develop 브랜치 push → GitHub Actions → ECR push → ECS 자동 배포
- `.github/workflows/deploy-staging.yml`

## Production (AWS)

### CI/CD
- GitHub Actions workflow_dispatch → 수동 승인 → ECS 배포
- `.github/workflows/deploy-prod.yml`

### 배포 전 체크리스트
- [ ] 전체 테스트 통과 (`./gradlew build`, `pnpm --filter web build`)
- [ ] Flyway migration 검증
- [ ] 환경변수 확인 (Secrets Manager)
- [ ] 롤백 계획 수립

## 환경변수 레퍼런스

| 변수 | 설명 | 기본값 |
|------|------|--------|
| `SPRING_DATASOURCE_URL` | DB 연결 URL | `jdbc:postgresql://localhost:5432/aicrafthub` |
| `REDIS_HOST` | Redis 호스트 | `localhost` |
| `S3_ENDPOINT` | S3 엔드포인트 | `http://localhost:9000` |
| `AI_SERVICE_URL` | AI 서비스 URL | `http://localhost:8000` |
| `NEXT_PUBLIC_API_URL` | 프론트엔드 API URL | `http://localhost:8080` |
