# TS-DB-0002: PGVector Extension Not Found

**Severity:** high | **Frequency:** low | **Category:** Database Extension

## Summary

PostgreSQL `pgvector` extension is not installed, causing failures when creating vector columns or performing similarity searches.
This typically occurs during initial setup, Docker image changes, or PostgreSQL version upgrades.

**Error message:**
```
ERROR: type "vector" does not exist
-- or --
ERROR: could not open extension control file "/usr/share/postgresql/18/extension/vector.control": No such file or directory
```

## Triage & Severity

### Symptoms
- Flyway migration fails on `CREATE TABLE ... embedding vector(1536)`
- Application throws `PSQLException: ERROR: type "vector" does not exist`
- `CREATE EXTENSION vector` fails with "extension not found"

### Impact
- **Service:** All embedding-related features broken (harness search, skill recommendations)
- **Data:** No data loss, but new vector data cannot be stored or queried

### Root Cause Analysis
1. PostgreSQL instance lacks the `pgvector` package (common with vanilla Docker images)
2. Extension was installed but not enabled in the target database (`CREATE EXTENSION` not run)
3. PostgreSQL was upgraded and extensions were not migrated
4. Docker image was changed from `pgvector/pgvector:pg18` to a base `postgres:18` image

### Diagnostic Commands
```bash
# Check if pgvector package is installed in the system
docker exec -it postgres ls /usr/share/postgresql/18/extension/vector*

# Check if extension is enabled in the database
docker exec -it postgres psql -U app -d ai_craft_hub -c \
  "SELECT extname, extversion FROM pg_extension WHERE extname = 'vector';"

# Check available extensions
docker exec -it postgres psql -U app -d ai_craft_hub -c \
  "SELECT * FROM pg_available_extensions WHERE name = 'vector';"
```

## Mitigation

### Option 1: Use the pgvector Docker image (recommended)

Update `docker-compose.yml`:
```yaml
services:
  postgres:
    image: pgvector/pgvector:pg18
    # ... rest of config
```

Then rebuild:
```bash
docker compose down
docker compose up -d postgres
```

### Option 2: Install pgvector in existing container

```bash
# For Debian-based PostgreSQL images
docker exec -it postgres bash -c \
  "apt-get update && apt-get install -y postgresql-18-pgvector"

# Restart PostgreSQL
docker restart postgres
```

### Option 3: Enable the extension in the database

If the package is installed but the extension is not enabled:
```sql
-- Connect as superuser
CREATE EXTENSION IF NOT EXISTS vector;

-- Verify
SELECT extname, extversion FROM pg_extension WHERE extname = 'vector';
```

### Flyway migration (ensure extension on startup)

Create or verify `V001__init_extensions.sql`:
```sql
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
```

> This migration must run before any migration that uses the `vector` type.

## Validation

```bash
# Verify extension is active
docker exec -it postgres psql -U app -d ai_craft_hub -c \
  "SELECT extname, extversion FROM pg_extension WHERE extname = 'vector';"
# Expected: vector | 0.8.0 (or higher)

# Verify vector operations work
docker exec -it postgres psql -U app -d ai_craft_hub -c \
  "SELECT '[1,2,3]'::vector <=> '[4,5,6]'::vector AS distance;"

# Verify application migrations succeed
cd server && ./gradlew flywayMigrate

# Verify application starts
cd server && ./gradlew bootRun
```

## Remediation

### Prevention
- **Docker Compose:** Always use `pgvector/pgvector:pg18` as the base image
- **Dockerfile (custom):** If building a custom image, include pgvector:
  ```dockerfile
  FROM postgres:18
  RUN apt-get update && apt-get install -y postgresql-18-pgvector && rm -rf /var/lib/apt/lists/*
  ```
- **Init script:** Place extension creation in Docker init scripts:
  ```bash
  # infra/docker/postgres/init/01-extensions.sql
  CREATE EXTENSION IF NOT EXISTS vector;
  ```
- **CI:** Add a smoke test that verifies `vector` type exists after DB setup
- **Terraform (production):** For AWS RDS, enable pgvector via parameter group:
  ```hcl
  resource "aws_rds_cluster_parameter_group" "main" {
    parameter {
      name  = "shared_preload_libraries"
      value = "pg_stat_statements,pgvector"
    }
  }
  ```

### Related
- [pgvector GitHub](https://github.com/pgvector/pgvector)
- `infra/docker/docker-compose.yml` — local PostgreSQL configuration
- `server/src/main/resources/db/migration/V001__init_extensions.sql` — extension init migration
