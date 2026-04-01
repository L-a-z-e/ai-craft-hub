# TS-DK-0001: Port Conflict

**Severity:** low | **Frequency:** high | **Component:** Docker Engine / docker-compose

---

## 1. Summary

Docker 컨테이너가 호스트 포트에 바인딩할 때, 해당 포트가 이미 다른 프로세스나 컨테이너에 의해 사용 중이어서 시작에 실패하는 문제.
로컬 개발 환경에서 가장 흔히 발생하는 Docker 에러 중 하나다.

### Symptoms

- `Bind for 0.0.0.0:5432 failed: port is already allocated`
- `Error starting userland proxy: listen tcp4 0.0.0.0:8080: bind: address already in use`
- `docker compose up` 시 특정 서비스만 시작 실패
- 컨테이너가 `created` 상태에서 `running`으로 전환되지 않음

### Common Causes

- **이전 컨테이너 미정리**: `docker compose down` 없이 터미널을 닫아 컨테이너가 남아있음
- **호스트 프로세스 충돌**: 로컬에 설치된 PostgreSQL, Redis 등이 같은 포트 사용
- **다른 프로젝트의 컨테이너**: 다른 docker-compose 프로젝트가 동일 포트 점유
- **OS 서비스**: macOS의 AirPlay Receiver(5000번), Control Center(7000번) 등

---

## 2. Triage & Severity

### Port 점유 프로세스 확인

```bash
# macOS / Linux: 특정 포트 사용 중인 프로세스 확인
lsof -i :5432
lsof -i :8080
lsof -i :3000

# 모든 LISTEN 포트 확인
lsof -iTCP -sTCP:LISTEN -n -P

# Linux: ss 명령어 (더 빠름)
ss -tlnp | grep :5432

# Docker 컨테이너의 포트 바인딩 확인
docker ps --format "table {{.Names}}\t{{.Ports}}"

# 중지된 컨테이너 포함
docker ps -a --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
```

### Common Port Conflicts

| Port | Typical Service | macOS Default |
|------|----------------|--------------|
| 3000 | Next.js dev server | - |
| 5000 | Flask / AirPlay Receiver | AirPlay Receiver |
| 5432 | PostgreSQL | - |
| 6379 | Redis | - |
| 8080 | Various web servers | - |
| 7000 | AirPlay / Control Center | Control Center |

---

## 3. Mitigation

### Option 1: 충돌 프로세스 종료

```bash
# 1. 포트를 점유하는 프로세스 PID 확인
lsof -ti :5432

# 2. 해당 프로세스 종료
kill $(lsof -ti :5432)

# 강제 종료 (graceful 종료가 안 될 때만)
kill -9 $(lsof -ti :5432)

# Docker 컨테이너인 경우
docker ps --filter "publish=5432" --format "{{.Names}}"
docker stop <container-name>
```

### Option 2: 이전 Docker Compose 환경 정리

```bash
# 현재 프로젝트의 모든 컨테이너 중지 및 제거
docker compose down

# 볼륨까지 제거 (DB 데이터 초기화 주의)
docker compose down -v

# 고아 컨테이너 포함 제거
docker compose down --remove-orphans

# 모든 프로젝트의 중지된 컨테이너 정리
docker container prune
```

### Option 3: 포트 매핑 변경

```yaml
# docker-compose.yml - 호스트 포트만 변경
services:
  postgres:
    image: postgres:18
    ports:
      - "15432:5432"  # 호스트 15432 -> 컨테이너 5432

  redis:
    image: redis:8
    ports:
      - "16379:6379"  # 호스트 16379 -> 컨테이너 6379

  web:
    build: .
    ports:
      - "13000:3000"  # 호스트 13000 -> 컨테이너 3000
```

### Option 4: .env로 포트 유연하게 관리

```bash
# .env
POSTGRES_PORT=5432
REDIS_PORT=6379
WEB_PORT=3000
```

```yaml
# docker-compose.yml
services:
  postgres:
    image: postgres:18
    ports:
      - "${POSTGRES_PORT:-5432}:5432"

  redis:
    image: redis:8
    ports:
      - "${REDIS_PORT:-6379}:6379"

  web:
    build: .
    ports:
      - "${WEB_PORT:-3000}:3000"
```

### macOS: AirPlay Receiver 비활성화

```
System Settings > General > AirDrop & Handoff > AirPlay Receiver → Off
```

---

## 4. Validation

```bash
# 1. 포트가 해제되었는지 확인
lsof -i :5432
# 출력 없으면 OK

# 2. docker compose 정상 시작 확인
docker compose up -d
docker compose ps
# 모든 서비스가 "running" 상태

# 3. 서비스 접근 확인
curl -s http://localhost:3000/health
docker compose exec postgres pg_isready
docker compose exec redis redis-cli ping
```

---

## 5. Remediation

### docker-compose.yml Best Practice

```yaml
# 1. healthcheck 추가로 서비스 준비 상태 확인
services:
  postgres:
    image: postgres:18
    ports:
      - "${POSTGRES_PORT:-5432}:5432"
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U ${POSTGRES_USER:-app}"]
      interval: 5s
      timeout: 5s
      retries: 5

  redis:
    image: redis:8
    ports:
      - "${REDIS_PORT:-6379}:6379"
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 5s
      timeout: 5s
      retries: 5

  app:
    build: .
    ports:
      - "${APP_PORT:-8080}:8080"
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
```

### Convenience Script

```bash
#!/bin/bash
# scripts/docker-clean-start.sh

echo "Stopping existing containers..."
docker compose down --remove-orphans

# Check for port conflicts
PORTS=(5432 6379 8080 3000)
for port in "${PORTS[@]}"; do
  PID=$(lsof -ti :$port 2>/dev/null)
  if [ -n "$PID" ]; then
    PROC=$(ps -p $PID -o comm= 2>/dev/null)
    echo "Warning: Port $port is in use by $PROC (PID: $PID)"
    read -p "Kill it? (y/N) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
      kill $PID
      echo "Killed PID $PID"
    fi
  fi
done

echo "Starting containers..."
docker compose up -d

echo "Waiting for services to be healthy..."
docker compose ps
```
