# TS-AI-0003: Async Task Timeout

**Severity:** medium | **Frequency:** medium | **Category:** AI Service / Async Processing

## Summary

Asynchronous tasks in the FastAPI AI service time out due to slow LLM API responses
or misconfigured timeout settings. This causes incomplete quality analysis results,
orphaned tasks, and degraded user experience.

**Error patterns:**
```
asyncio.TimeoutError: [quality_analysis] timed out after 30.0 seconds
RuntimeWarning: coroutine 'analyze_harness' was never awaited
Task was destroyed but it is pending!
task: <Task pending name='quality_analysis_abc123' coro=<analyze_harness() running at ...>>
```

## Triage & Severity

### Symptoms
- Quality analysis requests return empty or partial results
- Application logs show `asyncio.TimeoutError` or `Task was destroyed`
- Users see "Analysis in progress..." indefinitely with no result
- Memory usage grows over time (leaked coroutines)

### Impact
- **Service:** AI analysis features return incomplete results or time out
- **Data:** No data loss, but analysis results may be missing or inconsistent

### Root Cause Analysis
1. **LLM API latency:** Claude API response time exceeds configured timeout (model thinking, queuing)
2. **Timeout too aggressive:** Default 30s timeout insufficient for complex harness analysis
3. **No timeout configured:** `await` without timeout hangs indefinitely
4. **Connection pool exhaustion:** HTTP client pool saturated, new requests wait for available connections
5. **Cascading failures:** One slow request blocks others in the event loop
6. **Graceful shutdown missing:** Server shuts down while tasks are still running

### Diagnostic Commands
```bash
# Check for timeout errors in logs
grep -c "TimeoutError\|timed out\|Task was destroyed" ai-service/logs/app.log

# Check average LLM API response times
grep "claude.*response_time\|llm.*duration" ai-service/logs/app.log | \
  awk '{print $NF}' | sort -n | tail -20

# Check active async tasks (if debug endpoint exists)
curl -s http://localhost:8000/debug/tasks | jq .

# Check event loop health
curl -s http://localhost:8000/health | jq '.event_loop'

# Check httpx connection pool status
grep "pool\|connection" ai-service/logs/app.log | tail -10
```

## Mitigation

### Step 1: Configure proper timeouts

```python
# ai-service/app/core/config.py
class Settings(BaseSettings):
    # LLM API timeouts
    llm_connect_timeout: float = 10.0    # Connection establishment
    llm_read_timeout: float = 120.0      # Response reading (LLM can be slow)
    llm_total_timeout: float = 150.0     # Total request timeout

    # Task-level timeouts
    analysis_timeout: float = 180.0      # Full analysis pipeline
    embedding_timeout: float = 30.0      # Single embedding request

    # HTTP client pool
    max_connections: int = 20
    max_keepalive_connections: int = 10
```

```python
# ai-service/app/llm/client.py
import httpx

def create_llm_client(settings: Settings) -> httpx.AsyncClient:
    return httpx.AsyncClient(
        timeout=httpx.Timeout(
            connect=settings.llm_connect_timeout,
            read=settings.llm_read_timeout,
            write=30.0,
            pool=10.0,
        ),
        limits=httpx.Limits(
            max_connections=settings.max_connections,
            max_keepalive_connections=settings.max_keepalive_connections,
        ),
    )
```

### Step 2: Wrap async operations with timeout and fallback

```python
# ai-service/app/llm/timeout_handler.py
import asyncio
from typing import TypeVar, Optional, Callable

T = TypeVar("T")

async def with_timeout(
    coro,
    timeout: float,
    fallback: Optional[Callable[[], T]] = None,
    task_name: str = "unnamed",
) -> T:
    """Execute coroutine with timeout and optional fallback."""
    try:
        return await asyncio.wait_for(coro, timeout=timeout)
    except asyncio.TimeoutError:
        logger.warning(f"[{task_name}] timed out after {timeout}s")
        if fallback:
            return fallback()
        raise
```

```python
# Usage in analysis pipeline
async def analyze_harness(content: str) -> AnalysisResult:
    return await with_timeout(
        _do_analysis(content),
        timeout=settings.analysis_timeout,
        fallback=lambda: AnalysisResult(
            status="timeout",
            summary="Analysis timed out. Basic checks completed.",
            basic_checks=run_static_checks(content),
        ),
        task_name=f"harness_analysis_{content[:20]}",
    )
```

### Step 3: Implement background task pattern with status tracking

```python
# ai-service/app/services/analysis_service.py
from uuid import uuid4
from enum import Enum

class TaskStatus(str, Enum):
    PENDING = "pending"
    RUNNING = "running"
    COMPLETED = "completed"
    TIMEOUT = "timeout"
    FAILED = "failed"

# In-memory store (use Redis in production)
task_store: dict[str, dict] = {}

async def submit_analysis(content: str) -> str:
    """Submit analysis as background task, return task ID."""
    task_id = str(uuid4())
    task_store[task_id] = {"status": TaskStatus.PENDING, "result": None}

    asyncio.create_task(
        _run_analysis_task(task_id, content),
        name=f"analysis_{task_id}",
    )
    return task_id

async def _run_analysis_task(task_id: str, content: str):
    task_store[task_id]["status"] = TaskStatus.RUNNING
    try:
        result = await with_timeout(
            _do_analysis(content),
            timeout=settings.analysis_timeout,
            task_name=task_id,
        )
        task_store[task_id] = {"status": TaskStatus.COMPLETED, "result": result}
    except asyncio.TimeoutError:
        task_store[task_id] = {
            "status": TaskStatus.TIMEOUT,
            "result": {"message": "Analysis timed out", "partial": run_static_checks(content)},
        }
    except Exception as e:
        task_store[task_id] = {"status": TaskStatus.FAILED, "result": {"error": str(e)}}

# API endpoints
@router.post("/analyze")
async def start_analysis(request: AnalysisRequest):
    task_id = await submit_analysis(request.content)
    return {"task_id": task_id, "status": "pending", "poll_url": f"/api/v1/tasks/{task_id}"}

@router.get("/tasks/{task_id}")
async def get_task_status(task_id: str):
    task = task_store.get(task_id)
    if not task:
        raise HTTPException(404, "Task not found")
    return task
```

### Step 4: Graceful shutdown

```python
# ai-service/app/main.py
from contextlib import asynccontextmanager

@asynccontextmanager
async def lifespan(app: FastAPI):
    # Startup
    yield
    # Shutdown: wait for pending tasks
    pending = [t for t in asyncio.all_tasks() if t.get_name().startswith("analysis_")]
    if pending:
        logger.info(f"Waiting for {len(pending)} pending analysis tasks...")
        done, not_done = await asyncio.wait(pending, timeout=30.0)
        for task in not_done:
            logger.warning(f"Cancelling task: {task.get_name()}")
            task.cancel()

app = FastAPI(lifespan=lifespan)
```

## Validation

```bash
# 1. Test timeout handling
cd ai-service && python -m pytest tests/test_timeout_handler.py -v

# 2. Test with simulated slow response
cd ai-service && python -m pytest tests/test_analysis_timeout.py -v \
  --timeout=60

# 3. Test background task pattern
curl -s -X POST http://localhost:8000/api/v1/analyze \
  -H "Content-Type: application/json" \
  -d '{"content": "complex harness content..."}' | jq .
# Returns: {"task_id": "abc123", "status": "pending", "poll_url": "/api/v1/tasks/abc123"}

# Poll for result
curl -s http://localhost:8000/api/v1/tasks/abc123 | jq .

# 4. Test graceful degradation on timeout
cd ai-service && python -m pytest tests/test_graceful_degradation.py -v

# 5. Health check includes async task metrics
curl -s http://localhost:8000/health | jq '.active_tasks'

# 6. Load test to verify no task leaks
for i in $(seq 1 20); do
  curl -s -X POST http://localhost:8000/api/v1/analyze \
    -H "Content-Type: application/json" \
    -d '{"content": "test content '$i'"}' &
done
wait
sleep 5
curl -s http://localhost:8000/health | jq '.active_tasks'
# Should show 0 or decreasing number
```

## Remediation

### Prevention
- **Always use timeouts:** Never `await` an external call without `asyncio.wait_for` or `httpx.Timeout`
- **Layered timeouts:** Set timeouts at multiple levels:
  | Layer | Timeout | Purpose |
  |-------|---------|---------|
  | HTTP client | 120s read | Single API call |
  | Task wrapper | 180s | Full analysis pipeline |
  | API endpoint | 200s | Client-facing timeout |
  | Reverse proxy | 300s | nginx/ALB timeout |
- **Monitoring:**
  - Track task completion time distribution (p50, p95, p99)
  - Alert on timeout rate > 10% over 5 minutes
  - Monitor active task count (memory leak indicator)
- **Circuit breaker:** If timeout rate exceeds threshold, temporarily reject new analysis requests:
  ```python
  if timeout_rate_last_5min > 0.3:
      raise HTTPException(503, "Analysis service temporarily overloaded")
  ```
- **Streaming responses:** For long-running analysis, stream partial results to the client:
  ```python
  @router.post("/analyze/stream")
  async def stream_analysis(request: AnalysisRequest):
      async def generate():
          yield json.dumps({"status": "started"}) + "\n"
          async for partial in analyze_stream(request.content):
              yield json.dumps(partial) + "\n"
      return StreamingResponse(generate(), media_type="application/x-ndjson")
  ```
- **Task cleanup:** Periodically clean up old completed/failed tasks from the store

### Related
- `ai-service/app/llm/client.py` — HTTP client configuration
- `ai-service/app/core/config.py` — timeout settings
- `ai-service/app/services/analysis_service.py` — analysis pipeline
- [TS-AI-0001](TS-AI-0001-claude-api-rate-limit.md) — Rate limiting (often co-occurs with timeouts)
- [Python asyncio.wait_for Documentation](https://docs.python.org/3/library/asyncio-task.html#asyncio.wait_for)
