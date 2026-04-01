# TS-AI-0002: Embedding Dimension Mismatch

**Severity:** high | **Frequency:** low | **Category:** AI Service / Vector Database

## Summary

Vector operations fail because the embedding dimensions stored in PGVector do not match
the dimensions produced by the current embedding model. This typically occurs after
switching embedding models or updating to a new model version.

**Error messages:**
```
ERROR: expected 1536 dimensions, not 3072
-- or --
sqlalchemy.exc.DataError: (psycopg2.errors.DataException) different vector dimensions 3072 and 1536
-- or --
ValueError: Embedding dimension mismatch: model outputs 3072, column expects 1536
```

## Triage & Severity

### Symptoms
- Skill/harness search returns errors instead of results
- Embedding storage fails on new content
- Similarity queries fail with dimension error
- Application logs show `DataException` with dimension numbers

### Impact
- **Service:** All vector search features broken (semantic search, recommendations, similar skills)
- **Data:** Existing embeddings become unusable with the new model; must be recomputed

### Root Cause Analysis
1. **Model upgrade:** Switched from `text-embedding-ada-002` (1536d) to `text-embedding-3-large` (3072d)
2. **Model version change:** Provider updated model output dimensions without notice
3. **Configuration mismatch:** `.env` points to new model but database column still has old dimension
4. **Partial migration:** Some rows have old-dimension vectors, new rows have new-dimension vectors

### Diagnostic Commands
```bash
# Check current vector column dimensions in database
docker exec -it postgres psql -U app -d ai_craft_hub -c "
  SELECT column_name, udt_name,
         regexp_replace(character_maximum_length::text, '[^0-9]', '', 'g') AS dimensions
  FROM information_schema.columns
  WHERE udt_name = 'vector';
"

# Check actual stored vector dimensions
docker exec -it postgres psql -U app -d ai_craft_hub -c "
  SELECT vector_dims(embedding) AS dims, COUNT(*)
  FROM skill_embeddings
  GROUP BY vector_dims(embedding);
"

# Check current model configuration
grep -r "embedding.*model\|EMBEDDING_MODEL\|dimension" \
  ai-service/app/core/config.py ai-service/.env

# Test current model output dimension
cd ai-service && python -c "
from app.llm.embeddings import get_embedding
vec = get_embedding('test')
print(f'Model output dimension: {len(vec)}')
"
```

## Mitigation

### Option A: Revert model (fast, temporary)

If the model was recently changed, revert to the previous model:
```bash
# ai-service/.env
EMBEDDING_MODEL=text-embedding-ada-002  # Revert to 1536d
# EMBEDDING_MODEL=text-embedding-3-large  # Was changed to 3072d
```

Restart the service:
```bash
docker compose restart ai-service
```

### Option B: Migrate to new dimensions (permanent fix)

#### Step 1: Update the database column

```sql
-- Create a Flyway migration: V{next}__update_embedding_dimensions.sql

-- Drop the existing index (cannot alter indexed vector column)
DROP INDEX IF EXISTS idx_skill_embeddings_vector;

-- Alter the column to new dimension
ALTER TABLE skill_embeddings
  ALTER COLUMN embedding TYPE vector(3072);

-- Recreate the index with new dimensions
CREATE INDEX idx_skill_embeddings_vector
  ON skill_embeddings USING ivfflat (embedding vector_cosine_ops)
  WITH (lists = 100);
```

#### Step 2: Recompute all existing embeddings

```python
# ai-service/scripts/recompute_embeddings.py
import asyncio
from app.db.session import get_session
from app.llm.embeddings import get_embedding

BATCH_SIZE = 50
DELAY_BETWEEN_BATCHES = 2.0  # Respect API rate limits

async def recompute_all():
    async with get_session() as session:
        # Get all records that need recomputation
        result = await session.execute(
            text("SELECT id, content FROM skill_embeddings ORDER BY id")
        )
        rows = result.fetchall()

        total = len(rows)
        print(f"Recomputing {total} embeddings...")

        for i in range(0, total, BATCH_SIZE):
            batch = rows[i:i + BATCH_SIZE]
            for row in batch:
                new_embedding = await get_embedding(row.content)
                await session.execute(
                    text("UPDATE skill_embeddings SET embedding = :emb WHERE id = :id"),
                    {"emb": str(new_embedding), "id": row.id}
                )

            await session.commit()
            print(f"Progress: {min(i + BATCH_SIZE, total)}/{total}")
            await asyncio.sleep(DELAY_BETWEEN_BATCHES)

if __name__ == "__main__":
    asyncio.run(recompute_all())
```

Run with:
```bash
cd ai-service && python -m scripts.recompute_embeddings
```

#### Step 3: Update application configuration

```python
# ai-service/app/core/config.py
class Settings(BaseSettings):
    embedding_model: str = "text-embedding-3-large"
    embedding_dimensions: int = 3072  # Must match DB column
```

### Option C: Use dimensionality reduction (if model supports it)

Some models (e.g., OpenAI `text-embedding-3-*`) support `dimensions` parameter:
```python
# Keep existing 1536d column, but use new model with dimension reduction
response = client.embeddings.create(
    model="text-embedding-3-large",
    input=text,
    dimensions=1536  # Reduce from native 3072 to 1536
)
```

> This avoids recomputing existing embeddings but may lose some quality.

## Validation

```bash
# 1. Verify column dimension matches model output
docker exec -it postgres psql -U app -d ai_craft_hub -c "
  SELECT column_name, udt_name FROM information_schema.columns
  WHERE table_name = 'skill_embeddings' AND column_name = 'embedding';
"

# 2. Verify all embeddings have consistent dimensions
docker exec -it postgres psql -U app -d ai_craft_hub -c "
  SELECT vector_dims(embedding) AS dims, COUNT(*) FROM skill_embeddings GROUP BY 1;
"
# Expected: single row with the new dimension count

# 3. Test embedding creation
curl -s -X POST http://localhost:8000/api/v1/embeddings \
  -H "Content-Type: application/json" \
  -d '{"content": "test skill for embedding"}' | jq '.dimension'

# 4. Test similarity search
curl -s -X POST http://localhost:8000/api/v1/search/similar \
  -H "Content-Type: application/json" \
  -d '{"query": "python automation", "limit": 5}' | jq .

# 5. Run tests
cd ai-service && python -m pytest tests/test_embeddings.py -v
```

## Remediation

### Prevention
- **Dimension constant:** Define embedding dimension as a shared constant, referenced by both DB migration and application code:
  ```python
  # ai-service/app/core/constants.py
  EMBEDDING_DIMENSIONS = 3072  # Single source of truth
  ```
- **Startup validation:** Check dimension consistency on application startup:
  ```python
  async def validate_embedding_config():
      test_vec = await get_embedding("dimension check")
      db_dim = await get_db_vector_dimension("skill_embeddings", "embedding")
      assert len(test_vec) == db_dim, \
          f"Dimension mismatch: model={len(test_vec)}, db={db_dim}"
  ```
- **Model change procedure:**
  1. Create a Flyway migration to alter the column dimension
  2. Run the recomputation script in a maintenance window
  3. Update application config and deploy
  4. Never change embedding model without a migration plan
- **Versioned embeddings:** Consider storing model version alongside embeddings for easier migration:
  ```sql
  ALTER TABLE skill_embeddings ADD COLUMN model_version TEXT DEFAULT 'v1';
  ```
- **Monitoring:** Alert on embedding operation failures (catch dimension mismatches early)

### Related
- `ai-service/app/llm/embeddings.py` — embedding generation
- `ai-service/app/core/config.py` — model and dimension configuration
- `server/src/main/resources/db/migration/` — Flyway migrations for vector columns
- [TS-DB-0002](../database/TS-DB-0002-pgvector-extension-setup.md) — PGVector extension setup
- [pgvector Documentation](https://github.com/pgvector/pgvector#changing-dimensions)
