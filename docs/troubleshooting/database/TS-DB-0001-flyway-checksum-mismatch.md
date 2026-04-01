# TS-DB-0001: Flyway Checksum Mismatch

**Severity:** high | **Frequency:** medium | **Category:** Database Migration

## Summary

Flyway migration checksum mismatch occurs when an already-applied migration file has been modified.
The application fails to start with `FlywayValidateException`, blocking all deployments.

**Error message:**
```
Flyway validate failed: Migration checksum mismatch for migration version X.Y.Z
-> Applied to database : -123456789
-> Resolved locally    :  987654321
```

## Triage & Severity

### Symptoms
- Spring Boot application fails to start
- `FlywayValidateException` in startup logs
- `flyway_schema_history` table shows a checksum that differs from the local file

### Impact
- **Service:** Application cannot start — full outage if all instances affected
- **Data:** No data loss (migration was not re-applied), but new migrations are blocked

### Root Cause Analysis
1. A developer modified an already-applied migration SQL file (e.g., fixed a typo, added a column)
2. Git merge conflict was resolved by editing a migration file
3. Line ending changes (CRLF vs LF) altered the checksum

### Diagnostic Commands
```bash
# Check flyway_schema_history for the mismatched version
docker exec -it postgres psql -U app -d ai_craft_hub -c \
  "SELECT version, checksum, script, installed_on FROM flyway_schema_history ORDER BY installed_rank;"

# Compare local file checksum with database record
./gradlew flywayInfo

# Check git history for the modified migration file
git log --oneline -10 -- server/src/main/resources/db/migration/
```

## Mitigation

### Development Environment (immediate fix)

```bash
# Option 1: Repair — updates checksums in flyway_schema_history to match local files
cd server && ./gradlew flywayRepair

# Option 2: Clean + Migrate (destroys all data — dev only)
cd server && ./gradlew flywayClean flywayMigrate
```

### Staging / Production (safe approach)

> **NEVER modify an already-applied migration file in staging/production.**

1. Revert the modified migration file to its original content:
   ```bash
   git log --all --oneline -- server/src/main/resources/db/migration/V{version}__*.sql
   git show <original-commit>:server/src/main/resources/db/migration/V{version}__*.sql > restored.sql
   ```
2. Create a **new** migration file with the intended changes:
   ```
   V{next_version}__fix_column_type.sql
   ```
3. If revert is impossible, run `flyway repair` on the specific environment after review:
   ```bash
   cd server && ./gradlew flywayRepair -Dflyway.url=jdbc:postgresql://host:5432/db
   ```

## Validation

```bash
# Verify migration state is clean
cd server && ./gradlew flywayValidate

# Verify application starts successfully
cd server && ./gradlew bootRun

# Check flyway_schema_history is consistent
docker exec -it postgres psql -U app -d ai_craft_hub -c \
  "SELECT version, success, checksum FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 5;"
```

## Remediation

### Prevention
- **Git hook:** Add a pre-commit hook that rejects changes to applied migration files
  ```bash
  # .git/hooks/pre-commit (simplified)
  changed=$(git diff --cached --name-only -- 'server/src/main/resources/db/migration/V*')
  if [ -n "$changed" ]; then
    echo "ERROR: Do not modify existing migration files. Create a new migration instead."
    exit 1
  fi
  ```
- **CI check:** Compare migration checksums between branch and main
- **Team convention:** Migration files are append-only; never edit, only add new versions
- **Naming convention:** Use timestamps in version numbers to avoid merge conflicts
  ```
  V20260331_001__create_users_table.sql
  ```

### Related
- [Flyway Documentation — Repair](https://documentation.red-gate.com/fd/repair-184127461.html)
- `server/src/main/resources/db/migration/` — migration files location
- `server/build.gradle.kts` — Flyway plugin configuration
