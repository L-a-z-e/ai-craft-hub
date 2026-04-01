# TS-AI-0001: Claude API Rate Limit

**Severity:** high | **Frequency:** medium | **Category:** AI Service / External API

## Summary

The AI service receives HTTP 429 (Too Many Requests) responses from the Claude API,
causing harness quality analysis and skill recommendation features to fail.
Rate limits apply per organization and vary by model tier.

**Error patterns:**
```
HTTP 429 Too Many Requests
{
  "type": "error",
  "error": {
    "type": "rate_limit_error",
    "message": "Number of request tokens has exceeded your per-minute rate limit"
  }
}
```

## Triage & Severity

### Symptoms
- AI quality analysis endpoints return 503 or timeout
- Application logs show `RateLimitError` or `HTTP 429` from Anthropic API
- Burst of user-facing "Analysis temporarily unavailable" messages
- Metrics show request queue depth increasing

### Impact
- **Service:** AI-powered features degraded (quality analysis, recommendations, harness validation)
- **Data:** No data loss; requests can be retried
- **Cost:** No additional cost from 429 responses

### Root Cause Analysis
1. **Traffic spike:** Multiple users trigger analysis simultaneously
2. **No rate limiting on our side:** All requests forwarded to Claude API without throttling
3. **Batch processing:** Background job sends too many requests at once
4. **Wrong tier:** API key is on a lower tier with restrictive limits
5. **Token-based limit:** Single large request (long harness content) consumes most of the per-minute token budget

### Diagnostic Commands
```bash
# Check recent rate limit errors
grep -c "429\|rate_limit" ai-service/logs/app.log

# Check request volume over time
grep "claude.*request\|anthropic" ai-service/logs/app.log | \
  awk '{print $1}' | sort | uniq -c | tail -20

# Check current rate limit headers from a test request
curl -s -D - -X POST https://api.anthropic.com/v1/messages \
  -H "x-api-key: $ANTHROPIC_API_KEY" \
  -H "anthropic-version: 2023-06-01" \
  -H "content-type: application/json" \
  -d '{"model":"claude-sonnet-4-20250514","max_tokens":10,"messages":[{"role":"user","content":"hi"}]}' \
  -o /dev/null 2>&1 | grep -i "rate\|limit\|retry"

# Check Anthropic rate limit headers
# x-ratelimit-limit-requests: 50
# x-ratelimit-limit-tokens: 40000
# x-ratelimit-remaining-requests: 49
# x-ratelimit-remaining-tokens: 39990
# retry-after: 30
```

## Mitigation

### Step 1: Implement exponential backoff with jitter

```python
# ai-service/app/llm/retry.py
import asyncio
import random
from anthropic import RateLimitError

async def call_with_retry(
    func,
    max_retries: int = 5,
    base_delay: float = 1.0,
    max_delay: float = 60.0,
):
    for attempt in range(max_retries):
        try:
            return await func()
        except RateLimitError as e:
            if attempt == max_retries - 1:
                raise

            # Use retry-after header if available
            retry_after = getattr(e, 'response', None)
            if retry_after and hasattr(retry_after, 'headers'):
                delay = float(retry_after.headers.get('retry-after', base_delay))
            else:
                delay = min(base_delay * (2 ** attempt), max_delay)

            # Add jitter to prevent thundering herd
            jitter = random.uniform(0, delay * 0.5)
            await asyncio.sleep(delay + jitter)
```

### Step 2: Implement request queue with rate limiting

```python
# ai-service/app/llm/rate_limiter.py
import asyncio
from collections import deque
from datetime import datetime, timedelta

class TokenBucketLimiter:
    """Rate limiter using token bucket algorithm."""

    def __init__(self, max_requests_per_minute: int = 40, max_tokens_per_minute: int = 30000):
        self.max_rpm = max_requests_per_minute
        self.max_tpm = max_tokens_per_minute
        self.request_timestamps: deque = deque()
        self.token_usage: deque = deque()
        self._lock = asyncio.Lock()

    async def acquire(self, estimated_tokens: int = 1000):
        async with self._lock:
            now = datetime.now()
            cutoff = now - timedelta(minutes=1)

            # Clean old entries
            while self.request_timestamps and self.request_timestamps[0] < cutoff:
                self.request_timestamps.popleft()
            while self.token_usage and self.token_usage[0][0] < cutoff:
                self.token_usage.popleft()

            # Check request count
            if len(self.request_timestamps) >= self.max_rpm:
                wait_until = self.request_timestamps[0] + timedelta(minutes=1)
                await asyncio.sleep((wait_until - now).total_seconds())

            # Check token budget
            current_tokens = sum(t[1] for t in self.token_usage)
            if current_tokens + estimated_tokens > self.max_tpm:
                wait_until = self.token_usage[0][0] + timedelta(minutes=1)
                await asyncio.sleep((wait_until - now).total_seconds())

            self.request_timestamps.append(datetime.now())
            self.token_usage.append((datetime.now(), estimated_tokens))
```

### Step 3: Add result caching

```python
# ai-service/app/llm/cache.py
import hashlib
import json
from functools import lru_cache
from redis import asyncio as aioredis

class AnalysisCache:
    def __init__(self, redis: aioredis.Redis, ttl: int = 3600):
        self.redis = redis
        self.ttl = ttl

    def _cache_key(self, content: str, analysis_type: str) -> str:
        content_hash = hashlib.sha256(content.encode()).hexdigest()[:16]
        return f"analysis:{analysis_type}:{content_hash}"

    async def get(self, content: str, analysis_type: str):
        key = self._cache_key(content, analysis_type)
        cached = await self.redis.get(key)
        return json.loads(cached) if cached else None

    async def set(self, content: str, analysis_type: str, result: dict):
        key = self._cache_key(content, analysis_type)
        await self.redis.setex(key, self.ttl, json.dumps(result))
```

### Step 4: Graceful degradation

```python
# Return partial/cached results when API is rate-limited
async def analyze_harness(harness_content: str) -> AnalysisResult:
    try:
        return await call_with_retry(
            lambda: claude_client.analyze(harness_content)
        )
    except RateLimitError:
        # Try cache first
        cached = await cache.get(harness_content, "harness_analysis")
        if cached:
            return AnalysisResult(**cached, source="cache")

        # Return basic analysis without LLM
        return AnalysisResult(
            score=None,
            summary="AI analysis temporarily unavailable. Basic checks completed.",
            basic_checks=run_static_checks(harness_content),
            source="fallback"
        )
```

## Validation

```bash
# 1. Test retry behavior
cd ai-service && python -m pytest tests/test_retry.py -v

# 2. Test rate limiter
cd ai-service && python -m pytest tests/test_rate_limiter.py -v

# 3. Verify rate limit headers are being read
curl -s -X POST http://localhost:8000/api/v1/analyze \
  -H "Content-Type: application/json" \
  -d '{"content": "test harness content"}' | jq .

# 4. Load test to trigger rate limiting
for i in $(seq 1 50); do
  curl -s -o /dev/null -w "%{http_code}\n" \
    -X POST http://localhost:8000/api/v1/analyze \
    -H "Content-Type: application/json" \
    -d '{"content": "test"}' &
done
wait

# 5. Verify graceful degradation returns fallback
cd ai-service && python -m pytest tests/test_graceful_degradation.py -v
```

## Remediation

### Prevention
- **Rate limiter as middleware:** Apply `TokenBucketLimiter` to all Claude API calls at the service layer
- **Monitoring:** Track and alert on:
  - 429 response rate (alert if > 5% of requests in 5 min)
  - Request queue depth (alert if > 50 pending)
  - API token usage vs limit ratio
- **Batch processing:** Stagger background analysis jobs with delays between requests
  ```python
  # Process in batches of 5 with 15s delay between batches
  for batch in chunked(harnesses, size=5):
      await asyncio.gather(*[analyze(h) for h in batch])
      await asyncio.sleep(15)
  ```
- **API tier:** Review Anthropic usage tier and upgrade if consistent rate limiting occurs
  - Check current tier: [Anthropic Console](https://console.anthropic.com/settings/limits)
- **Multi-model fallback:** Use a secondary model (e.g., Haiku for non-critical analysis) to distribute load
- **Request deduplication:** Prevent duplicate analysis requests for the same content within a time window

### Related
- `ai-service/app/llm/client.py` — Claude API client
- `ai-service/app/core/config.py` — API key and rate limit settings
- [Anthropic Rate Limits Documentation](https://docs.anthropic.com/en/api/rate-limits)
- [TS-AI-0003](TS-AI-0003-async-timeout.md) — Async timeouts (often co-occurs with rate limiting)
