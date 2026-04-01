# TS-DK-0003: Build Cache Not Invalidating

**Severity:** low | **Frequency:** medium | **Component:** Docker Build / Layer Cache

---

## 1. Summary

소스 코드나 설정을 변경했는데 Docker 이미지에 반영되지 않는 문제.
Docker의 layer caching 메커니즘이 변경 사항을 감지하지 못하거나,
docker compose가 기존 이미지를 재사용하여 이전 버전의 코드가 실행된다.

### Symptoms

- 코드를 수정했는데 컨테이너에서 이전 버전이 실행됨
- `docker compose up` 후에도 변경 사항 미반영
- 의존성(package.json, build.gradle.kts)을 변경했는데 새 패키지가 설치되지 않음
- `.env` 변경이 빌드에 반영되지 않음
- 빌드 로그에 `CACHED` 표시가 과도하게 많음

### Common Causes

- **`docker compose up` without `--build`**: 이미지가 이미 있으면 rebuild하지 않음
- **Dockerfile layer cache**: `COPY . .` 이전 레이어가 변경되지 않으면 캐시 사용
- **.dockerignore 미설정**: 불필요한 파일 포함으로 캐시 무효화 또는 빌드 비대화
- **Multi-stage build 캐시**: builder stage 캐시가 재사용됨
- **BuildKit cache mount**: 의존성 캐시가 갱신되지 않음

---

## 2. Triage & Severity

### Quick Check

```bash
# 1. 현재 실행 중인 이미지의 생성 시간 확인
docker compose images
docker inspect <image-id> | jq '.[0].Created'

# 2. 컨테이너 내부에서 파일 변경 확인
docker compose exec app cat /app/package.json   # 의존성 버전 확인
docker compose exec app ls -la /app/src/         # 소스 파일 타임스탬프

# 3. 빌드 로그에서 캐시 사용 여부 확인
docker compose build --progress=plain 2>&1 | grep -E "CACHED|RUN|COPY"
```

### Cache Layer Identification

```bash
# 이미지 layer history 확인
docker history <image-name> --no-trunc

# 각 layer의 크기와 명령어를 보고 어디서 캐시가 사용되었는지 판단
```

---

## 3. Mitigation

### Immediate: 캐시 없이 Rebuild

```bash
# Option 1: docker compose build with --no-cache
docker compose build --no-cache

# Option 2: build + up 동시에
docker compose up --build

# Option 3: 특정 서비스만 rebuild
docker compose build --no-cache app
docker compose up -d app

# Option 4: 모든 것을 정리하고 새로 시작
docker compose down
docker compose build --no-cache
docker compose up -d
```

### Root Fix: Dockerfile Layer Order 최적화

```dockerfile
# BAD: 소스 코드 변경 시 의존성 설치도 다시 실행됨
FROM node:24-slim
WORKDIR /app
COPY . .                    # 소스 변경 → 이 layer부터 캐시 무효화
RUN npm ci                  # 매번 재실행 (느림)
RUN npm run build

# GOOD: 의존성 파일만 먼저 복사 → 소스 변경 시 의존성 캐시 유지
FROM node:24-slim
WORKDIR /app

# Layer 1: 의존성 정의 파일 (변경 빈도 낮음)
COPY package.json package-lock.json ./
RUN npm ci                  # package.json 변경 시에만 재실행

# Layer 2: 소스 코드 (변경 빈도 높음)
COPY . .
RUN npm run build           # 소스 변경 시에만 재실행
```

```dockerfile
# Kotlin/Gradle 프로젝트도 동일 원리
FROM eclipse-temurin:25-jdk AS builder
WORKDIR /app

# Layer 1: Gradle wrapper + 빌드 설정 (변경 빈도 낮음)
COPY gradle/ gradle/
COPY gradlew build.gradle.kts settings.gradle.kts ./
RUN ./gradlew dependencies --no-daemon  # 의존성 다운로드 캐시

# Layer 2: 소스 코드 (변경 빈도 높음)
COPY src/ src/
RUN ./gradlew build --no-daemon -x test
```

### .dockerignore 설정

```gitignore
# .dockerignore
.git
.gitignore
.env
.env.*
node_modules
dist
build
*.md
.idea
.vscode
.DS_Store
docker-compose*.yml
Dockerfile*
**/*.test.*
**/*.spec.*
coverage/
.gradle/
.kotlin/
```

> `.dockerignore`가 없으면 `COPY . .` 시 `.git` 디렉토리까지 포함되어 빌드 context가 거대해지고, 관련 없는 파일 변경에도 캐시가 무효화된다.

### docker compose에서 build 강제

```yaml
# docker-compose.yml
services:
  app:
    build:
      context: .
      dockerfile: Dockerfile
      # target이 지정되면 해당 stage까지만 빌드
      target: production
    # 개발 환경에서는 항상 rebuild 확인하도록 pull_policy 설정
    # pull_policy: build  # docker compose 2.22+
```

---

## 4. Validation

```bash
# 1. 캐시 없이 빌드 후 이미지 시간 확인
docker compose build --no-cache
docker compose images
# CREATED가 방금 시간인지 확인

# 2. 변경 사항이 반영되었는지 확인
docker compose up -d
docker compose exec app cat /app/package.json   # 의존성 버전
docker compose exec app node -e "console.log(require('./package.json').version)"  # 앱 버전

# 3. 빌드 레이어 순서 확인
docker compose build --progress=plain 2>&1 | head -50
# COPY package.json → RUN npm ci → COPY . . → RUN npm run build 순서

# 4. .dockerignore 효과 확인 (build context 크기)
docker compose build --progress=plain 2>&1 | grep "transferring context"
# "transferring context: 5.2MB" 정도가 적절 (수백MB면 .dockerignore 확인)
```

---

## 5. Remediation

### Docker Layer Cache 동작 원리

```
Dockerfile:
  FROM node:24         ← base image 변경 시 전체 재빌드
  WORKDIR /app         ← 거의 변경 안 됨 (cached)
  COPY package*.json . ← package.json 변경 시 여기서부터 재빌드
  RUN npm ci           ← 위가 cached면 이것도 cached
  COPY . .             ← 소스 파일 하나라도 변경 시 여기서부터 재빌드
  RUN npm run build    ← 위가 cached면 이것도 cached

규칙: 특정 layer가 변경되면 그 아래 모든 layer의 캐시가 무효화됨
전략: 변경 빈도가 낮은 것을 위에, 높은 것을 아래에 배치
```

### Development vs Production Build Strategy

```yaml
# docker-compose.yml (개발)
services:
  app:
    build:
      context: .
      dockerfile: Dockerfile
      target: development
    volumes:
      - ./src:/app/src          # 소스 코드 bind mount (rebuild 불필요)
      - /app/node_modules       # node_modules는 컨테이너 것 사용
    command: npm run dev        # hot reload

# docker-compose.prod.yml (프로덕션)
services:
  app:
    build:
      context: .
      dockerfile: Dockerfile
      target: production        # multi-stage 최종 stage
    # bind mount 없음 - 이미지에 포함된 코드 사용
```

### Cache Cleanup Commands

```bash
# 빌드 캐시 정리
docker builder prune

# 사용하지 않는 이미지 정리
docker image prune

# dangling 이미지만 정리 (tag가 없는 이미지)
docker image prune -f

# 전체 정리 (주의: 모든 미사용 리소스 삭제)
docker system prune

# 전체 정리 + 볼륨 (주의: DB 데이터 포함 삭제)
docker system prune -a --volumes

# 현재 disk 사용량 확인
docker system df
```

### CI/CD Build Cache Strategy

```yaml
# GitHub Actions에서 Docker layer cache 활용
- name: Build and push
  uses: docker/build-push-action@v6
  with:
    context: .
    push: true
    tags: myapp:latest
    cache-from: type=gha        # GitHub Actions cache 사용
    cache-to: type=gha,mode=max # 모든 layer 캐시 저장
```
