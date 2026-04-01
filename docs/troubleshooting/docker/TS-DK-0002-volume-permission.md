# TS-DK-0002: Volume Permission Denied

**Severity:** medium | **Frequency:** medium | **Component:** Docker Volume / Bind Mount

---

## 1. Summary

Docker 컨테이너가 마운트된 볼륨의 파일을 읽거나 쓸 때 권한 오류가 발생하는 문제.
컨테이너 내부 프로세스의 UID/GID와 호스트 파일시스템의 소유자가 일치하지 않을 때 발생한다.

### Symptoms

- `Permission denied` when writing to mounted volume
- `EACCES: permission denied, open '/app/data/file.txt'`
- `mkdir: cannot create directory '/app/logs': Permission denied`
- PostgreSQL: `FATAL: data directory "/var/lib/postgresql/data" has wrong ownership`
- 컨테이너가 시작 직후 crash loop

### Common Causes

- **UID/GID 불일치**: 호스트 파일의 소유자와 컨테이너 프로세스의 실행 사용자가 다름
- **Root로 생성된 파일**: 이전 컨테이너가 root로 생성한 파일을 non-root 사용자가 접근
- **Read-only filesystem**: 볼륨이 read-only로 마운트됨
- **SELinux/AppArmor**: Linux 보안 모듈이 접근을 차단 (Linux 호스트)
- **Docker Desktop 마운트 이슈**: macOS/Windows에서 특정 디렉토리 마운트 제한

---

## 2. Triage & Severity

### Permission Check

```bash
# 1. 호스트에서 마운트 대상 디렉토리 권한 확인
ls -la ./data/
ls -la ./logs/

# 2. 컨테이너 내부에서 현재 사용자 확인
docker compose exec app whoami
docker compose exec app id
# uid=1000(appuser) gid=1000(appuser) groups=1000(appuser)

# 3. 컨테이너 내부에서 마운트된 볼륨 권한 확인
docker compose exec app ls -la /app/data/
docker compose exec app ls -la /var/lib/postgresql/data/

# 4. 볼륨 마운트 정보 확인
docker inspect <container-id> | jq '.[0].Mounts'
```

### Problem Matrix

| Scenario | Host Owner | Container User | Result |
|----------|-----------|---------------|--------|
| Host: root, Container: appuser | root:root | uid=1000 | Permission denied |
| Host: user, Container: root | uid=1000 | root | Works (but bad practice) |
| Host: user, Container: appuser | uid=1000 | uid=1000 | Works |
| Named volume, Container: postgres | docker | uid=999(postgres) | Usually works |

---

## 3. Mitigation

### Solution 1: Dockerfile에서 User 설정 + 디렉토리 소유권

```dockerfile
# Dockerfile
FROM node:24-slim

# Create app user with specific UID/GID
RUN groupadd --gid 1000 appuser && \
    useradd --uid 1000 --gid 1000 -m appuser

WORKDIR /app

# Create directories and set ownership BEFORE switching user
RUN mkdir -p /app/data /app/logs && \
    chown -R appuser:appuser /app

# Copy files and set ownership
COPY --chown=appuser:appuser . .

# Switch to non-root user
USER appuser

CMD ["node", "server.js"]
```

### Solution 2: docker-compose.yml에서 user 지정

```yaml
# docker-compose.yml
services:
  app:
    build: .
    user: "${UID:-1000}:${GID:-1000}"  # 호스트의 UID/GID와 매칭
    volumes:
      - ./data:/app/data
      - ./logs:/app/logs

  postgres:
    image: postgres:18
    # PostgreSQL은 자체 user(uid=999)를 사용하므로 named volume 권장
    volumes:
      - postgres-data:/var/lib/postgresql/data  # named volume

volumes:
  postgres-data:  # Docker가 관리하는 named volume - 권한 문제 없음
```

### Solution 3: Entrypoint에서 권한 수정

```dockerfile
# Dockerfile
FROM node:24-slim

COPY docker-entrypoint.sh /usr/local/bin/
RUN chmod +x /usr/local/bin/docker-entrypoint.sh

ENTRYPOINT ["docker-entrypoint.sh"]
CMD ["node", "server.js"]
```

```bash
#!/bin/sh
# docker-entrypoint.sh

# Fix ownership of mounted volumes (runs as root initially)
if [ "$(id -u)" = "0" ]; then
  chown -R appuser:appuser /app/data /app/logs 2>/dev/null || true
  exec gosu appuser "$@"
else
  exec "$@"
fi
```

### Solution 4: Bind Mount 대신 Named Volume 사용

```yaml
# docker-compose.yml
services:
  postgres:
    image: postgres:18
    volumes:
      # BAD: bind mount - 권한 문제 빈번
      # - ./pgdata:/var/lib/postgresql/data

      # GOOD: named volume - Docker가 권한 관리
      - postgres-data:/var/lib/postgresql/data

  redis:
    image: redis:8
    volumes:
      - redis-data:/data

volumes:
  postgres-data:
  redis-data:
```

### Solution 5: 호스트 디렉토리 권한 사전 설정

```bash
# 마운트 대상 디렉토리를 올바른 권한으로 생성
mkdir -p ./data ./logs
chmod 755 ./data ./logs

# 컨테이너 사용자의 UID와 매칭 (일반적으로 1000)
chown -R 1000:1000 ./data ./logs

# PostgreSQL의 경우 (uid=999)
sudo chown -R 999:999 ./pgdata
```

---

## 4. Validation

```bash
# 1. 컨테이너 정상 시작 확인
docker compose up -d
docker compose ps
# 모든 서비스가 running 상태

# 2. 로그에서 permission 에러 없는지 확인
docker compose logs --tail=50 | grep -i "permission denied"

# 3. 컨테이너 내부에서 쓰기 테스트
docker compose exec app touch /app/data/test-write
docker compose exec app rm /app/data/test-write
echo "Write permission OK"

# 4. 볼륨 데이터 영속성 확인
docker compose down
docker compose up -d
docker compose exec postgres psql -U app -c "SELECT 1"
```

---

## 5. Remediation

### Volume Type Comparison

| Type | Syntax | Permission Management | Use Case |
|------|--------|----------------------|----------|
| **Named Volume** | `volumes: - mydata:/data` | Docker manages | DB data, persistent state |
| **Bind Mount** | `volumes: - ./src:/app/src` | Host filesystem | Source code (dev), config |
| **tmpfs** | `tmpfs: /tmp` | N/A (memory) | Temp files, secrets at runtime |

### Dockerfile Best Practice for Non-Root

```dockerfile
FROM eclipse-temurin:25-jre

# 1. Create non-root user
ARG UID=1000
ARG GID=1000
RUN groupadd --gid $GID appuser && \
    useradd --uid $UID --gid $GID --no-log-init -m appuser

# 2. Set working directory
WORKDIR /app

# 3. Copy with ownership
COPY --chown=$UID:$GID build/libs/*.jar app.jar

# 4. Create writeable directories
RUN mkdir -p /app/logs /app/data && \
    chown -R $UID:$GID /app

# 5. Switch to non-root
USER $UID:$GID

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Multi-Stage Build with Correct Permissions

```dockerfile
# Build stage (root is OK here)
FROM node:24-slim AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

# Production stage (non-root)
FROM node:24-slim
RUN groupadd --gid 1000 appuser && \
    useradd --uid 1000 --gid 1000 -m appuser

WORKDIR /app

COPY --from=builder --chown=1000:1000 /app/dist ./dist
COPY --from=builder --chown=1000:1000 /app/node_modules ./node_modules
COPY --from=builder --chown=1000:1000 /app/package.json ./

RUN mkdir -p /app/data && chown 1000:1000 /app/data

USER 1000:1000
CMD ["node", "dist/server.js"]
```

### Debug Checklist

1. `docker compose exec <service> id` - 컨테이너 실행 사용자 확인
2. `docker compose exec <service> ls -la /target/dir` - 볼륨 권한 확인
3. Dockerfile에 `USER` 지시어가 있는지 확인
4. Named volume vs bind mount 중 적절한 유형 사용 중인지 확인
5. Linux 호스트: `ls -laZ` (SELinux context), `docker run --security-opt label=disable` 테스트
