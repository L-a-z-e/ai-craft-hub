# TS-DB-0003: Slow Query / Missing Index

**Severity:** medium | **Frequency:** high | **Category:** Database Performance

## Summary

API response times degrade significantly (p95 > 500ms) due to missing database indexes.
PostgreSQL performs sequential scans on large tables instead of index scans, causing slow queries
that compound under load.

**Typical log pattern:**
```
WARN  SlowQueryInterceptor - Slow query detected: 1,247ms
SELECT * FROM skills WHERE creator_id = ? AND status = 'PUBLISHED' ORDER BY created_at DESC
```

## Triage & Severity

### Symptoms
- API p95 latency exceeds 500ms (check Grafana / application metrics)
- PostgreSQL logs show `duration: XXXX.XXX ms` for specific queries
- `pg_stat_user_tables` shows high `seq_scan` count on specific tables
- CPU usage on database instance spikes during read-heavy operations

### Impact
- **Service:** Degraded user experience, potential timeout errors under load
- **Data:** No data loss, but read throughput is limited

### Root Cause Analysis
1. New feature added queries with `WHERE` / `JOIN` / `ORDER BY` on unindexed columns
2. Table grew beyond threshold where sequential scan becomes expensive (>100k rows)
3. Composite query conditions lack a matching composite index
4. Index exists but query planner doesn't use it (wrong column order, stale statistics)

### Diagnostic Commands
```bash
# Identify tables with excessive sequential scans
docker exec -it postgres psql -U app -d ai_craft_hub -c "
  SELECT schemaname, relname, seq_scan, seq_tup_read, idx_scan, idx_tup_fetch,
         round(seq_tup_read::numeric / GREATEST(seq_scan, 1)) AS avg_rows_per_scan
  FROM pg_stat_user_tables
  WHERE seq_scan > 100
  ORDER BY seq_tup_read DESC
  LIMIT 20;
"

# Find slow queries (requires pg_stat_statements extension)
docker exec -it postgres psql -U app -d ai_craft_hub -c "
  SELECT query, calls, mean_exec_time::int AS avg_ms, total_exec_time::int AS total_ms
  FROM pg_stat_statements
  WHERE mean_exec_time > 100
  ORDER BY total_exec_time DESC
  LIMIT 10;
"

# Check existing indexes on a table
docker exec -it postgres psql -U app -d ai_craft_hub -c "
  SELECT indexname, indexdef
  FROM pg_indexes
  WHERE tablename = 'skills'
  ORDER BY indexname;
"
```

## Mitigation

### Step 1: Analyze the slow query

```bash
# Run EXPLAIN ANALYZE on the problematic query
docker exec -it postgres psql -U app -d ai_craft_hub -c "
  EXPLAIN (ANALYZE, BUFFERS, FORMAT TEXT)
  SELECT * FROM skills
  WHERE creator_id = '550e8400-e29b-41d4-a716-446655440000'
    AND status = 'PUBLISHED'
  ORDER BY created_at DESC;
"
```

Look for:
- `Seq Scan` — indicates missing index
- `Sort` with high cost — consider index with matching `ORDER BY`
- `Rows Removed by Filter` — too many rows scanned before filtering

### Step 2: Create the appropriate index

```sql
-- Single column index
CREATE INDEX CONCURRENTLY idx_skills_creator_id ON skills (creator_id);

-- Composite index (matches WHERE + ORDER BY)
CREATE INDEX CONCURRENTLY idx_skills_creator_status_created
  ON skills (creator_id, status, created_at DESC);

-- Partial index (only for specific conditions)
CREATE INDEX CONCURRENTLY idx_skills_published
  ON skills (creator_id, created_at DESC)
  WHERE status = 'PUBLISHED';
```

> Always use `CONCURRENTLY` in production to avoid locking the table.

### Step 3: Create a Flyway migration

```bash
# Create a new migration file
cat > server/src/main/resources/db/migration/V{next_version}__add_skills_performance_indexes.sql << 'SQL'
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_skills_creator_status_created
  ON skills (creator_id, status, created_at DESC);

CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_skills_published
  ON skills (creator_id, created_at DESC)
  WHERE status = 'PUBLISHED';
SQL
```

> Note: Flyway migrations with `CONCURRENTLY` must not run inside a transaction.
> Set `spring.flyway.out-of-order=true` if needed for hotfix migrations.

## Validation

```bash
# Re-run EXPLAIN ANALYZE — should show Index Scan instead of Seq Scan
docker exec -it postgres psql -U app -d ai_craft_hub -c "
  EXPLAIN (ANALYZE, BUFFERS, FORMAT TEXT)
  SELECT * FROM skills
  WHERE creator_id = '550e8400-e29b-41d4-a716-446655440000'
    AND status = 'PUBLISHED'
  ORDER BY created_at DESC;
"

# Verify index exists
docker exec -it postgres psql -U app -d ai_craft_hub -c "
  SELECT indexname, indexdef FROM pg_indexes WHERE tablename = 'skills';
"

# Monitor query performance after index creation
docker exec -it postgres psql -U app -d ai_craft_hub -c "
  SELECT query, calls, mean_exec_time::int AS avg_ms
  FROM pg_stat_statements
  WHERE query LIKE '%skills%' AND mean_exec_time > 10
  ORDER BY mean_exec_time DESC;
"

# Run application tests to verify no regressions
cd server && ./gradlew test
```

## Remediation

### Prevention
- **Query review:** All PRs adding new queries must include `EXPLAIN ANALYZE` output
- **Index checklist for new tables:**
  - Primary key (automatic)
  - All foreign keys
  - Columns used in `WHERE` clauses
  - Columns used in `ORDER BY` (consider DESC index if needed)
  - Composite indexes for multi-column filter patterns
- **Monitoring:**
  ```sql
  -- Add to periodic monitoring: tables with high seq_scan / low idx_scan ratio
  SELECT relname,
         seq_scan, idx_scan,
         round(100.0 * idx_scan / GREATEST(seq_scan + idx_scan, 1), 1) AS idx_pct
  FROM pg_stat_user_tables
  WHERE seq_scan + idx_scan > 100
  ORDER BY idx_pct ASC;
  ```
- **pg_stat_statements:** Enable in all environments for slow query tracking
- **Alert:** Set up alerts for queries exceeding 200ms average execution time

### Index Design Guidelines
| Pattern | Recommended Index |
|---------|-------------------|
| `WHERE a = ? AND b = ?` | `(a, b)` |
| `WHERE a = ? ORDER BY b DESC` | `(a, b DESC)` |
| `WHERE a = ? AND status = 'X'` | `(a) WHERE status = 'X'` (partial) |
| `WHERE a IN (...)` | `(a)` |
| `JOIN ON a.id = b.a_id` | `b(a_id)` (foreign key) |

### Related
- [PostgreSQL EXPLAIN Documentation](https://www.postgresql.org/docs/18/using-explain.html)
- [Index Types in PostgreSQL](https://www.postgresql.org/docs/18/indexes-types.html)
- `server/src/main/resources/db/migration/` — migration files
